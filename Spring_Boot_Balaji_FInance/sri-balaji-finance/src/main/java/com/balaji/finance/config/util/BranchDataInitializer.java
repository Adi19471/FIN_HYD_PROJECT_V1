package com.balaji.finance.config.util;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.balaji.finance.config.tenant.BranchDatabases;
import com.balaji.finance.entity.Branch;
import com.balaji.finance.entity.Permission;
import com.balaji.finance.repo.BranchRepo;
import com.balaji.finance.repo.PermissionRepository;

/**
 * Branch set-up, safe to run on every start (one database per branch):
 *
 *  1. Once, in the old single database: give users their branch list from
 *     the earlier home-branch / all-branches columns.
 *  2. Once: copy the login tables (users, their branches, permissions,
 *     user permissions, branches) from the old database into the central
 *     database, which Hibernate has just created empty.
 *  3. Make sure the Ameerpet branch exists and points at the database in the
 *     JDBC URL (the existing data).
 *  4. Mark records without a branch as Ameerpet's (the existing data).
 *  5. Create / update every other branch's database to match the template.
 *  6. Add the Branch Master permission to an existing database.
 *
 * Runs before DataInitializer (which creates "admin" on an empty database).
 */
@Component
@Order(100)
public class BranchDataInitializer implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(BranchDataInitializer.class);
	private static final String USER_LIST_MIGRATION = "user-branch-list-v1";
	private static final String CENTRAL_COPY_MIGRATION = "central-login-tables-v1";
	private static final String COMPANY_BRANCHES_SETUP = "company-branches-v1";

	/**
	 * The company's branches: code, name on screen, database. The existing
	 * data (database in the JDBC URL) is Ameerpet-01's; the others get their
	 * own new databases. Set up once; afterwards Branch Master is used.
	 */
	private static final List<String[]> COMPANY_BRANCHES = List.of(
			new String[] { "YELLAREDDYGUDA_01", "Yellareddyguda-01", "yellareddyguda_01" },
			new String[] { "YELLAREDDYGUDA_02", "Yellareddyguda-02", "yellareddyguda_02" },
			new String[] { Branch.DEFAULT_CODE, "Ameerpet-01", null },
			new String[] { "MADURANAGAR", "MaduraNagar", "maduranagar" });
	private static final List<String> LOGIN_TABLES = List.of("users", "user_branch", "permissions",
			"user_permissions", "branch");

	private final BranchRepo branchRepo;
	private final PermissionRepository permissionRepository;
	private final BranchDatabases databases;
	private final JdbcTemplate jdbc;

	public BranchDataInitializer(BranchRepo branchRepo, PermissionRepository permissionRepository,
			BranchDatabases databases, javax.sql.DataSource dataSource) {
		this.branchRepo = branchRepo;
		this.permissionRepository = permissionRepository;
		this.databases = databases;
		this.jdbc = new JdbcTemplate(dataSource);
	}

	@Override
	public void run(String... args) {
		String template = databases.templateDatabase();
		String central = databases.centralDatabase();
		jdbc.execute("CREATE TABLE IF NOT EXISTS " + q(central) + ".app_migration (name VARCHAR(100) PRIMARY KEY)");

		migrateLegacyUserBranches(template);
		copyLoginTablesOnce(template, central);
		ensureDefaultBranch(template);
		backfill(template, "PERSONAL_INFO");
		backfill(template, "BUSINESS_MEMBER");
		backfill(template, "CASH_BOOK");
		setUpCompanyBranchesOnce(central);
		provisionBranchDatabases();
		ensureBranchMasterPermission();
	}

	/** Step 1 - the earlier user-branch migration, still inside the old database. */
	private void migrateLegacyUserBranches(String template) {
		if (!tableExists(template, "users") || !tableExists(template, "user_branch")
				|| done(template, USER_LIST_MIGRATION)) {
			return;
		}
		String notYet = " AND NOT EXISTS (SELECT 1 FROM user_branch ub WHERE ub.user_id = u.id AND ub.branch_code = %s)";
		quietly("INSERT INTO user_branch (user_id, branch_code) SELECT u.id, u.branch_code FROM users u"
				+ " WHERE u.branch_code IS NOT NULL AND u.branch_code <> ''" + notYet.formatted("u.branch_code"));
		quietly("INSERT INTO user_branch (user_id, branch_code) SELECT u.id, b.code FROM users u CROSS JOIN BRANCH b"
				+ " WHERE u.all_branches = TRUE" + notYet.formatted("b.code"));
		quietly("INSERT INTO user_branch (user_id, branch_code) SELECT u.id, '" + Branch.DEFAULT_CODE + "' FROM users u"
				+ " WHERE NOT EXISTS (SELECT 1 FROM user_branch ub WHERE ub.user_id = u.id)");
		quietly("CREATE TABLE IF NOT EXISTS app_migration (name VARCHAR(100) PRIMARY KEY)");
		quietly("INSERT INTO app_migration (name) VALUES ('" + USER_LIST_MIGRATION + "')");
	}

	/** Step 2 - login data from the old single database into the central one. */
	private void copyLoginTablesOnce(String template, String central) {
		if (done(central, CENTRAL_COPY_MIGRATION)) {
			return;
		}
		Integer centralUsers = jdbc.queryForObject(
				"SELECT COUNT(*) FROM " + q(central) + "." + q(actualName(central, "users")), Integer.class);
		if ((centralUsers == null || centralUsers == 0) && tableExists(template, "users")) {
			for (String table : LOGIN_TABLES) {
				copyTable(template, central, table);
			}
			log.info("Login tables copied from {} to central database {}", template, central);
		}
		jdbc.update("INSERT INTO " + q(central) + ".app_migration (name) VALUES (?)", CENTRAL_COPY_MIGRATION);
	}

	/** Copy rows using the columns both copies of a table have. */
	private void copyTable(String fromDb, String toDb, String table) {
		if (!tableExists(fromDb, table) || !tableExists(toDb, table)) {
			return;
		}
		List<String> columns = jdbc.queryForList(
				"SELECT f.column_name FROM information_schema.columns f JOIN information_schema.columns t"
						+ " ON t.table_schema = ? AND t.table_name = f.table_name AND t.column_name = f.column_name"
						+ " WHERE f.table_schema = ? AND LOWER(f.table_name) = ? ORDER BY f.ordinal_position",
				String.class, toDb, fromDb, table.toLowerCase(Locale.ROOT));
		if (columns.isEmpty()) {
			return;
		}
		String list = columns.stream().map(BranchDataInitializer::q).collect(Collectors.joining(", "));
		int n = jdbc.update("INSERT IGNORE INTO " + q(toDb) + "." + q(actualName(toDb, table)) + " (" + list
				+ ") SELECT " + list + " FROM " + q(fromDb) + "." + q(actualName(fromDb, table)));
		log.info("  {} rows of {} copied", n, table);
	}

	/** Step 3 - Ameerpet exists and uses the database in the JDBC URL. */
	private void ensureDefaultBranch(String template) {
		Branch ameerpet = branchRepo.findById(Branch.DEFAULT_CODE).orElseGet(() -> {
			Branch b = new Branch(Branch.DEFAULT_CODE, "Ameerpet", "Ameerpet, Hyderabad", 0);
			b.setActive(true);
			log.info("Branch created: Ameerpet");
			return b;
		});
		if (ameerpet.getDatabaseName() == null || ameerpet.getDatabaseName().isBlank()) {
			ameerpet.setDatabaseName(template);
		}
		branchRepo.save(ameerpet);
		// Branches made before one-database-per-branch get their own database name.
		for (Branch branch : branchRepo.findAll()) {
			if (branch.getDatabaseName() == null || branch.getDatabaseName().isBlank()) {
				branch.setDatabaseName(BranchDatabases.databaseNameFor(branch.getCode()));
				branchRepo.save(branch);
			}
		}
	}

	/**
	 * Once: the four company branches (Yellareddyguda-01, Yellareddyguda-02,
	 * Ameerpet-01 = the existing data, MaduraNagar). Earlier placeholder
	 * branches that hold no data are closed (their databases are kept), and
	 * ADMIN users get all four branches.
	 */
	private void setUpCompanyBranchesOnce(String central) {
		if (done(central, COMPANY_BRANCHES_SETUP)) {
			return;
		}
		List<String> companyCodes = COMPANY_BRANCHES.stream().map(b -> b[0]).toList();
		int order = 1;
		for (String[] spec : COMPANY_BRANCHES) {
			String code = spec[0];
			Branch branch = branchRepo.findById(code).orElse(null);
			if (branch == null) {
				branch = new Branch(code, spec[1], null, order);
				branch.setDatabaseName(spec[2]);
				log.info("Branch created: {} (database {})", spec[1], spec[2]);
			} else {
				branch.setName(spec[1]);
				branch.setSortOrder(order);
			}
			branch.setActive(true);
			branchRepo.save(branch);
			order++;
		}

		for (Branch old : branchRepo.findAll()) {
			if (!companyCodes.contains(old.getCode()) && old.isActive() && !hasBusinessData(old.getDatabaseName())) {
				old.setActive(false);
				old.setSortOrder(order++);
				branchRepo.save(old);
				log.info("Placeholder branch {} ({}) closed - it holds no data; its database is kept", old.getName(),
						old.getCode());
			}
		}

		String users = q(central) + "." + q(actualName(central, "users"));
		String userBranch = q(central) + "." + q(actualName(central, "user_branch"));
		for (String code : companyCodes) {
			jdbc.update("INSERT INTO " + userBranch + " (user_id, branch_code) SELECT u.id, ? FROM " + users + " u"
					+ " WHERE UPPER(u.role) IN ('ADMIN', 'ROLE_ADMIN') AND NOT EXISTS (SELECT 1 FROM " + userBranch
					+ " ub WHERE ub.user_id = u.id AND ub.branch_code = ?)", code, code);
		}
		jdbc.update("INSERT INTO " + q(central) + ".app_migration (name) VALUES (?)", COMPANY_BRANCHES_SETUP);
		log.info("Company branches set up: Yellareddyguda-01, Yellareddyguda-02, Ameerpet-01, MaduraNagar");
	}

	/** True when the branch database has any customer, loan or cash book row. */
	private boolean hasBusinessData(String database) {
		if (database == null || database.isBlank() || !tableExists(database, "personal_info")) {
			return false;
		}
		for (String table : List.of("personal_info", "business_member", "cash_book")) {
			if (tableExists(database, table)) {
				Integer n = jdbc.queryForObject(
						"SELECT COUNT(*) FROM " + q(database) + "." + q(actualName(database, table)), Integer.class);
				if (n != null && n > 0) {
					return true;
				}
			}
		}
		return false;
	}

	/** Step 4 - existing rows belong to Ameerpet. */
	private void backfill(String template, String table) {
		try {
			int n = jdbc.update("UPDATE " + q(template) + "." + q(actualName(template, table))
					+ " SET branch_code = ? WHERE branch_code IS NULL OR branch_code = ''", Branch.DEFAULT_CODE);
			if (n > 0) {
				log.info("{} rows of {} marked as Ameerpet's", n, table);
			}
		} catch (Exception e) {
			log.warn("Branch backfill skipped for {}: {}", table, e.getMessage());
		}
	}

	/** Step 5 - every other branch database exists and has every table / column. */
	private void provisionBranchDatabases() {
		for (Branch branch : branchRepo.findAll()) {
			// Closed branches are left alone: their database is neither created
			// nor updated (a removed one is never brought back).
			if (Branch.DEFAULT_CODE.equals(branch.getCode()) || !branch.isActive()) {
				continue;
			}
			try {
				databases.provision(branch.getDatabaseName(), true);
				databases.remember(branch.getCode(), branch.getDatabaseName());
			} catch (Exception e) {
				log.error("Branch database {} for {} could not be prepared: {}", branch.getDatabaseName(),
						branch.getCode(), e.getMessage());
			}
		}
		databases.reload();
	}

	/** Step 6 - PermissionDataLoader seeds only an empty table. */
	private void ensureBranchMasterPermission() {
		if (permissionRepository.count() == 0) {
			return;
		}
		boolean present = permissionRepository.findAll().stream()
				.anyMatch(p -> "BRANCH_MASTER_VIEW".equalsIgnoreCase(p.getPermissionCode()));
		if (!present) {
			Permission permission = new Permission();
			permission.setMenu("Account Master Setup");
			permission.setScreenName("Branch Master");
			permission.setPermissionCode("BRANCH_MASTER_VIEW");
			permissionRepository.save(permission);
			log.info("Permission BRANCH_MASTER_VIEW added");
		}
	}

	/** The table's name as the server stores it (case matters on some servers). */
	private String actualName(String database, String table) {
		List<String> names = jdbc.queryForList(
				"SELECT table_name FROM information_schema.tables WHERE table_schema = ? AND LOWER(table_name) = ?",
				String.class, database, table.toLowerCase(Locale.ROOT));
		return names.isEmpty() ? table : names.get(0);
	}

	private boolean tableExists(String database, String table) {
		Integer n = jdbc.queryForObject(
				"SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = ? AND LOWER(table_name) = ?",
				Integer.class, database, table.toLowerCase(Locale.ROOT));
		return n != null && n > 0;
	}

	private boolean done(String database, String migration) {
		if (!tableExists(database, "app_migration")) {
			return false;
		}
		Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM " + q(database) + ".app_migration WHERE name = ?",
				Integer.class, migration);
		return n != null && n > 0;
	}

	private void quietly(String sql) {
		try {
			jdbc.execute(sql);
		} catch (Exception e) {
			log.debug("Skipped: {} ({})", sql, e.getMessage());
		}
	}

	private static String q(String identifier) {
		return "`" + identifier.replace("`", "") + "`";
	}
}
