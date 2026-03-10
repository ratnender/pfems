import { useEffect, useState } from 'react';
import { Box, Grid, Typography, Card, CardContent, CircularProgress, Chip } from '@mui/material';
import { TrendingUp, TrendingDown, Savings, AccountBalance, CreditCard, DirectionsCar } from '@mui/icons-material';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, PieChart, Pie, Cell, Legend } from 'recharts';
import dayjs from 'dayjs';
import StatCard from '@/components/StatCard';
import { useAuth } from '@/context/AuthContext';
import { getMonthlySummary } from '@/api/financeService';
import { getAccountsByProfile, getLoanSummary, getCreditCardSummary } from '@/api/accountService';
import { fmtCurrency, fmtPercent } from '@/utils/format';
import type { MonthlySummary, AccountResponse } from '@/types';

const PIE_COLORS = ['#2E7D32', '#F5A623', '#D32F2F', '#0288D1', '#7c4dff', '#00838f'];

export default function DashboardPage() {
  const { profileId } = useAuth();
  const [summary, setSummary]     = useState<MonthlySummary | null>(null);
  const [accounts, setAccounts]   = useState<AccountResponse[]>([]);
  const [loanData, setLoanData]   = useState<any>(null);
  const [ccData, setCcData]       = useState<any>(null);
  const [loading, setLoading]     = useState(true);

  useEffect(() => {
    if (!profileId) return;
    const start = dayjs().startOf('month').format('YYYY-MM-DD');
    const end   = dayjs().endOf('month').format('YYYY-MM-DD');
    Promise.all([
      getMonthlySummary(profileId, start, end).catch(e => { console.error('Summary error:', e); return null; }),
      getAccountsByProfile(profileId).catch(e => { console.error('Accounts error:', e); return null; }),
      getLoanSummary(profileId).catch(e => { console.error('Loan error:', e); return null; }),
      getCreditCardSummary(profileId).catch(e => { console.error('CC error:', e); return null; }),
    ]).then(([sumRes, accRes, loanRes, ccRes]) => {
      if (sumRes)  setSummary(sumRes.data);
      if (accRes)  setAccounts(accRes.data);
      if (loanRes) setLoanData(loanRes.data);
      if (ccRes)   setCcData(ccRes.data);
    }).finally(() => setLoading(false));
  }, [profileId]);

  if (loading) return <Box display="flex" justifyContent="center" mt={10}><CircularProgress /></Box>;

  /* ── Derived data ── */
  const totalPfContribution = (summary?.totalPfEmployee ?? 0) + (summary?.totalPfEmployer ?? 0);

  const totalBalance = accounts
    .filter(a => a.isActive && a.accountType !== 'LOAN' && a.accountType !== 'CREDIT_CARD')
    .reduce((sum, a) => sum + (a.currentBalance ?? 0), 0);

  const activeAccountCount = accounts.filter(a => a.isActive).length;

  const pieData = summary ? [
    { name: 'Net Income',   value: summary.totalNetIncome ?? 0 },
    { name: 'Expenses',     value: summary.totalExpenses ?? 0 },
    { name: 'Investments',  value: summary.totalInvestments ?? 0 },
    { name: 'Tax',          value: summary.totalTaxDeducted ?? 0 },
    { name: 'PF',           value: totalPfContribution },
  ].filter(d => d.value > 0) : [];

  const barData = summary ? [
    { name: 'Gross Income', amount: summary.totalGrossIncome ?? 0 },
    { name: 'Net Income',   amount: summary.totalNetIncome ?? 0 },
    { name: 'Expenses',     amount: summary.totalExpenses ?? 0 },
    { name: 'Savings',      amount: summary.netSavings ?? 0 },
  ] : [];

  const noFinancialData = !summary || (
    (summary.totalGrossIncome ?? 0) === 0 &&
    (summary.totalExpenses ?? 0) === 0 &&
    (summary.netSavings ?? 0) === 0
  );

  return (
    <Box>
      <Typography variant="h4" mb={1}>Dashboard</Typography>
      <Typography variant="body2" color="text.secondary" mb={3}>
        {dayjs().format('MMMM YYYY')} Overview • {activeAccountCount} active account{activeAccountCount !== 1 ? 's' : ''}
      </Typography>

      {/* ── Account Total Balance ── */}
      <Grid container spacing={3} mb={3}>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Total Balance"  value={fmtCurrency(totalBalance)}                icon={<AccountBalance />} color="#1B5E20" />
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Net Income"     value={fmtCurrency(summary?.totalNetIncome)}     icon={<TrendingUp />}     color="#2E7D32" />
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Expenses"       value={fmtCurrency(summary?.totalExpenses)}      icon={<TrendingDown />}   color="#D32F2F" />
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Net Savings"    value={fmtCurrency(summary?.netSavings)}         icon={<Savings />}        color="#F5A623" />
        </Grid>
      </Grid>

      {/* ── Second Row Stats ── */}
      <Grid container spacing={3} mb={3}>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Savings Rate"   value={fmtPercent(summary?.savingsRate)}         icon={<TrendingUp />}     color="#43A047" />
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Tax Deducted"   value={fmtCurrency(summary?.totalTaxDeducted)}   icon={<TrendingDown />}   color="#D32F2F" />
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="PF Contribution" value={fmtCurrency(totalPfContribution)}        icon={<Savings />}        color="#E09100" />
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Active Accounts" value={String(activeAccountCount)}               icon={<AccountBalance />} color="#1B5E20" />
        </Grid>
      </Grid>

      {/* ── Charts ─────────────────────────────────────── */}
      {noFinancialData ? (
        <Card sx={{ mb: 3 }}>
          <CardContent sx={{ textAlign: 'center', py: 6 }}>
            <Typography variant="h6" color="text.secondary" gutterBottom>No financial data for {dayjs().format('MMMM YYYY')}</Typography>
            <Typography variant="body2" color="text.disabled">
              Start by adding income records, expenses, or transactions to see your financial overview here.
            </Typography>
          </CardContent>
        </Card>
      ) : (
        <Grid container spacing={3} mb={3}>
          <Grid size={{ xs: 12, md: 7 }}>
            <Card>
              <CardContent>
                <Typography variant="h6" mb={2}>Income vs Expenses</Typography>
                <ResponsiveContainer width="100%" height={300}>
                  <BarChart data={barData}>
                    <XAxis dataKey="name" /><YAxis /><Tooltip formatter={(v: number) => fmtCurrency(v)} />
                    <Bar dataKey="amount" fill="#2E7D32" radius={[6,6,0,0]} />
                  </BarChart>
                </ResponsiveContainer>
              </CardContent>
            </Card>
          </Grid>
          <Grid size={{ xs: 12, md: 5 }}>
            <Card>
              <CardContent>
                <Typography variant="h6" mb={2}>Breakdown</Typography>
                {pieData.length > 0 ? (
                  <ResponsiveContainer width="100%" height={300}>
                    <PieChart>
                      <Pie data={pieData} cx="50%" cy="50%" outerRadius={100} dataKey="value" label>
                        {pieData.map((_, i) => <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />)}
                      </Pie>
                      <Tooltip formatter={(v: number) => fmtCurrency(v)} /><Legend />
                    </PieChart>
                  </ResponsiveContainer>
                ) : (
                  <Box display="flex" justifyContent="center" alignItems="center" height={300}>
                    <Typography color="text.secondary">No breakdown data</Typography>
                  </Box>
                )}
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      )}

      {/* ── Loan & CC Overview ─────────────────────────── */}
      <Grid container spacing={3}>
        <Grid size={{ xs: 12, md: 6 }}>
          <Card>
            <CardContent>
              <Box display="flex" alignItems="center" gap={1} mb={2}>
                <DirectionsCar color="primary" /><Typography variant="h6">Loans Overview</Typography>
              </Box>
              {loanData ? (
                <>
                  <Typography variant="body2">Active Loans: <strong>{loanData.activeLoanCount ?? 0}</strong></Typography>
                  <Typography variant="body2">Total Outstanding: <strong>{fmtCurrency(loanData.totalOutstandingBalance)}</strong></Typography>
                  <Typography variant="body2">Monthly EMI Outflow: <strong>{fmtCurrency(loanData.totalMonthlyEmiOutflow)}</strong></Typography>
                </>
              ) : <Typography color="text.secondary">No loan data</Typography>}
            </CardContent>
          </Card>
        </Grid>
        <Grid size={{ xs: 12, md: 6 }}>
          <Card>
            <CardContent>
              <Box display="flex" alignItems="center" gap={1} mb={2}>
                <CreditCard color="secondary" /><Typography variant="h6">Credit Cards Overview</Typography>
              </Box>
              {ccData ? (
                <>
                  <Typography variant="body2">Active Cards: <strong>{ccData.activeCreditCardCount ?? 0}</strong></Typography>
                  <Typography variant="body2">Total Outstanding: <strong>{fmtCurrency(ccData.totalOutstandingAmount)}</strong></Typography>
                  <Typography variant="body2">Total Due: <strong>{fmtCurrency(ccData.totalDueAmount)}</strong></Typography>
                  <Typography variant="body2">Utilization: <Chip label={fmtPercent(ccData.overallUtilizationPercentage)} size="small" color={ccData.overallUtilizationPercentage > 50 ? 'error' : 'success'} /></Typography>
                </>
              ) : <Typography color="text.secondary">No credit card data</Typography>}
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
}

