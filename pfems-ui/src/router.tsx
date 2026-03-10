import { createBrowserRouter, Navigate } from 'react-router-dom';
import AppLayout            from '@/components/AppLayout';
import ProtectedRoute       from '@/components/ProtectedRoute';
import LoginPage            from '@/pages/LoginPage';
import ForgotPasswordPage   from '@/pages/ForgotPasswordPage';
import DashboardPage        from '@/pages/DashboardPage';
import AccountListPage      from '@/pages/AccountListPage';
import AccountFormPage      from '@/pages/AccountFormPage';
import LoanDashboardPage    from '@/pages/LoanDashboardPage';
import CreditCardDashboardPage from '@/pages/CreditCardDashboardPage';
import IncomeListPage       from '@/pages/IncomeListPage';
import IncomeFormPage       from '@/pages/IncomeFormPage';
import TransactionsPage     from '@/pages/TransactionsPage';
import MonthlySummaryPage   from '@/pages/MonthlySummaryPage';
import StatementsPage       from '@/pages/StatementsPage';
import TaxTrackerPage       from '@/pages/TaxTrackerPage';
import PfTrackerPage        from '@/pages/PfTrackerPage';

const router = createBrowserRouter([
  /* ── Public ─────────────────────────────────────────────── */
  { path: '/login',           element: <LoginPage /> },
  { path: '/forgot-password', element: <ForgotPasswordPage /> },

  /* ── Protected ──────────────────────────────────────────── */
  {
    element: <ProtectedRoute />,
    children: [
      {
        element: <AppLayout />,
        children: [
          { path: '/dashboard',              element: <DashboardPage /> },
          { path: '/accounts',               element: <AccountListPage /> },
          { path: '/accounts/new',           element: <AccountFormPage /> },
          { path: '/accounts/:id/edit',      element: <AccountFormPage /> },
          { path: '/accounts/loans',         element: <LoanDashboardPage /> },
          { path: '/accounts/credit-cards',  element: <CreditCardDashboardPage /> },
          { path: '/income',                 element: <IncomeListPage /> },
          { path: '/income/new',             element: <IncomeFormPage /> },
          { path: '/income/:id/edit',        element: <IncomeFormPage /> },
          { path: '/transactions',           element: <TransactionsPage /> },
          { path: '/tax-tracker',            element: <TaxTrackerPage /> },
          { path: '/pf-tracker',             element: <PfTrackerPage /> },
          { path: '/summary',               element: <MonthlySummaryPage /> },
          { path: '/statements',             element: <StatementsPage /> },
        ],
      },
    ],
  },

  /* ── Catch-all ──────────────────────────────────────────── */
  { path: '/',  element: <Navigate to="/dashboard" replace /> },
  { path: '*',  element: <Navigate to="/dashboard" replace /> },
]);

export default router;

