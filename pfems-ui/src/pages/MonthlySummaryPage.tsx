import { useState } from 'react';
import { Box, Typography, Card, CardContent, Grid, TextField, Button, CircularProgress } from '@mui/material';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts';
import dayjs from 'dayjs';
import { useAuth } from '@/context/AuthContext';
import { getMonthlySummary } from '@/api/financeService';
import { fmtCurrency, fmtPercent } from '@/utils/format';
import StatCard from '@/components/StatCard';
import { TrendingUp, TrendingDown, Savings, AccountBalance } from '@mui/icons-material';
import type { MonthlySummary } from '@/types';

export default function MonthlySummaryPage() {
  const { profileId } = useAuth();
  const [month, setMonth] = useState(dayjs().format('YYYY-MM'));
  const [data, setData]   = useState<MonthlySummary | null>(null);
  const [loading, setLoading] = useState(false);

  const load = () => {
    setLoading(true);
    const start = dayjs(month).startOf('month').format('YYYY-MM-DD');
    const end   = dayjs(month).endOf('month').format('YYYY-MM-DD');
    getMonthlySummary(profileId, start, end).then(r => setData(r.data)).finally(() => setLoading(false));
  };

  const barData = data ? [
    { name: 'Gross Income',  amount: data.totalGrossIncome },
    { name: 'Net Income',    amount: data.totalNetIncome },
    { name: 'Expenses',      amount: data.totalExpenses },
    { name: 'Tax',           amount: data.totalTaxDeducted },
    { name: 'PF',            amount: (data.totalPfEmployee ?? 0) + (data.totalPfEmployer ?? 0) },
    { name: 'Investments',   amount: data.totalInvestments },
    { name: 'Net Savings',   amount: data.netSavings },
  ] : [];

  return (
    <Box>
      <Typography variant="h4" mb={3}>Monthly Summary</Typography>

      <Grid container spacing={2} mb={3} alignItems="center">
        <Grid size={{ xs: 12, sm: 4 }}>
          <TextField fullWidth label="Month" type="month" value={month} onChange={e => setMonth(e.target.value)} InputLabelProps={{ shrink: true }} />
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <Button variant="contained" onClick={load} disabled={loading} sx={{ height: 40 }}>
            {loading ? <CircularProgress size={22} /> : 'Generate Summary'}
          </Button>
        </Grid>
      </Grid>

      {data && (
        <>
          <Grid container spacing={3} mb={3}>
            <Grid size={{ xs: 12, sm: 6, md: 3 }}><StatCard title="Net Income" value={fmtCurrency(data.totalNetIncome)} icon={<TrendingUp />} color="#2e7d32" /></Grid>
            <Grid size={{ xs: 12, sm: 6, md: 3 }}><StatCard title="Expenses" value={fmtCurrency(data.totalExpenses)} icon={<TrendingDown />} color="#d32f2f" /></Grid>
            <Grid size={{ xs: 12, sm: 6, md: 3 }}><StatCard title="Net Savings" value={fmtCurrency(data.netSavings)} icon={<Savings />} color="#F5A623" /></Grid>
            <Grid size={{ xs: 12, sm: 6, md: 3 }}><StatCard title="Savings Rate" value={fmtPercent(data.savingsRate)} icon={<AccountBalance />} color="#43A047" /></Grid>
          </Grid>

          <Card>
            <CardContent>
              <Typography variant="h6" mb={2}>Breakdown</Typography>
              <ResponsiveContainer width="100%" height={350}>
                <BarChart data={barData}>
                  <XAxis dataKey="name" /><YAxis /><Tooltip formatter={(v: number) => fmtCurrency(v)} />
                  <Bar dataKey="amount" fill="#2E7D32" radius={[6,6,0,0]} />
                </BarChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>
        </>
      )}
    </Box>
  );
}

