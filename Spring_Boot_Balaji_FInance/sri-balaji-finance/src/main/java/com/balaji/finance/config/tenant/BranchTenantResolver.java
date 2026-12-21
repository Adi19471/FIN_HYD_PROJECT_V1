package com.balaji.finance.config.tenant;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;

import com.balaji.finance.config.util.BranchContext;
import com.balaji.finance.entity.Branch;

/**
 * Which branch database a new Hibernate session uses: the branch JwtFilter
 * set for this request (X-Branch, checked against the user's branches).
 * Outside a request - start-up jobs, sign-in - it is Ameerpet's (the
 * template) database; the login tables are in the central database either
 * way.
 */
public class BranchTenantResolver implements CurrentTenantIdentifierResolver<String> {

	@Override
	public String resolveCurrentTenantIdentifier() {
		String code = BranchContext.getBranchCode();
		return code == null || code.isBlank() ? Branch.DEFAULT_CODE : code;
	}

	@Override
	public boolean validateExistingCurrentSessions() {
		return false;
	}
}
