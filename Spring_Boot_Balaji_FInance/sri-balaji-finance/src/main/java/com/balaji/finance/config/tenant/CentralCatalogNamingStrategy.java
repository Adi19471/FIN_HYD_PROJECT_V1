package com.balaji.finance.config.tenant;

import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

/**
 * Same table/column naming as before (Spring Boot's default), plus one rule:
 * an entity marked `@Table(catalog = "central")` lives in the central
 * database, whose real name comes from `app.db.central` (default
 * finance_central). Those are the login tables - users, their branches,
 * menu permissions, refresh tokens and the branch list - which must be found
 * before a branch is chosen. Every other table lives in the branch's own
 * database, picked per request by BranchConnectionProvider.
 */
public class CentralCatalogNamingStrategy extends CamelCaseToUnderscoresNamingStrategy {

	public static final String CENTRAL = "central";

	private final String centralDatabase;

	public CentralCatalogNamingStrategy(String centralDatabase) {
		this.centralDatabase = centralDatabase;
	}

	@Override
	public Identifier toPhysicalCatalogName(Identifier logicalName, JdbcEnvironment jdbcEnvironment) {
		if (logicalName != null && CENTRAL.equalsIgnoreCase(logicalName.getText())) {
			return Identifier.toIdentifier(centralDatabase);
		}
		return super.toPhysicalCatalogName(logicalName, jdbcEnvironment);
	}
}
