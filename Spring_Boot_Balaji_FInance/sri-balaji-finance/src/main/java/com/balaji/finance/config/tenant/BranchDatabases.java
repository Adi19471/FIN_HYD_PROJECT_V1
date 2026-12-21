package com.balaji.finance.config.tenant;

import java.sql.Connection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import com.balaji.finance.entity.Branch;

/**
 * One database per branch.
 *
 *   central DB  (app.db.central, e.g. finance_central)
 *               users, their branches, menu permissions, refresh tokens and
 *               the BRANCH list - everything needed to sign in.
 *   template DB the database in the JDBC URL (finance_db). It is Ameerpet's
 *               database and the pattern every other branch database copies.
 *   branch DB   finance_<code> for every other branch: the same business
 *               tables (customers, loans, EMIs, cash book, account heads,
 *               numbering) holding only that branch's data.
 *
 * This class maps a branch code to its database and creates / updates branch
 * databases. It works on plain JDBC (below Hibernate) so it can run before the
 * JPA layer is up and when a branch is created at run time.
 */
public class BranchDatabases {

	private static final Logger log = LoggerFactory.getLogger(BranchDatabases.class);

	/** Tables that belong to the central DB and are never copied into a branch DB. */
	private static final Set<String> CENTRAL_TABLES = Set.of("users", "user_branch", "permissions",
			"user_permissions", "refresh_token", "branch", "roles", "app_migration");

	private final DataSource dataSource;
	private final JdbcTemplate jdbc;
	private final String centralDatabase;
	private final Map<String, String> byCode = new ConcurrentHashMap<>();
	private volatile String templateDatabase;

	public BranchDatabases(DataSource dataSource, String centralDatabase) {
		this.dataSource = dataSource;
		this.jdbc = new JdbcTemplate(dataSource);
		this.centralDatabase = centralDatabase;
	}

	public String centralDatabase() {
		return centralDatabase;
	}

	/** The database named in the JDBC URL: Ameerpet's, and the template for the rest. */
	public String templateDatabase() {
		String name = templateDatabase;
		if (name == null) {
			try (Connection c = dataSource.getConnection()) {
				name = c.getCatalog();
			} catch (Exception e) {
				throw new IllegalStateException("Cannot read the default database name", e);
			}
			templateDatabase = name;
		}
		return name;
	}

	/** The database name a new branch gets: finance_<code>, lower case. */
	public static String databaseNameFor(String code) {
		return "finance_" + code.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
	}

	/** Server databases a branch may never use. */
	private static final Set<String> RESERVED = Set.of("mysql", "sys", "information_schema", "performance_schema",
			"metrics_schema", "test");

	/**
	 * A safe database name from what the user typed or the branch name:
	 * "Yellareddyguda-01" -> "yellareddyguda_01". Letters, digits and _ only
	 * (a '-' in a MySQL / TiDB database name needs quoting everywhere).
	 */
	public static String safeName(String raw) {
		String name = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT)
				.replaceAll("[^a-z0-9_]+", "_").replaceAll("_+", "_").replaceAll("^_+|_+$", "");
		if (name.length() > 64) {
			name = name.substring(0, 64);
		}
		return name;
	}

	/**
	 * Why `name` cannot be a new branch database, or null when it can: it must
	 * not be a system database, the central or main database, or an existing
	 * database that already has tables (an unrelated app on the same server).
	 */
	public String unusableReason(String name) {
		if (name.isEmpty()) {
			return "Database name is empty";
		}
		if (RESERVED.contains(name) || name.equalsIgnoreCase(centralDatabase)
				|| name.equalsIgnoreCase(templateDatabase())) {
			return "Database name '" + name + "' is reserved";
		}
		if (tableCount(name) > 0) {
			return "Database '" + name + "' already exists on the server and has tables";
		}
		return null;
	}

	public int tableCount(String database) {
		Integer n = jdbc.queryForObject(
				"SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = ?", Integer.class, database);
		return n == null ? 0 : n;
	}

	/**
	 * Rename a branch database by moving every table into the new database
	 * (RENAME TABLE keeps the data and works on MySQL and TiDB), then dropping
	 * the old database once it is empty.
	 */
	public void rename(String from, String to) {
		jdbc.execute("CREATE DATABASE IF NOT EXISTS " + q(to));
		List<String> tables = jdbc.queryForList(
				"SELECT table_name FROM information_schema.tables WHERE table_schema = ? AND table_type = 'BASE TABLE'",
				String.class, from);
		for (String table : tables) {
			jdbc.execute("RENAME TABLE " + q(from) + "." + q(table) + " TO " + q(to) + "." + q(table));
		}
		if (tableCount(from) == 0) {
			jdbc.execute("DROP DATABASE IF EXISTS " + q(from));
		}
		log.info("Branch database {} renamed to {} ({} tables moved)", from, to, tables.size());
	}

	/** Database of a branch; the template DB for Ameerpet or an unknown code. */
	public String databaseOf(String branchCode) {
		if (branchCode == null || branchCode.isBlank() || Branch.DEFAULT_CODE.equals(branchCode)) {
			return templateDatabase();
		}
		String name = byCode.get(branchCode);
		if (name == null) {
			reload();
			name = byCode.get(branchCode);
		}
		if (name == null) {
			throw new IllegalStateException("No database known for branch " + branchCode);
		}
		return name;
	}

	/** Re-read branch -> database from the central BRANCH table. */
	public void reload() {
		try {
			List<Map<String, Object>> rows = jdbc
					.queryForList("SELECT code, database_name FROM " + q(centralDatabase) + ".BRANCH");
			for (Map<String, Object> row : rows) {
				String code = String.valueOf(row.get("code"));
				Object db = row.get("database_name");
				byCode.put(code, db == null || String.valueOf(db).isBlank()
						? (Branch.DEFAULT_CODE.equals(code) ? templateDatabase() : databaseNameFor(code))
						: String.valueOf(db));
			}
		} catch (Exception e) {
			log.debug("Branch list not readable yet: {}", e.getMessage());
		}
	}

	public void remember(String code, String database) {
		byCode.put(code, database);
	}

	public void createCentralDatabase() {
		jdbc.execute("CREATE DATABASE IF NOT EXISTS " + q(centralDatabase));
	}

	/**
	 * Make a branch database match the template: create it if missing, add any
	 * missing table (CREATE TABLE ... LIKE) and any missing column. With
	 * `seedAccountHeads`, an empty account master is filled from the template
	 * so loans and cash book work straight away. Safe to run repeatedly.
	 */
	public void provision(String database, boolean seedAccountHeads) {
		String template = templateDatabase();
		if (database.equalsIgnoreCase(template)) {
			return;
		}
		jdbc.execute("CREATE DATABASE IF NOT EXISTS " + q(database));

		List<String> tables = jdbc.queryForList(
				"SELECT table_name FROM information_schema.tables WHERE table_schema = ? AND table_type = 'BASE TABLE'",
				String.class, template);
		for (String table : tables) {
			if (CENTRAL_TABLES.contains(table.toLowerCase(Locale.ROOT))) {
				continue;
			}
			Integer exists = jdbc.queryForObject(
					"SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = ? AND table_name = ?",
					Integer.class, database, table);
			if (exists == null || exists == 0) {
				jdbc.execute("CREATE TABLE " + q(database) + "." + q(table) + " LIKE " + q(template) + "." + q(table));
				log.info("Branch DB {}: table {} created", database, table);
			} else {
				addMissingColumns(template, database, table);
			}
		}

		if (seedAccountHeads) {
			seedTable(template, database, "accountmaster");
		}
		// Customer / partner / employee numbering (C1, P1, E1...) needs its
		// counter rows; a branch starts its own numbering from 1.
		if (seedTable(template, database, "person_sequence_table")) {
			jdbc.update("UPDATE " + q(database) + ".`person_sequence_table` SET last_number = 0");
		}
	}

	private void addMissingColumns(String template, String database, String table) {
		List<Map<String, Object>> columns = jdbc.queryForList(
				"SELECT t.column_name, t.column_type, t.is_nullable, t.column_default FROM information_schema.columns t"
						+ " WHERE t.table_schema = ? AND t.table_name = ? AND NOT EXISTS ("
						+ "  SELECT 1 FROM information_schema.columns b WHERE b.table_schema = ?"
						+ "  AND b.table_name = t.table_name AND b.column_name = t.column_name)"
						+ " ORDER BY t.ordinal_position",
				template, table, database);
		for (Map<String, Object> col : columns) {
			StringBuilder ddl = new StringBuilder("ALTER TABLE ").append(q(database)).append('.').append(q(table))
					.append(" ADD COLUMN ").append(q(String.valueOf(col.get("column_name")))).append(' ')
					.append(col.get("column_type"));
			ddl.append("YES".equalsIgnoreCase(String.valueOf(col.get("is_nullable"))) ? " NULL" : " NOT NULL");
			Object def = col.get("column_default");
			if (def != null) {
				ddl.append(" DEFAULT '").append(String.valueOf(def).replace("'", "''")).append('\'');
			}
			jdbc.execute(ddl.toString());
			log.info("Branch DB {}: column {}.{} added", database, table, col.get("column_name"));
		}
	}

	/** Copy rows of one table from the template when the branch copy is empty; true if it copied. */
	private boolean seedTable(String template, String database, String table) {
		try {
			Integer rows = jdbc.queryForObject("SELECT COUNT(*) FROM " + q(database) + "." + q(table), Integer.class);
			if (rows != null && rows == 0) {
				int n = jdbc.update("INSERT INTO " + q(database) + "." + q(table) + " SELECT * FROM " + q(template)
						+ "." + q(table));
				log.info("Branch DB {}: {} rows of {} copied from {}", database, n, table, template);
				return n > 0;
			}
		} catch (Exception e) {
			log.warn("Could not seed {}.{}: {}", database, table, e.getMessage());
		}
		return false;
	}

	/** Back-quote an identifier (names here come from code/config, never from users). */
	static String q(String identifier) {
		return "`" + identifier.replace("`", "") + "`";
	}
}
