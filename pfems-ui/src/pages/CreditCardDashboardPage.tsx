import { useEffect, useState } from 'react';
import { Box, Typography, Card, CardContent, Grid, Chip, CircularProgress, LinearProgress } from '@mui/material';
import { CreditCard } from '@mui/icons-material';
import { useAuth } from '@/context/AuthContext';
import { getCreditCardSummary } from '@/api/accountService';
import { fmtCurrency, fmtDate, fmtPercent } from '@/utils/format';
import StatCard from '@/components/StatCard';
import type { AccountResponse } from '@/types';

export default function CreditCardDashboardPage() {
  const { profileId } = useAuth();
  const [data, setData]       = useState<any>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getCreditCardSummary(profileId).then(r => setData(r.data)).finally(() => setLoading(false));
  }, [profileId]);

  if (loading) return <Box display="flex" justifyContent="center" mt={10}><CircularProgress /></Box>;
  if (!data) return <Typography mt={4}>No credit card data available.</Typography>;

  const cards: AccountResponse[] = data.creditCards || [];

  return (
    <Box>
      <Typography variant="h4" mb={3}>Credit Cards Dashboard</Typography>

      <Grid container spacing={3} mb={3}>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Active Cards" value={String(data.activeCreditCardCount)} icon={<CreditCard />} color="#1B5E20" />
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Total Limit" value={fmtCurrency(data.totalCreditLimit)} icon={<CreditCard />} color="#2E7D32" />
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Outstanding" value={fmtCurrency(data.totalOutstandingAmount)} icon={<CreditCard />} color="#d32f2f" />
        </Grid>
        <Grid size={{ xs: 12, sm: 6, md: 3 }}>
          <StatCard title="Utilization" value={fmtPercent(data.overallUtilizationPercentage)} icon={<CreditCard />}
            color={data.overallUtilizationPercentage > 50 ? '#d32f2f' : '#2e7d32'} />
        </Grid>
      </Grid>

      <Grid container spacing={3}>
        {cards.map((cc) => {
          const utilization = cc.creditLimit && cc.outstandingAmount ? (cc.outstandingAmount / cc.creditLimit) * 100 : 0;
          return (
            <Grid size={{ xs: 12, md: 6, lg: 4 }} key={cc.id}>
              <Card>
                <CardContent>
                  <Box display="flex" justifyContent="space-between" alignItems="center" mb={1}>
                    <Typography variant="h6">{cc.accountName}</Typography>
                    <Chip label={cc.cardNetworkLabel || 'Card'} size="small" color="secondary" variant="outlined" />
                  </Box>
                  {cc.cardLastFourDigits && <Typography variant="body2" color="text.secondary" mb={1}>•••• •••• •••• {cc.cardLastFourDigits}</Typography>}
                  <Typography variant="body2" color="text.secondary" mb={2}>{cc.bankName} {cc.cardHolderName && `• ${cc.cardHolderName}`}</Typography>

                  <Grid container spacing={1}>
                    <Grid size={6}><Typography variant="caption">Credit Limit</Typography><Typography fontWeight={600}>{fmtCurrency(cc.creditLimit)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Available</Typography><Typography fontWeight={600}>{fmtCurrency(cc.availableCreditLimit)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Outstanding</Typography><Typography fontWeight={600} color="error">{fmtCurrency(cc.outstandingAmount)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Total Due</Typography><Typography fontWeight={600}>{fmtCurrency(cc.totalDueAmount)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Min Due</Typography><Typography fontWeight={600}>{fmtCurrency(cc.minimumDueAmount)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Due Date</Typography><Typography fontWeight={600}>{fmtDate(cc.nextPaymentDueDate)}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Billing Day</Typography><Typography fontWeight={600}>{cc.billingCycleDay ?? '—'}</Typography></Grid>
                    <Grid size={6}><Typography variant="caption">Reward Pts</Typography><Typography fontWeight={600}>{cc.rewardPoints?.toLocaleString() ?? '—'}</Typography></Grid>
                  </Grid>

                  <Box mt={2}>
                    <Box display="flex" justifyContent="space-between">
                      <Typography variant="caption">Utilization</Typography>
                      <Typography variant="caption" color={utilization > 50 ? 'error' : 'success.main'}>{utilization.toFixed(0)}%</Typography>
                    </Box>
                    <LinearProgress variant="determinate" value={Math.min(utilization, 100)}
                      color={utilization > 75 ? 'error' : utilization > 50 ? 'warning' : 'success'}
                      sx={{ height: 8, borderRadius: 4 }} />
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

