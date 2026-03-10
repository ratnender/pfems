import { useEffect, useState } from 'react';
import { Box, Typography, Card, CardContent, Grid, Chip, CircularProgress, LinearProgress } from '@mui/material';
import { DirectionsCar } from '@mui/icons-material';
import { useAuth } from '@/context/AuthContext';
import { getLoanSummary } from '@/api/accountService';
import { fmtCurrency, fmtDate, fmtPercent } from '@/utils/format';
import StatCard from '@/components/StatCard';
import type { AccountResponse } from '@/types';

export default function LoanDashboardPage() {
  const { profileId } = useAuth();
  const [data, setData]       = useState<any>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getLoanSummary(profileId).then(r => setData(r.data)).finally(() => setLoading(false));
  }, [profileId]);

  if (loading) return <Box display="flex" justifyContent="center" mt={10}><CircularProgress /></Box>;
  if (!data) return <Typography mt={4}>No loan data available.</Typography>;

  const loans: AccountResponse[] = data.loans || [];

  return (
    <Box>
      <Typography variant="h4" mb={3}>Loans Dashboard</Typography>

      <Grid container spacing={3} mb={3}>
        <Grid size={{ xs: 12, sm: 4 }}>
          <StatCard title="Active Loans" value={String(data.activeLoanCount)} icon={<DirectionsCar />} color="#d32f2f" />
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <StatCard title="Total Outstanding" value={fmtCurrency(data.totalOutstandingBalance)} icon={<DirectionsCar />} color="#E09100" />
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <StatCard title="Monthly EMI Outflow" value={fmtCurrency(data.totalMonthlyEmiOutflow)} icon={<DirectionsCar />} color="#F5A623" />
        </Grid>
      </Grid>

      <Grid container spacing={3}>
        {loans.map((loan) => {
          const paidPercent = loan.loanAmount && loan.outstandingBalance
            ? ((loan.loanAmount - loan.outstandingBalance) / loan.loanAmount) * 100 : 0;
          return (
            <Grid size={{ xs: 12, md: 6 }} key={loan.id}>
              <Card>
                <CardContent>
                  <Box display="flex" justifyContent="space-between" alignItems="center" mb={1}>
                    <Typography variant="h6">{loan.accountName}</Typography>
                    <Chip label={loan.loanTypeLabel || 'Loan'} size="small" color="error" variant="outlined" />
                  </Box>
                  <Typography variant="body2" color="text.secondary" mb={2}>{loan.lenderName || loan.bankName}</Typography>

                  <Grid container spacing={1}>
                    <Grid size={6}><Typography variant="caption">Loan Amount</Typography><Typography fontWeight={600}>{fmtCurrency(loan.loanAmount)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Outstanding</Typography><Typography fontWeight={600}>{fmtCurrency(loan.outstandingBalance)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">EMI Amount</Typography><Typography fontWeight={600}>{fmtCurrency(loan.emiAmount)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Interest Rate</Typography><Typography fontWeight={600}>{fmtPercent(loan.interestRate)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Next EMI Due</Typography><Typography fontWeight={600}>{fmtDate(loan.nextEmiDueDate)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Balance Tenure</Typography><Typography fontWeight={600}>{loan.balanceTenureMonths ?? '—'} months</Typography></Grid>
                  </Grid>

                  <Box mt={2}>
                    <Box display="flex" justifyContent="space-between"><Typography variant="caption">Repayment Progress</Typography><Typography variant="caption">{paidPercent.toFixed(0)}%</Typography></Box>
                    <LinearProgress variant="determinate" value={paidPercent} sx={{ height: 8, borderRadius: 4 }} />
                  </Box>
                </CardContent>
              </Card>
            </Grid>
          );
        })}
      </Grid>
    </Box>
  );
}

