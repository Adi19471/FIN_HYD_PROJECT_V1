package com.balaji.finance.config.tenant;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;

/**
 * Hands Hibernate a connection pointed at the current branch's database.
 *
 * All branches share one connection pool (one server, one login); a
 * connection is switched to the branch database with setCatalog (MySQL /
 * TiDB `USE`) when Hibernate takes it, and switched back to the template
 * database when it is returned, so the pool never leaks one branch's
 * database into another request.
 */
public class BranchConnectionProvider implements MultiTenantConnectionProvider<String> {

	private static final long serialVersionUID = 1L;

	private final transient DataSource dataSource;
	private final transient BranchDatabases databases;

	public BranchConnectionProvider(DataSource dataSource, BranchDatabases databases) {
		this.dataSource = dataSource;
		this.databases = databases;
	}

	@Override
	public Connection getAnyConnection() throws SQLException {
		return dataSource.getConnection();
	}

	@Override
	public void releaseAnyConnection(Connection connection) throws SQLException {
		connection.close();
	}

	@Override
	public Connection getConnection(String branchCode) throws SQLException {
		Connection connection = dataSource.getConnection();
		try {
			connection.setCatalog(databases.databaseOf(branchCode));
			return connection;
		} catch (RuntimeException | SQLException e) {
			connection.close();
			throw e;
		}
	}

	@Override
	public void releaseConnection(String branchCode, Connection connection) throws SQLException {
		try {
			connection.setCatalog(databases.templateDatabase());
		} finally {
			connection.close();
		}
	}

	@Override
	public boolean supportsAggressiveRelease() {
		return false;
	}

	@Override
	public boolean isUnwrappableAs(Class<?> unwrapType) {
		return unwrapType.isInstance(this);
	}

	@Override
	public <T> T unwrap(Class<T> unwrapType) {
		if (isUnwrappableAs(unwrapType)) {
			return unwrapType.cast(this);
		}
		throw new IllegalArgumentException("Cannot unwrap to " + unwrapType);
	}
}
