/* ── Auth ──────────────────────────────────────────────────── */
export interface AuthRequest  { username: string; password: string }
export interface AuthResponse { token: string; userId: number; profileId: number; username: string; email: string }
export interface ForgotPasswordRequest  { email: string }
export interface VerifyOtpRequest  { token: string; otp: string }
export interface ResetPasswordRequest  { token: string; newPassword: string; confirmPassword: string }
export interface PasswordResetResponse { success: boolean; message: string; token?: string; remainingAttempts?: number; expiresInSeconds?: number }

/* ── Account ──────────────────────────────────────────────── */
export type AccountType   = 'SALARY'|'SAVINGS'|'CURRENT'|'PF'|'PPF'|'FD'|'RD'|'NPS'|'DEMAT'|'WALLET'|'CREDIT_CARD'|'LOAN'|'INVESTMENT'|'OTHER';
export type LoanType      = 'AUTO_LOAN'|'HOME_LOAN'|'PERSONAL_LOAN'|'EDUCATION_LOAN'|'GOLD_LOAN'|'BUSINESS_LOAN'|'LOAN_AGAINST_PROPERTY'|'LOAN_AGAINST_FD'|'CREDIT_CARD_LOAN'|'TWO_WHEELER_LOAN'|'OTHER';
export type CardNetwork   = 'VISA'|'MASTERCARD'|'RUPAY'|'AMEX'|'DINERS_CLUB'|'DISCOVER'|'OTHER';

export interface AccountDTO {
  id?: number;
  profileId: number;
  accountName: string;
  accountNumber?: string;
  accountType: AccountType;
  bankName?: string;
  branchName?: string;
  ifscCode?: string;
  currentBalance?: number;
  interestRate?: number;
  creditLimit?: number;
  openingDate?: string;
  maturityDate?: string;
  nomineeName?: string;
  notes?: string;
  /* Loan */
  loanType?: LoanType;
  lenderName?: string;
  loanAmount?: number;
  outstandingBalance?: number;
  emiAmount?: number;
  loanStartDate?: string;
  loanEndDate?: string;
  nextEmiDueDate?: string;
  loanTermMonths?: number;
  balanceTenureMonths?: number;
  emiDayOfMonth?: number;
  processingFee?: number;
  foreclosureCharges?: number;
  /* Credit Card */
  cardNetwork?: CardNetwork;
  cardLastFourDigits?: string;
  cardExpiryDate?: string;
  outstandingAmount?: number;
  totalDueAmount?: number;
  minimumDueAmount?: number;
  availableCreditLimit?: number;
  billingCycleDay?: number;
  paymentDueDay?: number;
  nextPaymentDueDate?: string;
  annualFee?: number;
  rewardPoints?: number;
  cardHolderName?: string;
  /* Salary */
  totalCtc?: number;
  basicSalary?: number;
  hra?: number;
  lta?: number;
  otherAllowance?: number;
  variableBonus?: number;
  additionalBonus?: number;
  monthlyPfDeduction?: number;
  monthlyTaxDeduction?: number;
  employerName?: string;
  /* PF / PPF */
  uanNumber?: string;
  pfAccountNumber?: string;
  linkedBankAccountId?: number;
  /* Balance tracking */
  balanceAsOfDate?: string;
}

export interface AccountResponse extends AccountDTO {
  id: number;
  profileName: string;
  accountTypeLabel: string;
  loanTypeLabel?: string;
  cardNetworkLabel?: string;
  linkedBankAccountName?: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

/* ── Tax Deduction Tracker ────────────────────────────────── */
export interface TaxDeductionRecord {
  id: number;
  profileId: number;
  financialYear: string;
  assessmentYear?: string;
  month: number;
  quarter?: string;
  taxDeducted: number;
  submittedTo26as: boolean;
  submissionDate?: string;
  tanOfDeductor?: string;
  description?: string;
}

export interface TaxDeductionRecordDTO {
  profileId: number;
  financialYear: string;
  month: number;
  taxDeducted: number;
  submittedTo26as?: boolean;
  submissionDate?: string;
  tanOfDeductor?: string;
  description?: string;
}

export interface TaxBulkCreateRequest {
  profileId: number;
  financialYear: string;
  months: number[];
  taxDeducted: number;
  tanOfDeductor?: string;
  description?: string;
}

export interface TaxMarkSubmittedRequest {
  ids: number[];
  submissionDate: string;
}

/* ── PF Tracker ───────────────────────────────────────────── */
export interface PfRecord {
  id: number;
  profileId: number;
  year: number;
  month: number;
  employeeContribution: number;
  employerContribution: number;
  vpfContribution: number;
  totalContribution: number;
  submittedToPassbook: boolean;
  submissionDate?: string;
  uanNumber?: string;
  description?: string;
}

export interface PfRecordDTO {
  profileId: number;
  year: number;
  month: number;
  employeeContribution: number;
  employerContribution: number;
  vpfContribution?: number;
  submittedToPassbook?: boolean;
  submissionDate?: string;
  uanNumber?: string;
  description?: string;
}

export interface PfBulkCreateRequest {
  profileId: number;
  year: number;
  months: number[];
  employeeContribution: number;
  employerContribution: number;
  vpfContribution?: number;
  uanNumber?: string;
  description?: string;
}

export interface PfMarkSubmittedRequest {
  ids: number[];
  submissionDate: string;
}

/* ── Income ───────────────────────────────────────────────── */
export type IncomeType = 'SALARY'|'BONUS'|'DIVIDEND'|'INTEREST'|'OTHER';

export interface IncomeRecordDTO {
  id?: number;
  profileId: number;
  accountId?: number;
  incomeType: IncomeType;
  grossAmount: number;
  netAmount: number;
  pfEmployee?: number;
  pfEmployer?: number;
  taxDeducted?: number;
  otherDeductions?: number;
  transactionDate: string;
  entryDate?: string;
  description?: string;
}

/* ── Transaction ──────────────────────────────────────────── */
export type TransactionType = 'INCOME'|'EXPENSE'|'INVESTMENT'|'TAX'|'TRANSFER';
export type ReferenceType   = 'INCOME_RECORD'|'EXPENSE'|'INVESTMENT'|'STOCK_TRANSACTION'|'TAX_RECORD'|'EMI'|'INSURANCE';

export interface TransactionDTO {
  profileId: number;
  accountId: number;
  transactionType: TransactionType;
  referenceType: ReferenceType;
  debitAmount?: number;
  creditAmount?: number;
  transactionDate: string;
  description?: string;
}

export interface Transaction {
  id: number;
  profileId: number;
  accountId?: number;
  transactionType: string;
  referenceType: string;
  referenceId: number;
  debitAmount: number;
  creditAmount: number;
  transactionDate: string;
  entryDate: string;
  description?: string;
}

/* ── Summary ──────────────────────────────────────────────── */
export interface MonthlySummary {
  profileId: number;
  profileName: string;
  periodStart: string;
  periodEnd: string;
  totalGrossIncome: number;
  totalNetIncome: number;
  totalTaxDeducted: number;
  totalPfEmployee: number;
  totalPfEmployer: number;
  totalExpenses: number;
  recurringExpenses: number;
  oneTimeExpenses: number;
  insuranceExpenses: number;
  emiExpenses: number;
  totalInvestments: number;
  activeInvestmentsValue: number;
  netSavings: number;
  pfGrowth: number;
  savingsRate: number;
}

