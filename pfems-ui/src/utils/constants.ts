import type { AccountType, LoanType, CardNetwork, IncomeType } from '@/types';

export const ACCOUNT_TYPE_LABELS: Record<AccountType, string> = {
  SALARY: 'Salary Account', SAVINGS: 'Savings Account', CURRENT: 'Current Account',
  PF: 'Provident Fund', PPF: 'Public Provident Fund', FD: 'Fixed Deposit',
  RD: 'Recurring Deposit', NPS: 'National Pension Scheme', DEMAT: 'Demat Account',
  WALLET: 'Digital Wallet', CREDIT_CARD: 'Credit Card', LOAN: 'Loan Account',
  INVESTMENT: 'Investment Account', OTHER: 'Other',
};

export const LOAN_TYPE_LABELS: Record<LoanType, string> = {
  AUTO_LOAN: 'Auto / Car Loan', HOME_LOAN: 'Home Loan / Mortgage',
  PERSONAL_LOAN: 'Personal Loan', EDUCATION_LOAN: 'Education Loan',
  GOLD_LOAN: 'Gold Loan', BUSINESS_LOAN: 'Business Loan',
  LOAN_AGAINST_PROPERTY: 'Loan Against Property', LOAN_AGAINST_FD: 'Loan Against FD',
  CREDIT_CARD_LOAN: 'Credit Card Loan / EMI', TWO_WHEELER_LOAN: 'Two-Wheeler Loan', OTHER: 'Other Loan',
};

export const CARD_NETWORK_LABELS: Record<CardNetwork, string> = {
  VISA: 'Visa', MASTERCARD: 'Mastercard', RUPAY: 'RuPay',
  AMEX: 'American Express', DINERS_CLUB: 'Diners Club', DISCOVER: 'Discover', OTHER: 'Other',
};

export const INCOME_TYPE_LABELS: Record<IncomeType, string> = {
  SALARY: 'Salary', BONUS: 'Bonus', DIVIDEND: 'Dividend', INTEREST: 'Interest', OTHER: 'Other',
};

export const DRAWER_WIDTH = 260;

