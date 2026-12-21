package com.balaji.finance.config.tenant;

import javax.sql.DataSource;

import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.orm.jpa.EntityManagerFactoryDependsOnPostProcessor;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires one-database-per-branch into Hibernate:
 *
 *   - the central database is created before JPA starts, so Hibernate can
 *     create the login tables in it;
 *   - entities with `@Table(catalog = "central")` map to that database;
 *   - every other query runs on the current branch's database
 *     (BranchTenantResolver + BranchConnectionProvider).
 */
@Configuration
public class BranchDatabaseConfig {

	public static final String BRANCH_DATABASES_BEAN = "branchDatabases";

	@Bean(BRANCH_DATABASES_BEAN)
	public BranchDatabases branchDatabases(DataSource dataSource,
			@Value("${app.db.central:finance_central}") String centralDatabase) {
		BranchDatabases databases = new BranchDatabases(dataSource, centralDatabase);
		databases.createCentralDatabase();
		return databases;
	}

	/** JPA waits for the central database to exist. */
	@Bean
	public static EntityManagerFactoryDependsOnPostProcessor entityManagerFactoryWaitsForCentralDatabase() {
		return new EntityManagerFactoryDependsOnPostProcessor(BRANCH_DATABASES_BEAN);
	}

	@Bean
	public PhysicalNamingStrategy physicalNamingStrategy(
			@Value("${app.db.central:finance_central}") String centralDatabase) {
		return new CentralCatalogNamingStrategy(centralDatabase);
	}

	@Bean
	public HibernatePropertiesCustomizer branchMultiTenancy(DataSource dataSource, BranchDatabases databases) {
		BranchConnectionProvider provider = new BranchConnectionProvider(dataSource, databases);
		BranchTenantResolver resolver = new BranchTenantResolver();
		return properties -> {
			properties.put(AvailableSettings.MULTI_TENANT_CONNECTION_PROVIDER, provider);
			properties.put(AvailableSettings.MULTI_TENANT_IDENTIFIER_RESOLVER, resolver);
		};
	}
}
