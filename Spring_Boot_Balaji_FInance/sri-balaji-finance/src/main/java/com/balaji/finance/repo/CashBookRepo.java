package com.balaji.finance.repo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.balaji.finance.dto.BalanceSheetProjection;
import com.balaji.finance.dto.BusinessOverviewProjection;
import com.balaji.finance.dto.BusniessCollectionProjection;
import com.balaji.finance.dto.CashBookProjection;
import com.balaji.finance.dto.CustomerReportProjection;
import com.balaji.finance.dto.CustomerTransactionsProjection;
import com.balaji.finance.dto.DateWiseCashBookProjection;
import com.balaji.finance.dto.DateWiseCollectionsProjection;
import com.balaji.finance.dto.LoanCollectionProjection;
import com.balaji.finance.dto.LoanCollectionWithOutInterestProjection;
import com.balaji.finance.dto.PaidInstallmentProjection;
import com.balaji.finance.dto.PartnerCreditSummaryProjection;
import com.balaji.finance.dto.PartnerPerformanceReport;
import com.balaji.finance.dto.ReceiptsLedgerProjection;
import com.balaji.finance.dto.RevenueExpenseProfitProjection;
import com.balaji.finance.dto.RevenueExpenseProjection;
import com.balaji.finance.dto.SumOfCreditsAndDebitsProjection;
import com.balaji.finance.dto.SummaryByParticularsProjection;
import com.balaji.finance.entity.BusinessMember;
import com.balaji.finance.entity.CashBook;

public interface CashBookRepo extends JpaRepository<CashBook, Long> {

	@Query("SELECT u FROM CashBook u WHERE u.cashBookId =:cashBookId")
	public Optional<CashBook> findById(@Param("cashBookId") String cashBookId);

	List<CashBook> findByBusinessMember(BusinessMember businessMember);

	Optional<CashBook> findByBusinessMemberAndAccountMasterCode(BusinessMember businessMember, String masterCode);

	@Query("""
			SELECT c FROM CashBook c
			WHERE c.accountMasterCode = :accountMasterCode
			  AND (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR c.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()})
			""")
	List<CashBook> findByAccountMasterCode(@Param("accountMasterCode") String accountMasterCode);

	@Query("""
			SELECT c FROM CashBook c
			WHERE c.accountMasterCode = :accountMasterCode
			  AND c.transDate BETWEEN :fromDate AND :toDate
			  AND (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR c.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()})
			""")
	List<CashBook> findByAccountMasterCodeAndTransDateBetween(@Param("accountMasterCode") String accountMasterCode,
			@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

	@Query("""
			SELECT COALESCE(SUM(cb.credit), 0)
			FROM CashBook cb
			WHERE cb.businessMember.businessMemberId = :accountNo
			AND cb.accountMasterCode = 'MF LOAN'
			""")
	BigDecimal sumPrincipal(@Param("accountNo") String accountNo);

	@Query("""
			SELECT COALESCE(SUM(cb.credit), 0)
			FROM CashBook cb
			WHERE cb.businessMember.businessMemberId = :accountNo
			AND cb.accountMasterCode = 'MF INTEREST'
			""")
	BigDecimal sumInterest(@Param("accountNo") String accountNo);

	@Query("""
			SELECT c
			FROM CashBook c
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR c.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND c.transDate >= :startDate
			AND c.transDate < :endDate
			""")
	List<CashBook> findByTransactionDate(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

	@Query("""
			SELECT c
			FROM CashBook c
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR c.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND c.transDate >= :startDate
			AND c.transDate < :endDate
			AND c.accountMasterCode NOT IN ('MF LOAN','MF DOC CHARGES','DF LOAN','DF INTEREST','DF DOC CHARGES')
			""")
	List<CashBook> findByTransactionDateExcludedSomeAccountCodes(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

	@Query(value = """
			SELECT
			 COALESCE(SUM(c.CREDIT),0) as credits,
			 COALESCE(SUM(c.DEBIT),0) as debits
			FROM cash_book c
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR c.branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND c.TRANS_DATE < :endDate
			""", nativeQuery = true)
	SumOfCreditsAndDebitsProjection findAllSumOfCreditsAndDebitsTransactionDate(
			@Param("endDate") LocalDateTime endDate);

	@Query(value = """
			SELECT COALESCE(SUM(CREDIT),0) - COALESCE(SUM(DEBIT),0)
			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND TRANS_DATE < :givenDate
			""", nativeQuery = true)
	BigDecimal findOpeningBalanceForDate(@Param("givenDate") LocalDate givenDate);

	@Query(value = """
			SELECT
			    DATE(TRANS_DATE) AS txnDate,
			    COALESCE(SUM(CREDIT), 0) AS credit,
			    COALESCE(SUM(DEBIT), 0) AS debit,
			    COALESCE(SUM(CREDIT), 0) - COALESCE(SUM(DEBIT), 0) AS balance
			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND TRANS_DATE BETWEEN :fromDate AND :toDate
			GROUP BY DATE(TRANS_DATE)
			ORDER BY DATE(TRANS_DATE)
			""", nativeQuery = true)
	List<DateWiseCashBookProjection> getDateWiseCashBook(@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate);

	@Query(value = """
			SELECT
			    DATE(TRANS_DATE) AS txnDate,
			    COALESCE(SUM(CREDIT), 0) AS credit,
			    COALESCE(SUM(DEBIT), 0) AS debit,
			    COALESCE(SUM(CREDIT), 0) - COALESCE(SUM(DEBIT), 0) AS balance
			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()})
			GROUP BY DATE(TRANS_DATE)
			ORDER BY DATE(TRANS_DATE)
			""", nativeQuery = true)
	List<DateWiseCashBookProjection> getDateWiseCashBook();

	@Query(value = """
			SELECT
			    DATE(TRANS_DATE) AS txnDate,
			    SUM(CASE WHEN ACCOUNT_MASTER_CODE IN
			        ('DF LOAN INSTALLMENT','DF LATE FEE','DF INTEREST')
			        THEN CREDIT ELSE 0 END) AS dailyTotal,
			    SUM(CASE WHEN ACCOUNT_MASTER_CODE IN
			        ('MF LOAN INSTALLMENT','MF INTEREST','MF LATE FEE')
			        THEN CREDIT ELSE 0 END) AS monthlyTotal
			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND TRANS_DATE BETWEEN :fromDate AND :toDate
			GROUP BY DATE(TRANS_DATE)
			ORDER BY DATE(TRANS_DATE)
			""", nativeQuery = true)
	List<DateWiseCollectionsProjection> getDateWiseCashBookCollectionsOnly(@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate);

	@Query(value = """
			SELECT
			    DATE(TRANS_DATE) AS txnDate,
			    SUM(CASE WHEN ACCOUNT_MASTER_CODE IN
			        ('DF LOAN INSTALLMENT','DF LATE FEE','DF INTEREST')
			        THEN CREDIT ELSE 0 END) AS dailyTotal,
			    SUM(CASE WHEN ACCOUNT_MASTER_CODE IN
			        ('MF LOAN INSTALLMENT','MF INTEREST','MF LATE FEE')
			        THEN CREDIT ELSE 0 END) AS monthlyTotal
			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()})
			GROUP BY DATE(TRANS_DATE)
			ORDER BY DATE(TRANS_DATE)
			""", nativeQuery = true)
	List<DateWiseCollectionsProjection> getDateWiseCashBookCollectionsOnly();

	@Query(value = """
			SELECT
			    DATE(TRANS_DATE) AS txnDate,
			    SUM(CASE WHEN ACCOUNT_MASTER_CODE IN
			        ('DF LOAN INSTALLMENT','DF LATE FEE','DF DOC CHARGES','DF INTEREST')
			        THEN CREDIT ELSE 0 END) AS dailyTotal,
			    SUM(CASE WHEN ACCOUNT_MASTER_CODE IN
			        ('MF LOAN INSTALLMENT','MF INTEREST','MF LATE FEE','MF DOC CHARGES')
			        THEN CREDIT ELSE 0 END) AS monthlyTotal
			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND TRANS_DATE BETWEEN :fromDate AND :toDate
			AND ENTRY_USER = :user
			GROUP BY DATE(TRANS_DATE)
			ORDER BY DATE(TRANS_DATE)
			""", nativeQuery = true)
	List<DateWiseCollectionsProjection> getDateWiseCashBookCollectionsOnlyByUser(
			@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate,
			@Param("user") String user);

	@Query(value = """
			SELECT
			    DATE(TRANS_DATE) AS txnDate,
			    SUM(CASE WHEN ACCOUNT_MASTER_CODE IN
			        ('DF LOAN INSTALLMENT')
			        THEN CREDIT ELSE 0 END) AS dailyTotal,
			    SUM(CASE WHEN ACCOUNT_MASTER_CODE IN
			        ('MF LOAN INSTALLMENT')
			        THEN CREDIT ELSE 0 END) AS monthlyTotal
			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND ENTRY_USER = :user
			GROUP BY DATE(TRANS_DATE)
			ORDER BY DATE(TRANS_DATE)
			""", nativeQuery = true)
	List<DateWiseCollectionsProjection> getAllCashBookCollectionsOnlyByUser(@Param("user") String user);

	@Query(value = """
			SELECT
			    COALESCE(SUM(CREDIT), 0) AS credit,
			    COALESCE(SUM(DEBIT), 0) AS debit,
			    COALESCE(SUM(CREDIT), 0) - COALESCE(SUM(DEBIT), 0) AS balance,
			    ACCOUNT_MASTER_MASTER_CODE AS particulars
			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND TRANS_DATE BETWEEN :fromDate AND :toDate
			GROUP BY ACCOUNT_MASTER_MASTER_CODE
			ORDER BY ACCOUNT_MASTER_MASTER_CODE
			""", nativeQuery = true)
	List<SummaryByParticularsProjection> getSummaryByParticulars(@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate);

	@Query(value = """
			SELECT
			    COALESCE(SUM(CREDIT), 0) AS credit,
			    COALESCE(SUM(DEBIT), 0) AS debit,
			    COALESCE(SUM(CREDIT), 0) - COALESCE(SUM(DEBIT), 0) AS balance,
			    ACCOUNT_MASTER_MASTER_CODE AS particulars
			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()})
			GROUP BY ACCOUNT_MASTER_MASTER_CODE
			ORDER BY ACCOUNT_MASTER_MASTER_CODE
			""", nativeQuery = true)
	List<SummaryByParticularsProjection> getSummaryByParticulars();

	@Query("""
			SELECT c
			FROM CashBook c
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR c.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND c.transDate BETWEEN :fromDate AND :toDate
			AND c.businessMember.businessMemberId IS NOT NULL
			AND c.accountMasterCode IN ('DF LOAN INSTALLMENT','MF LOAN INSTALLMENT','MF INTEREST')
			""")
	List<CashBook> findByDateRangeAndBusinessNotNull(@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate);

	@Query("""
			SELECT c
			FROM CashBook c
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR c.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND c.businessMember.businessMemberId IS NOT NULL
			  AND c.accountMasterCode IN ('DF LOAN INSTALLMENT','MF LOAN INSTALLMENT','MF INTEREST')
			""")
	List<CashBook> findByDateRangeAndBusinessNotNull();

	// Receipt Ledger in one query: each payment in the range (cash book rows of a
	// loan sharing a PAYMENT_REF_ID, or a single row without one) with the loan's
	// running total paid up to that payment's date, computed with a window
	// function over the loan's installment rows instead of loading them all.
	@Query(value = """
			WITH in_range AS (
			    SELECT c.cash_book_id, c.business_member_id, c.credit, c.trans_date, c.personal_info_id,
			           COALESCE(NULLIF(TRIM(c.payment_ref_id), ''), CONCAT('CASHBOOK_', c.cash_book_id)) AS payment_group
			    FROM cash_book c
			    WHERE c.business_member_id IS NOT NULL
			      AND c.account_master_code IN ('DF LOAN INSTALLMENT', 'MF LOAN INSTALLMENT', 'MF INTEREST')
			      AND c.trans_date BETWEEN :fromDate AND :toDate
			      AND (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR c.branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()})
			),
			payments AS (
			    SELECT MIN(cash_book_id) AS first_id, SUM(credit) AS amount
			    FROM in_range
			    GROUP BY payment_group
			),
			running AS (
			    SELECT c.cash_book_id,
			           SUM(c.credit) OVER (PARTITION BY c.business_member_id ORDER BY c.trans_date) AS total_paid
			    FROM cash_book c
			    WHERE c.account_master_code IN ('DF LOAN INSTALLMENT', 'MF LOAN INSTALLMENT', 'MF INTEREST')
			      AND c.trans_date IS NOT NULL
			      AND c.business_member_id IN (SELECT DISTINCT business_member_id FROM in_range)
			)
			SELECT f.cash_book_id AS transId,
			       f.trans_date AS transDate,
			       f.business_member_id AS loanId,
			       bm.start_date AS loanDate,
			       pi.first_name AS firstName,
			       pi.last_name AS lastName,
			       p.amount AS amountPaid,
			       r.total_paid AS totalPaid,
			       bm.amount AS loanAmount,
			       bm.interest AS interest,
			       bm.installment AS installment,
			       bm.duration AS duration
			FROM payments p
			JOIN in_range f ON f.cash_book_id = p.first_id
			JOIN running r ON r.cash_book_id = f.cash_book_id
			JOIN business_member bm ON bm.business_member_id = f.business_member_id
			LEFT JOIN personal_info pi ON pi.personal_info_id = f.personal_info_id
			ORDER BY f.cash_book_id
			""", nativeQuery = true)
	List<ReceiptsLedgerProjection> getReceiptsLedger(@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate);

	@Query("""
			SELECT COALESCE(SUM(c.credit),0) FROM CashBook c
			WHERE c.businessMember.businessMemberId = :memberId
			AND c.accountMasterCode IN ('MF LOAN','MF INTEREST')
			""")
	BigDecimal getTotalPaidForMember(@Param("memberId") String memberId);

	@Query(value = """
			SELECT
			    cb.ACCOUNT_MASTER_TYPE AS type,
			    cb.ACCOUNT_MASTER_CODE AS code,
			     ABS(
			             COALESCE(SUM(cb.CREDIT), 0) -
			             COALESCE(SUM(cb.DEBIT), 0)
			         ) AS amount
			FROM cash_book cb
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.TRANS_DATE BETWEEN :fromDate AND :toDate
			  AND cb.ACCOUNT_MASTER_TYPE IN :accountType
			GROUP BY cb.ACCOUNT_MASTER_TYPE, cb.ACCOUNT_MASTER_CODE
			ORDER BY cb.ACCOUNT_MASTER_TYPE, cb.ACCOUNT_MASTER_CODE
			""", nativeQuery = true)
	List<RevenueExpenseProjection> getRevenueExpenseStatementByTrasncDate(@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate, @Param("accountType") List<String> accountType);

	@Query(value = """
			SELECT
			    cb.ACCOUNT_MASTER_TYPE AS type,
			    cb.ACCOUNT_MASTER_CODE AS code,
			     ABS(
			             COALESCE(SUM(cb.CREDIT), 0) -
			             COALESCE(SUM(cb.DEBIT), 0)
			         ) AS amount
			FROM cash_book cb
			  Where (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.ACCOUNT_MASTER_TYPE IN :accountType
			GROUP BY cb.ACCOUNT_MASTER_TYPE, cb.ACCOUNT_MASTER_CODE
			ORDER BY cb.ACCOUNT_MASTER_TYPE, cb.ACCOUNT_MASTER_CODE
			""", nativeQuery = true)
	List<RevenueExpenseProjection> getRevenueExpenseStatement(@Param("accountType") List<String> accountType);

	@Query(value = """
			SELECT
			    cb.ACCOUNT_MASTER_TYPE AS type,
			    cb.ACCOUNT_MASTER_MASTER_CODE as masterCode,
			    cb.ACCOUNT_MASTER_CODE AS code,
			    ABS(
                      COALESCE(SUM(cb.CREDIT), 0) - COALESCE(SUM(cb.DEBIT), 0)
                    ) AS amount
			FROM cash_book cb
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.TRANS_DATE < :toDate
			  and cb.ACCOUNT_MASTER_TYPE IN (:typeList)
			GROUP BY cb.ACCOUNT_MASTER_TYPE, cb.ACCOUNT_MASTER_MASTER_CODE , cb.ACCOUNT_MASTER_CODE
			ORDER BY cb.ACCOUNT_MASTER_TYPE, cb.ACCOUNT_MASTER_CODE
			""", nativeQuery = true)
	List<BalanceSheetProjection> getBalanceSheetByTrasncDate(@Param("toDate") LocalDateTime toDate,
			@Param("typeList") List<String> typeList);

	@Query(value = """
			SELECT
			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'DF LOAN INSTALLMENT'
			        THEN CREDIT ELSE 0 END) AS dailyLoanInstallmentsReceived,

			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'DF INTEREST'
			        THEN CREDIT ELSE 0 END) AS dailyLoanInterestReceived,

			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'MF LOAN INSTALLMENT'
			        THEN CREDIT ELSE 0 END) AS monthlyLoanInstallmentsReceived,

			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'MF INTEREST'
			        THEN CREDIT ELSE 0 END) AS monthlyLoanInterestReceived

			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND TRANS_DATE BETWEEN :fromDate AND :toDate
			AND ACCOUNT_MASTER_CODE IN (
			    'DF LOAN INSTALLMENT',
			    'DF INTEREST',
			    'MF LOAN INSTALLMENT',
			    'MF INTEREST'
			)
						""", nativeQuery = true)
	LoanCollectionProjection getLoanCollectionDataByDateRange(@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate);

	/**
	 * The same four collection figures taken from the start of the books up to a
	 * day, for working out what is still outstanding on it. The principal and
	 * the interest sit under codes of their own, which is what lets the
	 * outstanding be split into principal and interest at all.
	 */
	@Query(value = """
			SELECT
			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'DF LOAN INSTALLMENT'
			        THEN CREDIT ELSE 0 END) AS dailyLoanInstallmentsReceived,

			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'DF INTEREST'
			        THEN CREDIT ELSE 0 END) AS dailyLoanInterestReceived,

			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'MF LOAN INSTALLMENT'
			        THEN CREDIT ELSE 0 END) AS monthlyLoanInstallmentsReceived,

			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'MF INTEREST'
			        THEN CREDIT ELSE 0 END) AS monthlyLoanInterestReceived

			FROM cash_book
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND TRANS_DATE <= :toDate
			AND ACCOUNT_MASTER_CODE IN (
			    'DF LOAN INSTALLMENT',
			    'DF INTEREST',
			    'MF LOAN INSTALLMENT',
			    'MF INTEREST'
			)
						""", nativeQuery = true)
	LoanCollectionProjection getLoanCollectionDataUpTo(@Param("toDate") LocalDateTime toDate);

	@Query(value = """
			SELECT
			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'DF LOAN INSTALLMENT'
			        THEN CREDIT ELSE 0 END) AS dailyLoanInstallmentsReceived,

			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'DF INTEREST'
			        THEN CREDIT ELSE 0 END) AS dailyLoanInterestReceived,

			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'MF LOAN INSTALLMENT'
			        THEN CREDIT ELSE 0 END) AS monthlyLoanInstallmentsReceived,

			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'MF INTEREST'
			        THEN CREDIT ELSE 0 END) AS monthlyLoanInterestReceived

			FROM cash_book
			 WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND
			  ACCOUNT_MASTER_CODE IN (
			    'DF LOAN INSTALLMENT',
			    'DF INTEREST',
			    'MF LOAN INSTALLMENT',
			    'MF INTEREST'
			)
						""", nativeQuery = true)
	LoanCollectionProjection getLoanCollectionData();

	@Query(value = """
			SELECT
			    cb.ACCOUNT_MASTER_TYPE AS type,
			    cb.ACCOUNT_MASTER_CODE AS code,
			    cb.ACCOUNT_MASTER_MASTER_CODE as masterCode,
			    COALESCE(SUM(cb.CREDIT),0) - COALESCE(SUM(cb.DEBIT),0) AS amount
			FROM cash_book cb
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.TRANS_DATE BETWEEN :fromDate AND :toDate
			  and cb.ACCOUNT_MASTER_TYPE IN (:typeList)
			GROUP BY cb.ACCOUNT_MASTER_TYPE,cb.ACCOUNT_MASTER_MASTER_CODE, cb.ACCOUNT_MASTER_CODE
			ORDER BY cb.ACCOUNT_MASTER_TYPE, cb.ACCOUNT_MASTER_CODE
			""", nativeQuery = true)
	List<BusinessOverviewProjection> getBusinessOverviewTrasncDate(@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate, @Param("typeList") List<String> typeList);

	@Query(value = """
			SELECT
			    cb.ACCOUNT_MASTER_TYPE AS type,
			    cb.ACCOUNT_MASTER_CODE AS code,
			    cb.ACCOUNT_MASTER_MASTER_CODE as masterCode,
			    COALESCE(SUM(cb.CREDIT),0) - COALESCE(SUM(cb.DEBIT),0) AS amount
			FROM cash_book cb
			 Where (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.ACCOUNT_MASTER_TYPE IN (:typeList)
			GROUP BY cb.ACCOUNT_MASTER_TYPE, cb.ACCOUNT_MASTER_MASTER_CODE, cb.ACCOUNT_MASTER_CODE
			ORDER BY cb.ACCOUNT_MASTER_TYPE, cb.ACCOUNT_MASTER_CODE
			""", nativeQuery = true)
	List<BusinessOverviewProjection> getBusinessOverviewStatement(@Param("typeList") List<String> typeList);

	@Query("""
			    SELECT
			         customer.personalInfoId AS personalInfoId,
			         TRIM(CONCAT(COALESCE(customer.firstName, ''), ' ', COALESCE(customer.lastName, ''))) AS customerName,
			         COALESCE(SUM(cb.credit), 0) AS credits,
			         COALESCE(SUM(cb.debit), 0) AS debits
			    FROM CashBook cb
			    LEFT JOIN cb.personalInfo customer
			    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode = :accountMasterCode
			    GROUP BY customer.personalInfoId, customer.firstName, customer.lastName, customer.sequence
			    ORDER BY customer.sequence ASC, customer.personalInfoId ASC
			""")
	List<CustomerReportProjection> getCustomerReportOnAccountCode(@Param("accountMasterCode") String accountMasterCode);
	
	
	@Query("""
		    SELECT
		         customer.personalInfoId AS personalInfoId,
		         TRIM(CONCAT(COALESCE(customer.firstName, ''), ' ', COALESCE(customer.lastName, ''))) AS customerName,
		         COALESCE(SUM(cb.credit), 0) AS credits,
		         COALESCE(SUM(cb.debit), 0) AS debits
		    FROM CashBook cb
		    LEFT JOIN cb.personalInfo customer
		    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode = :accountMasterCode
		      AND cb.transDate BETWEEN :fromDate AND :toDate
			    GROUP BY customer.personalInfoId, customer.firstName, customer.lastName, customer.sequence
			    ORDER BY customer.sequence ASC, customer.personalInfoId ASC
			""")
	List<CustomerReportProjection> getCustomerReportOnAccountCodeDateRange(@Param("accountMasterCode") String accountMasterCode,
			@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

	@Query("""
			    SELECT
			         cb.cashBookId AS cashBookId,
			         cb.transDate AS transDate,
			         businessMember.businessMemberId  as businessMemberId,
			         cb.accountMasterCode as accountMasterCode,
			         cb.bmRemarks as bmRemarks,
			         COALESCE(cb.credit, 0) AS credit,
			         COALESCE(cb.debit, 0) AS debit
			    FROM CashBook cb
			    LEFT JOIN cb.personalInfo customer
			    LEFT JOIN cb.businessMember businessMember
			    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode = :accountMasterCode
			      and customer.personalInfoId= :customerId
			    ORDER BY cb.cashBookId desc
			""")
	List<CustomerTransactionsProjection> getCustomerTransactionsOnAccountMasterCode(
			@Param("accountMasterCode") String accountMasterCode, @Param("customerId") String customerId);

	@Query("""
			    SELECT
			         cb.cashBookId AS cashBookId,
			         cb.transDate AS transDate,
			         businessMember.businessMemberId  as businessMemberId,
			         cb.accountMasterCode as accountMasterCode,
			         cb.bmRemarks as bmRemarks,
			         COALESCE(cb.credit, 0) AS credit,
			         COALESCE(cb.debit, 0) AS debit
			    FROM CashBook cb
			    LEFT JOIN cb.personalInfo customer
			    LEFT JOIN cb.businessMember businessMember
			    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode = :accountMasterCode
			      and customer.personalInfoId= :customerId
			      and cb.transDate BETWEEN :fromDate AND :toDate
			    ORDER BY cb.cashBookId desc
			""")
	List<CustomerTransactionsProjection> getCustomerTransactionsOnAccountMasterCodeAndDateRange(
			@Param("accountMasterCode") String accountMasterCode, @Param("customerId") String customerId,
			@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

	List<CashBook> findByPaymentRefId(String paymentRefId);

	void deleteByPaymentRefId(String paymentRefId);

	@Query("""
			FROM CashBook c
			WHERE c.businessMember.businessMemberId =:businessMemberId
			AND c.accountMasterCode NOT IN ('MF LOAN','MF DOC CHARGES','DF LOAN','DF INTEREST','DF DOC CHARGES',
			                                'MF LATE FEE','DF LATE FEE')
			""")
	// Instalment collections only: late fees are extra income, not EMI payments,
	// so a loan edit (rebuildLoan) must not spread them over the EMIs.
	List<CashBook> findCollectionsOnAccount(String businessMemberId);

	@Query("""
			    SELECT
			        cb.accountMasterCode AS accountMasterCode,
			        COALESCE(SUM(cb.credit), 0) AS credit
			    FROM CashBook cb
			        LEFT JOIN cb.businessMember businessMember
			    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode IN :accountMasterCode
			      AND cb.transDate BETWEEN :fromDate AND :toDate
			      And businessMember.loanStatus=:loanStatus
			    GROUP BY cb.accountMasterCode
			""")
	List<CashBookProjection> getCreditSummary(@Param("accountMasterCode") List<String> accountMasterCode,
			@Param("fromDate") LocalDateTime from, @Param("toDate") LocalDateTime to,
			@Param("loanStatus") String loanStatus);

	@Query("""
			    SELECT
			        COALESCE(SUM(cb.credit), 0)
			    FROM CashBook cb
			         JOIN cb.personalInfo personalInfo
			    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode IN :accountMasterCode
			      AND cb.transDate BETWEEN :fromDate AND :toDate
			      AND personalInfo.personalInfoId IN :personalInfoId
			""")
	BigDecimal getCapitalOfParntnerDateRange(@Param("accountMasterCode") List<String> accountMasterCode,
			@Param("personalInfoId") List<String> personalInfoId, @Param("fromDate") LocalDateTime from,
			@Param("toDate") LocalDateTime to);

	@Query("""
			    SELECT
			        COALESCE(SUM(cb.credit), 0)
			    FROM CashBook cb
			         JOIN cb.personalInfo personalInfo
			    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode IN :accountMasterCode
			      AND personalInfo.personalInfoId IN :personalInfoId
			""")
	BigDecimal getCapitalOfParntner(@Param("accountMasterCode") List<String> accountMasterCode,
			@Param("personalInfoId") List<String> personalInfoId);
	
	
	@Query("""
		    SELECT
		        COALESCE(SUM(cb.credit), 0)
		    FROM CashBook cb
		          JOIN cb.businessMember bm
			      JOIN bm.partnerId partnerInfo
		    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode IN :accountMasterCode
		      AND cb.transDate BETWEEN :fromDate AND :toDate
		      AND partnerInfo.personalInfoId IN :personalInfoId
		""")
	BigDecimal getCreditOfAccountCodeDateRangeAganistPartner(@Param("accountMasterCode") List<String> accountMasterCode,
		@Param("personalInfoId") List<String> personalInfoId, @Param("fromDate") LocalDateTime from,
		@Param("toDate") LocalDateTime to);

	

	@Query("""
			    SELECT
			        COALESCE(SUM(cb.credit), 0)
			    FROM CashBook cb
			         JOIN cb.businessMember bm
			         JOIN bm.partnerId partnerInfo
			    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode IN :accountMasterCode
			      AND partnerInfo.personalInfoId IN :personalInfoId
			""")
	BigDecimal getCreditOfAccountCodeAganistPartner(@Param("accountMasterCode") List<String> accountMasterCode,
			@Param("personalInfoId") List<String> personalInfoId);
	
	
	
	
	

	@Query("""
			      SELECT
			          personalInfo.personalInfoId AS personalInfoId,

			          COALESCE(SUM(cb.credit), 0) AS totalCredit

			      FROM CashBook cb
			           JOIN cb.personalInfo personalInfo

			      WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode IN :accountMasterCodes
			        AND cb.transDate BETWEEN :fromDate AND :toDate
			        AND personalInfo.personalInfoId IN :personalInfoIds

			      GROUP BY personalInfo.personalInfoId
			""")
	List<PartnerCreditSummaryProjection> getCapitalEveryPartnerDaterange(
			@Param("accountMasterCodes") List<String> accountMasterCodes,
			@Param("personalInfoIds") List<String> personalInfoIds, @Param("fromDate") LocalDateTime from,
			@Param("toDate") LocalDateTime to);

	@Query("""
			SELECT
			    personalInfo.personalInfoId AS personalInfoId,

			    COALESCE(SUM(cb.credit), 0) AS totalCredit

			FROM CashBook cb
			     JOIN cb.personalInfo personalInfo

			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode IN :accountMasterCodes
			  AND personalInfo.personalInfoId IN :personalInfoIds

			GROUP BY personalInfo.personalInfoId
			""")
	List<PartnerCreditSummaryProjection> getCapitalForEveryPartner(
			@Param("accountMasterCodes") List<String> accountMasterCodes,
			@Param("personalInfoIds") List<String> personalInfoIds);

	
	@Query("""
			      SELECT
			          partnerInfo.personalInfoId AS personalInfoId,

			          COALESCE(SUM(cb.credit), 0) AS totalCredit

			      FROM CashBook cb
			            JOIN cb.businessMember bm
			            JOIN bm.partnerId as partnerInfo


			      WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode IN :accountMasterCodes
			        AND cb.transDate BETWEEN :fromDate AND :toDate
			        AND partnerInfo.personalInfoId IN :personalInfoIds

			      GROUP BY partnerInfo.personalInfoId
			""")
	List<PartnerCreditSummaryProjection> getInstallmentsPaidAganistEveryPartnerDaterange(
			@Param("accountMasterCodes") List<String> accountMasterCodes,
			@Param("personalInfoIds") List<String> personalInfoIds, @Param("fromDate") LocalDateTime from,
			@Param("toDate") LocalDateTime to);

	@Query("""
			SELECT
			    partnerInfo.personalInfoId AS personalInfoId,

			    COALESCE(SUM(cb.credit), 0) AS totalCredit

			FROM CashBook cb
			
			     JOIN cb.businessMember bm
			     JOIN bm.partnerId as partnerInfo

			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.accountMasterCode IN :accountMasterCodes
			  AND partnerInfo.personalInfoId IN :personalInfoIds

			GROUP BY partnerInfo.personalInfoId
			""")
	List<PartnerCreditSummaryProjection> getInstallmentsPaidAganistEveryPartner(
			@Param("accountMasterCodes") List<String> accountMasterCodes,
			@Param("personalInfoIds") List<String> personalInfoIds);
	
	
	
	
	
	
	
	
	
	@Query(value = """
			SELECT
			    partner.PERSONAL_INFO_ID AS id,
			    partner.FIRST_NAME AS firstName,
			    partner.LAST_NAME AS lastName,

			    -- All-time loan disbursement
			    COALESCE(SUM(
			        CASE
			            WHEN cb.ACCOUNT_MASTER_CODE IN ('DF LOAN', 'MF LOAN')
			            THEN cb.DEBIT ELSE 0
			        END
			    ), 0) AS disbursedAmount,

			    -- Selected date range installments
			    COALESCE(SUM(
			        CASE
			            WHEN cb.ACCOUNT_MASTER_CODE IN (
			                'DF LOAN INSTALLMENT',
			                'MF LOAN INSTALLMENT'
			            )
			            THEN cb.CREDIT ELSE 0
			        END
			    ), 0) AS loanInstallmentsReceived,

			    -- Selected date range interest
			    COALESCE(SUM(
			        CASE
			            WHEN cb.ACCOUNT_MASTER_CODE IN ('DF INTEREST', 'MF INTEREST')
			            THEN cb.CREDIT ELSE 0
			        END
			    ), 0) AS interestReceived,

			    -- Selected date range document charges
			    COALESCE(SUM(
			        CASE
			            WHEN cb.ACCOUNT_MASTER_CODE IN (
			                'DF DOC CHARGES',
			                'MF DOC CHARGES'
			            )
			            THEN cb.CREDIT ELSE 0
			        END
			    ), 0) AS documentCharges

			FROM personal_info partner

			LEFT JOIN business_member bm
			    ON bm.PARTNER_ID = partner.PERSONAL_INFO_ID
			    AND (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR bm.branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()})

			LEFT JOIN cash_book cb
			    ON cb.BUSINESS_MEMBER_ID = bm.BUSINESS_MEMBER_ID
			    AND (
			        cb.ACCOUNT_MASTER_CODE IN ('DF LOAN', 'MF LOAN')
			        OR (
			            cb.ACCOUNT_MASTER_CODE IN (
			                'DF LOAN INSTALLMENT',
			                'MF LOAN INSTALLMENT',
			                'DF INTEREST',
			                'MF INTEREST',
			                'DF DOC CHARGES',
			                'MF DOC CHARGES'
			            )
			            AND cb.TRANS_DATE BETWEEN :fromDate AND :toDate
			        )
			    )

			WHERE partner.CATEGORY = 'PARTNER'

			GROUP BY
			    partner.PERSONAL_INFO_ID,
			    partner.FIRST_NAME,
			    partner.LAST_NAME

			ORDER BY partner.SEQUENCE ASC;
									""", nativeQuery = true)
	List<PartnerPerformanceReport> getLoanSummaryOfPartnersOfDateRange(@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate);

	@Query(value = """
			   SELECT
			    partner.PERSONAL_INFO_ID AS id,
			    partner.FIRST_NAME AS firstName,
			    partner.LAST_NAME AS lastName,

			    COALESCE(SUM(
			        CASE
			            WHEN cb.ACCOUNT_MASTER_CODE IN ('DF LOAN', 'MF LOAN')
			            THEN cb.DEBIT ELSE 0
			        END
			    ), 0) AS disbursedAmount,

			    COALESCE(SUM(
			        CASE
			            WHEN cb.ACCOUNT_MASTER_CODE IN (
			                'DF LOAN INSTALLMENT',
			                'MF LOAN INSTALLMENT'
			            )
			            THEN cb.CREDIT ELSE 0
			        END
			    ), 0) AS loanInstallmentsReceived,

			    COALESCE(SUM(
			        CASE
			            WHEN cb.ACCOUNT_MASTER_CODE IN ('DF INTEREST', 'MF INTEREST')
			            THEN cb.CREDIT ELSE 0
			        END
			    ), 0) AS interestReceived,

			    COALESCE(SUM(
			        CASE
			            WHEN cb.ACCOUNT_MASTER_CODE IN (
			                'DF DOC CHARGES',
			                'MF DOC CHARGES'
			            )
			            THEN cb.CREDIT ELSE 0
			        END
			    ), 0) AS documentCharges

			FROM personal_info partner

			LEFT JOIN business_member bm
			    ON bm.PARTNER_ID = partner.PERSONAL_INFO_ID
			    AND (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR bm.branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()})

			LEFT JOIN cash_book cb
			    ON cb.BUSINESS_MEMBER_ID = bm.BUSINESS_MEMBER_ID
			    AND cb.ACCOUNT_MASTER_CODE IN (
			        'DF LOAN',
			        'MF LOAN',
			        'DF LOAN INSTALLMENT',
			        'MF LOAN INSTALLMENT',
			        'DF INTEREST',
			        'MF INTEREST',
			        'DF DOC CHARGES',
			        'MF DOC CHARGES'
			    )

			where partner.category =  'PARTNER'

			GROUP BY
			    partner.PERSONAL_INFO_ID,
			    partner.FIRST_NAME,
			    partner.LAST_NAME

			ORDER BY partner.sequence asc
						""", nativeQuery = true)
	List<PartnerPerformanceReport> getLoanSummaryOfPartners();

	@Query(value = """
			SELECT
			    COALESCE(SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'DF LOAN INSTALLMENT'
			        THEN CREDIT ELSE 0 END), 0) AS loanInstallmentsPaid,

			    COALESCE(SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'DF INTEREST'
			        THEN CREDIT ELSE 0 END), 0) AS loanInterestPaid

			FROM cash_book
			WHERE ACCOUNT_MASTER_CODE IN (
			    'DF LOAN INSTALLMENT',
			    'DF INTEREST'
			)
			AND BUSINESS_MEMBER_ID = :businessMemberId
			""", nativeQuery = true)
	PaidInstallmentProjection getCollectionsPaidForDailyLoan(@Param("businessMemberId") String businessMemberId);

	@Query(value = """
			SELECT
			    COALESCE(SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'MF LOAN INSTALLMENT'
			        THEN CREDIT ELSE 0 END), 0) AS loanInstallmentsPaid,

			    COALESCE(SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'MF INTEREST'
			        THEN CREDIT ELSE 0 END), 0) AS loanInterestPaid

			FROM cash_book
			WHERE ACCOUNT_MASTER_CODE IN (
			    'MF LOAN INSTALLMENT',
			    'MF INTEREST'
			)
			AND BUSINESS_MEMBER_ID = :businessMemberId
			""", nativeQuery = true)
	PaidInstallmentProjection getCollectionsPaidForMonthlyLoan(@Param("businessMemberId") String businessMemberId);

	@Query("""
			FROM CashBook c
			WHERE c.businessMember.businessMemberId = :memberId
			AND c.accountMasterCode IN ('MF LOAN INSTALLMENT','MF INTEREST')
			ORDER BY c.transDate asc
			""")
	List<CashBook> getAllMonthlyCollectionsByBusniesMember(@Param("memberId") String memberId);

	@Query("""
			FROM CashBook c
			WHERE c.businessMember.businessMemberId = :memberId
			AND c.accountMasterCode IN ('DF LOAN INSTALLMENT')
			ORDER BY c.transDate asc
			""")
	List<CashBook> getAllDailyCollectionsByBusniesMember(@Param("memberId") String memberId);
	
	
	
	@Query(value = """
			SELECT
			    cb.ACCOUNT_MASTER_TYPE AS type,

			     ABS(
			             COALESCE(SUM(cb.CREDIT), 0) -
			             COALESCE(SUM(cb.DEBIT), 0)
			         ) AS amount
			         
			FROM cash_book cb
			WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR cb.branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND cb.TRANS_DATE <= :toDate
			  AND cb.ACCOUNT_MASTER_TYPE IN ('REVENUES', 'EXPENSES')
			GROUP BY cb.ACCOUNT_MASTER_TYPE
			ORDER BY cb.ACCOUNT_MASTER_TYPE
			""", nativeQuery = true)
	List<RevenueExpenseProfitProjection> getProfitByTranscDate(@Param("toDate") LocalDateTime toDate);

	
	@Query(value = """
			SELECT
			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'DF LOAN INSTALLMENT'
			        THEN CREDIT ELSE 0 END) AS dailyLoanInstallmentsReceived,


			    SUM(CASE
			        WHEN ACCOUNT_MASTER_CODE = 'MF LOAN INSTALLMENT'
			        THEN CREDIT ELSE 0 END) AS monthlyLoanInstallmentsReceived


			FROM cash_book
			 WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR branch_code = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND
			  ACCOUNT_MASTER_CODE IN (
			    'DF LOAN INSTALLMENT',
			    'MF LOAN INSTALLMENT'
			)
						""", nativeQuery = true)
	LoanCollectionWithOutInterestProjection getLoanCollectionDataUptoDate(@Param("toDate") LocalDateTime toDate);

	
	
	
	
	
	// Business collections report - received: installment receipts in the period
	// (:toDate exclusive), same ACTIVE / MATURED split as the target queries in EmiRepo.
	@Query("""
		    SELECT
		        bm.loanType AS loanType,
		        COALESCE(SUM(c.credit), 0) AS amount
		    FROM CashBook c
		    JOIN c.businessMember bm
		    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR c.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND c.transDate >= :fromDate
		      AND c.transDate < :toDate
		      AND c.accountMasterCode IN (
		          'DF LOAN INSTALLMENT',
		          'MF LOAN INSTALLMENT',
		          'MF INTEREST'
		      )
		      AND (
		          bm.endDate IS NULL
		          OR bm.endDate >= :toDate
		      )
		    GROUP BY bm.loanType
		""")
		List<BusniessCollectionProjection> getReceivedCollectionsOfActiveLoans(
		        @Param("fromDate") LocalDateTime fromDate,
		        @Param("toDate") LocalDateTime toDate
		);



		@Query("""
		    SELECT
		        bm.loanType AS loanType,
		        COALESCE(SUM(c.credit), 0) AS amount
		    FROM CashBook c
		    JOIN c.businessMember bm
		    WHERE (:#{T(com.balaji.finance.config.util.BranchContext).filter()} = 'ALL' OR c.branchCode = :#{T(com.balaji.finance.config.util.BranchContext).filter()}) AND c.transDate >= :fromDate
		      AND c.transDate < :toDate
		      AND c.accountMasterCode IN (
		          'DF LOAN INSTALLMENT',
		          'MF LOAN INSTALLMENT',
		          'MF INTEREST'
		      )
		      AND bm.endDate < :toDate
		    GROUP BY bm.loanType
		""")
		List<BusniessCollectionProjection> getReceivedCollectionsOfMaturedLoans(
		        @Param("fromDate") LocalDateTime fromDate,
		        @Param("toDate") LocalDateTime toDate
		);

}