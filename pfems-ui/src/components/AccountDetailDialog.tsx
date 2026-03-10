import {
  Dialog, DialogTitle, DialogContent, IconButton, Box, Typography, Chip, Divider,
  Grid, LinearProgress, Avatar, Slide, Paper, Fade, Tooltip,
} from '@mui/material';
import type { TransitionProps } from '@mui/material/transitions';
import {
  Close, AccountBalance, CreditCard, DirectionsCar, Savings, TrendingUp,
  CalendarMonth, Person, Notes, LocationOn, Star, Warning,
} from '@mui/icons-material';
import { forwardRef } from 'react';
import { fmtCurrency, fmtDate, fmtPercent } from '@/utils/format';
import type { AccountResponse } from '@/types';

/* ── Slide-up transition ── */
const SlideUp = forwardRef(function Transition(
  props: TransitionProps & { children: React.ReactElement },
  ref: React.Ref<unknown>,
) {
  return <Slide direction="up" ref={ref} {...props} />;
});

/* ── Account type icons + gradient colors ── */
const ACCOUNT_VISUALS: Record<string, { icon: React.ReactNode; gradient: string; emoji: string }> = {
  SALARY:      { icon: <AccountBalance />, gradient: 'linear-gradient(135deg, #1565c0 0%, #42a5f5 100%)', emoji: '💼' },
  SAVINGS:     { icon: <Savings />,        gradient: 'linear-gradient(135deg, #2e7d32 0%, #66bb6a 100%)', emoji: '🏦' },
  CURRENT:     { icon: <AccountBalance />, gradient: 'linear-gradient(135deg, #0d47a1 0%, #1e88e5 100%)', emoji: '🏛️' },
  PF:          { icon: <Savings />,        gradient: 'linear-gradient(135deg, #4a148c 0%, #9c27b0 100%)', emoji: '🔒' },
  PPF:         { icon: <Savings />,        gradient: 'linear-gradient(135deg, #4a148c 0%, #ab47bc 100%)', emoji: '🔐' },
  FD:          { icon: <TrendingUp />,     gradient: 'linear-gradient(135deg, #e65100 0%, #ff9800 100%)', emoji: '📈' },
  RD:          { icon: <TrendingUp />,     gradient: 'linear-gradient(135deg, #bf360c 0%, #ff7043 100%)', emoji: '📊' },
  NPS:         { icon: <Savings />,        gradient: 'linear-gradient(135deg, #1b5e20 0%, #43a047 100%)', emoji: '🏛️' },
  DEMAT:       { icon: <TrendingUp />,     gradient: 'linear-gradient(135deg, #311b92 0%, #7c4dff 100%)', emoji: '📉' },
  WALLET:      { icon: <AccountBalance />, gradient: 'linear-gradient(135deg, #00695c 0%, #26a69a 100%)', emoji: '👛' },
  CREDIT_CARD: { icon: <CreditCard />,     gradient: 'linear-gradient(135deg, #b71c1c 0%, #ef5350 100%)', emoji: '💳' },
  LOAN:        { icon: <DirectionsCar />,  gradient: 'linear-gradient(135deg, #880e4f 0%, #e91e63 100%)', emoji: '🏠' },
  INVESTMENT:  { icon: <TrendingUp />,     gradient: 'linear-gradient(135deg, #006064 0%, #00acc1 100%)', emoji: '💰' },
  OTHER:       { icon: <AccountBalance />, gradient: 'linear-gradient(135deg, #37474f 0%, #78909c 100%)', emoji: '📁' },
};

/* ── Info row helper ── */
function InfoRow({ icon, label, value }: { icon: React.ReactNode; label: string; value: React.ReactNode }) {
  if (value === '—' || value === null || value === undefined) return null;
  return (
    <Box display="flex" alignItems="flex-start" gap={1.5} py={0.8}>
      <Box sx={{ color: 'primary.main', mt: 0.2 }}>{icon}</Box>
      <Box flex={1}>
        <Typography variant="caption" color="text.secondary" display="block" lineHeight={1.2}>{label}</Typography>
        <Typography variant="body2" fontWeight={500}>{value}</Typography>
      </Box>
    </Box>
  );
}

/* ── Stat card inside dialog ── */
function MiniStat({ label, value, color = 'primary.main' }: { label: string; value: string; color?: string }) {
  return (
    <Paper elevation={0} sx={{
      p: 2, textAlign: 'center', borderRadius: 3,
      background: 'linear-gradient(135deg, rgba(0,0,0,0.02) 0%, rgba(0,0,0,0.05) 100%)',
      border: '1px solid', borderColor: 'divider',
      transition: 'transform 0.2s, box-shadow 0.2s',
      '&:hover': { transform: 'translateY(-2px)', boxShadow: '0 4px 12px rgba(0,0,0,0.1)' },
    }}>
      <Typography variant="caption" color="text.secondary" display="block">{label}</Typography>
      <Typography variant="h6" fontWeight={700} color={color} sx={{ mt: 0.5 }}>{value}</Typography>
    </Paper>
  );
}

interface Props {
  account: AccountResponse | null;
  open: boolean;
  onClose: () => void;
}

export default function AccountDetailDialog({ account, open, onClose }: Props) {
  if (!account) return null;

  const vis = ACCOUNT_VISUALS[account.accountType] || ACCOUNT_VISUALS.OTHER;
  const isLoan = account.accountType === 'LOAN';
  const isCC   = account.accountType === 'CREDIT_CARD';

  /* Loan progress: how much paid */
  const loanPaidPercent = isLoan && account.loanAmount && account.outstandingBalance
    ? Math.min(100, Math.round(((account.loanAmount - account.outstandingBalance) / account.loanAmount) * 100))
    : 0;

  /* Credit card utilization */
  const ccUtilization = isCC && account.creditLimit && account.outstandingAmount != null
    ? Math.min(100, Math.round((account.outstandingAmount / account.creditLimit) * 100))
    : 0;

  return (
    <Dialog
      open={open}
      onClose={onClose}
      TransitionComponent={SlideUp}
      fullWidth
      maxWidth="sm"
      PaperProps={{
        sx: { borderRadius: 4, overflowY: 'auto' },
      }}
    >
      {/* ── Hero Header ── */}
      <Box sx={{
        background: vis.gradient,
        color: '#fff',
        position: 'relative',
        p: 3, pb: 4,
      }}>
        {/* Decorative circles — contained in their own clipped layer */}
        <Box sx={{
          position: 'absolute', inset: 0, overflow: 'hidden', pointerEvents: 'none', zIndex: 0,
        }}>
          <Box sx={{
            position: 'absolute', top: -40, right: -40, width: 160, height: 160,
            borderRadius: '50%', background: 'rgba(255,255,255,0.08)',
          }} />
          <Box sx={{
            position: 'absolute', bottom: -30, left: -30, width: 120, height: 120,
            borderRadius: '50%', background: 'rgba(255,255,255,0.06)',
          }} />
        </Box>

        <IconButton onClick={onClose} sx={{ position: 'absolute', top: 8, right: 8, color: 'rgba(255,255,255,0.8)', zIndex: 2 }}>
          <Close />
        </IconButton>

        <Box display="flex" alignItems="center" gap={2} mb={2} sx={{ position: 'relative', zIndex: 1 }}>
          <Avatar sx={{
            width: 56, height: 56, fontSize: 28,
            background: 'rgba(255,255,255,0.2)', backdropFilter: 'blur(10px)',
          }}>
            {vis.emoji}
          </Avatar>
          <Box>
            <Typography variant="h5" fontWeight={700}>{account.accountName}</Typography>
            <Box display="flex" gap={1} alignItems="center" mt={0.5} flexWrap="wrap">
              <Chip label={account.accountTypeLabel} size="small"
                sx={{ bgcolor: 'rgba(255,255,255,0.2)', color: '#fff', fontWeight: 600, fontSize: 11 }} />
              {isLoan && account.loanTypeLabel && (
                <Chip label={account.loanTypeLabel} size="small"
                  sx={{ bgcolor: 'rgba(255,255,255,0.15)', color: '#fff', fontSize: 11 }} />
              )}
              {isCC && account.cardNetworkLabel && (
                <Chip label={account.cardNetworkLabel} size="small"
                  sx={{ bgcolor: 'rgba(255,255,255,0.15)', color: '#fff', fontSize: 11 }} />
              )}
              <Chip label={account.isActive ? '● Active' : '● Inactive'} size="small"
                sx={{ bgcolor: account.isActive ? 'rgba(76,175,80,0.3)' : 'rgba(255,255,255,0.15)', color: '#fff', fontSize: 11 }} />
            </Box>
          </Box>
        </Box>

        {/* Balance hero */}
        <Box sx={{ position: 'relative', zIndex: 1 }}>
          <Typography variant="caption" sx={{ opacity: 0.8 }}>
            {isLoan ? 'Outstanding Balance' : isCC ? 'Outstanding Amount' : 'Current Balance'}
          </Typography>
          <Typography variant="h3" fontWeight={800} sx={{ letterSpacing: -1 }}>
            {fmtCurrency(isLoan ? account.outstandingBalance : isCC ? account.outstandingAmount : account.currentBalance)}
          </Typography>
        </Box>
      </Box>

      <DialogContent sx={{ p: 0 }}>
        {/* ── Quick Stats Row ── */}
        <Fade in timeout={800}>
          <Box sx={{ px: 3, pt: 3, pb: 2 }}>
            <Grid container spacing={1.5}>
              {!isLoan && !isCC && (
                <>
                  <Grid size={{ xs: 4 }}>
                    <MiniStat label="Interest Rate" value={fmtPercent(account.interestRate)} color="success.main" />
                  </Grid>
                  <Grid size={{ xs: 4 }}>
                    <MiniStat label="Credit Limit" value={fmtCurrency(account.creditLimit)} />
                  </Grid>
                  <Grid size={{ xs: 4 }}>
                    <MiniStat label="Opening Date" value={fmtDate(account.openingDate)} color="text.primary" />
                  </Grid>
                </>
              )}
              {isLoan && (
                <>
                  <Grid size={{ xs: 4 }}>
                    <MiniStat label="Loan Amount" value={fmtCurrency(account.loanAmount)} color="error.main" />
                  </Grid>
                  <Grid size={{ xs: 4 }}>
                    <MiniStat label="EMI" value={fmtCurrency(account.emiAmount)} color="warning.main" />
                  </Grid>
                  <Grid size={{ xs: 4 }}>
                    <MiniStat label="Interest" value={fmtPercent(account.interestRate)} color="success.main" />
                  </Grid>
                </>
              )}
              {isCC && (
                <>
                  <Grid size={{ xs: 4 }}>
                    <MiniStat label="Credit Limit" value={fmtCurrency(account.creditLimit)} />
                  </Grid>
                  <Grid size={{ xs: 4 }}>
                    <MiniStat label="Available" value={fmtCurrency(account.availableCreditLimit)} color="success.main" />
                  </Grid>
                  <Grid size={{ xs: 4 }}>
                    <MiniStat label="Reward Pts" value={account.rewardPoints?.toLocaleString() ?? '—'} color="secondary.main" />
                  </Grid>
                </>
              )}
            </Grid>
          </Box>
        </Fade>

        {/* ── Loan Progress Bar ── */}
        {isLoan && account.loanAmount && (
          <Fade in timeout={1000}>
            <Box sx={{ px: 3, pb: 2 }}>
              <Paper elevation={0} sx={{ p: 2, borderRadius: 3, border: '1px solid', borderColor: 'divider' }}>
                <Box display="flex" justifyContent="space-between" mb={1}>
                  <Typography variant="caption" color="text.secondary">Loan Repayment Progress</Typography>
                  <Typography variant="caption" fontWeight={700} color="success.main">{loanPaidPercent}% paid</Typography>
                </Box>
                <LinearProgress
                  variant="determinate" value={loanPaidPercent}
                  sx={{
                    height: 10, borderRadius: 5,
                    bgcolor: 'error.light',
                    '& .MuiLinearProgress-bar': {
                      borderRadius: 5,
                      background: 'linear-gradient(90deg, #66bb6a, #2e7d32)',
                    },
                  }}
                />
                <Box display="flex" justifyContent="space-between" mt={1}>
                  <Typography variant="caption" color="text.secondary">
                    Paid: {fmtCurrency((account.loanAmount ?? 0) - (account.outstandingBalance ?? 0))}
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    Total: {fmtCurrency(account.loanAmount)}
                  </Typography>
                </Box>
              </Paper>
            </Box>
          </Fade>
        )}

        {/* ── Credit Card Utilization Bar ── */}
        {isCC && account.creditLimit && (
          <Fade in timeout={1000}>
            <Box sx={{ px: 3, pb: 2 }}>
              <Paper elevation={0} sx={{ p: 2, borderRadius: 3, border: '1px solid', borderColor: 'divider' }}>
                <Box display="flex" justifyContent="space-between" mb={1}>
                  <Typography variant="caption" color="text.secondary">Credit Utilization</Typography>
                  <Tooltip title={ccUtilization > 75 ? 'High utilization! Try to keep below 30%.' : 'Healthy utilization.'}>
                    <Typography variant="caption" fontWeight={700}
                      color={ccUtilization > 75 ? 'error.main' : ccUtilization > 30 ? 'warning.main' : 'success.main'}>
                      {ccUtilization}% used {ccUtilization > 75 && <Warning sx={{ fontSize: 12, ml: 0.3, verticalAlign: 'middle' }} />}
                    </Typography>
                  </Tooltip>
                </Box>
                <LinearProgress
                  variant="determinate" value={ccUtilization}
                  sx={{
                    height: 10, borderRadius: 5,
                    bgcolor: 'grey.200',
                    '& .MuiLinearProgress-bar': {
                      borderRadius: 5,
                      background: ccUtilization > 75
                        ? 'linear-gradient(90deg, #ef5350, #b71c1c)'
                        : ccUtilization > 30
                          ? 'linear-gradient(90deg, #ffa726, #e65100)'
                          : 'linear-gradient(90deg, #66bb6a, #2e7d32)',
                    },
                  }}
                />
                <Box display="flex" justifyContent="space-between" mt={1}>
                  <Typography variant="caption" color="text.secondary">
                    Used: {fmtCurrency(account.outstandingAmount)}
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    Limit: {fmtCurrency(account.creditLimit)}
                  </Typography>
                </Box>
              </Paper>
            </Box>
          </Fade>
        )}

        <Divider />

        {/* ── Detailed Info Sections ── */}
        <Fade in timeout={1200}>
          <Box sx={{ px: 3, py: 2 }}>
            {/* Bank Details */}
            <Typography variant="overline" color="text.secondary" fontWeight={700} sx={{ mb: 1, display: 'block' }}>
              🏦 Bank Details
            </Typography>
            <InfoRow icon={<AccountBalance fontSize="small" />} label="Bank / Institution" value={account.bankName || '—'} />
            <InfoRow icon={<LocationOn fontSize="small" />} label="Branch" value={account.branchName || '—'} />
            <InfoRow icon={<Notes fontSize="small" />} label="Account Number" value={account.accountNumber || '—'} />
            <InfoRow icon={<Notes fontSize="small" />} label="IFSC Code" value={account.ifscCode || '—'} />

            {/* Dates */}
            {(account.openingDate || account.maturityDate) && (
              <>
                <Divider sx={{ my: 1.5 }} />
                <Typography variant="overline" color="text.secondary" fontWeight={700} sx={{ mb: 1, display: 'block' }}>
                  📅 Key Dates
                </Typography>
                <InfoRow icon={<CalendarMonth fontSize="small" />} label="Opening Date" value={fmtDate(account.openingDate)} />
                <InfoRow icon={<CalendarMonth fontSize="small" />} label="Maturity Date" value={fmtDate(account.maturityDate)} />
              </>
            )}

            {/* Nominee & Notes */}
            {(account.nomineeName || account.notes) && (
              <>
                <Divider sx={{ my: 1.5 }} />
                <Typography variant="overline" color="text.secondary" fontWeight={700} sx={{ mb: 1, display: 'block' }}>
                  👤 Other Info
                </Typography>
                <InfoRow icon={<Person fontSize="small" />} label="Nominee" value={account.nomineeName || '—'} />
                <InfoRow icon={<Notes fontSize="small" />} label="Notes" value={account.notes || '—'} />
              </>
            )}

            {/* ── Loan-Specific Section ── */}
            {isLoan && (
              <>
                <Divider sx={{ my: 1.5 }} />
                <Typography variant="overline" color="text.secondary" fontWeight={700} sx={{ mb: 1, display: 'block' }}>
                  🏠 Loan Details
                </Typography>
                <InfoRow icon={<AccountBalance fontSize="small" />} label="Lender" value={account.lenderName || '—'} />
                <InfoRow icon={<CalendarMonth fontSize="small" />} label="Loan Start" value={fmtDate(account.loanStartDate)} />
                <InfoRow icon={<CalendarMonth fontSize="small" />} label="Loan End" value={fmtDate(account.loanEndDate)} />
                <InfoRow icon={<CalendarMonth fontSize="small" />} label="Next EMI Due" value={fmtDate(account.nextEmiDueDate)} />
                <InfoRow icon={<Notes fontSize="small" />} label="Loan Term" value={account.loanTermMonths ? `${account.loanTermMonths} months` : '—'} />
                <InfoRow icon={<Notes fontSize="small" />} label="Balance Tenure" value={account.balanceTenureMonths ? `${account.balanceTenureMonths} months` : '—'} />
                <InfoRow icon={<Notes fontSize="small" />} label="EMI Day" value={account.emiDayOfMonth ? `${account.emiDayOfMonth}th of every month` : '—'} />
                <InfoRow icon={<Notes fontSize="small" />} label="Processing Fee" value={fmtCurrency(account.processingFee)} />
                <InfoRow icon={<Notes fontSize="small" />} label="Foreclosure Charges" value={fmtPercent(account.foreclosureCharges)} />
              </>
            )}

            {/* ── Credit Card-Specific Section ── */}
            {isCC && (
              <>
                <Divider sx={{ my: 1.5 }} />
                <Typography variant="overline" color="text.secondary" fontWeight={700} sx={{ mb: 1, display: 'block' }}>
                  💳 Card Details
                </Typography>
                <InfoRow icon={<Person fontSize="small" />} label="Card Holder" value={account.cardHolderName || '—'} />
                <InfoRow icon={<CreditCard fontSize="small" />} label="Card Number" value={account.cardLastFourDigits ? `•••• •••• •••• ${account.cardLastFourDigits}` : '—'} />
                <InfoRow icon={<CalendarMonth fontSize="small" />} label="Expiry Date" value={fmtDate(account.cardExpiryDate)} />
                <InfoRow icon={<Notes fontSize="small" />} label="Total Due" value={fmtCurrency(account.totalDueAmount)} />
                <InfoRow icon={<Warning fontSize="small" />} label="Minimum Due" value={fmtCurrency(account.minimumDueAmount)} />
                <InfoRow icon={<CalendarMonth fontSize="small" />} label="Billing Cycle Day" value={account.billingCycleDay ? `${account.billingCycleDay}th` : '—'} />
                <InfoRow icon={<CalendarMonth fontSize="small" />} label="Payment Due Day" value={account.paymentDueDay ? `${account.paymentDueDay}th` : '—'} />
                <InfoRow icon={<CalendarMonth fontSize="small" />} label="Next Payment Due" value={fmtDate(account.nextPaymentDueDate)} />
                <InfoRow icon={<Notes fontSize="small" />} label="Annual Fee" value={fmtCurrency(account.annualFee)} />
                <InfoRow icon={<Star fontSize="small" />} label="Reward Points" value={account.rewardPoints?.toLocaleString() ?? '—'} />
              </>
            )}

            {/* ── Salary-Specific Section ── */}
            {account.accountType === 'SALARY' && (
              <>
                <Divider sx={{ my: 1.5 }} />
                <Typography variant="overline" color="text.secondary" fontWeight={700} sx={{ mb: 1, display: 'block' }}>
                  💼 Salary & CTC Details
                </Typography>
                <InfoRow icon={<AccountBalance fontSize="small" />} label="Employer" value={account.employerName || '—'} />
                <InfoRow icon={<TrendingUp fontSize="small" />} label="Annual CTC" value={fmtCurrency(account.totalCtc)} />
                <InfoRow icon={<Notes fontSize="small" />} label="Basic Salary (Monthly)" value={fmtCurrency(account.basicSalary)} />
                <InfoRow icon={<Notes fontSize="small" />} label="HRA (Monthly)" value={fmtCurrency(account.hra)} />
                <InfoRow icon={<Notes fontSize="small" />} label="LTA (Annual, part of CTC)" value={fmtCurrency(account.lta)} />
                <InfoRow icon={<Notes fontSize="small" />} label="Other Allowances (Monthly)" value={fmtCurrency(account.otherAllowance)} />
                <InfoRow icon={<Notes fontSize="small" />} label="Variable Bonus (Annual, part of CTC)" value={fmtCurrency(account.variableBonus)} />
                <InfoRow icon={<Notes fontSize="small" />} label="Additional Bonus (outside CTC)" value={fmtCurrency(account.additionalBonus)} />
                <InfoRow icon={<Notes fontSize="small" />} label="Monthly PF Deduction" value={fmtCurrency(account.monthlyPfDeduction)} />
                <InfoRow icon={<Notes fontSize="small" />} label="Monthly Tax Deduction (TDS)" value={fmtCurrency(account.monthlyTaxDeduction)} />
              </>
            )}

            {/* ── PF-Specific Section ── */}
            {account.accountType === 'PF' && (
              <>
                <Divider sx={{ my: 1.5 }} />
                <Typography variant="overline" color="text.secondary" fontWeight={700} sx={{ mb: 1, display: 'block' }}>
                  🏦 Provident Fund Details
                </Typography>
                <InfoRow icon={<Notes fontSize="small" />} label="UAN Number" value={account.uanNumber || '—'} />
                <InfoRow icon={<Notes fontSize="small" />} label="PF Account Number" value={account.pfAccountNumber || '—'} />
                <InfoRow icon={<AccountBalance fontSize="small" />} label="Employer" value={account.employerName || '—'} />
                <InfoRow icon={<AccountBalance fontSize="small" />} label="Linked Bank Account" value={account.linkedBankAccountName || '—'} />
              </>
            )}

            {/* ── PPF-Specific Section ── */}
            {account.accountType === 'PPF' && (
              <>
                <Divider sx={{ my: 1.5 }} />
                <Typography variant="overline" color="text.secondary" fontWeight={700} sx={{ mb: 1, display: 'block' }}>
                  🏛️ PPF Details
                </Typography>
                <InfoRow icon={<Notes fontSize="small" />} label="PPF Account Number" value={account.pfAccountNumber || '—'} />
              </>
            )}

            {/* ── Balance As-Of Date ── */}
            {account.balanceAsOfDate && (
              <>
                <Divider sx={{ my: 1.5 }} />
                <InfoRow icon={<CalendarMonth fontSize="small" />} label="Balance as of" value={fmtDate(account.balanceAsOfDate)} />
              </>
            )}

            {/* ── Timestamps ── */}
            <Divider sx={{ my: 1.5 }} />
            <Box display="flex" justifyContent="space-between" pt={1} pb={0.5}>
              <Typography variant="caption" color="text.disabled">Created: {fmtDate(account.createdAt)}</Typography>
              <Typography variant="caption" color="text.disabled">Updated: {fmtDate(account.updatedAt)}</Typography>
            </Box>
          </Box>
        </Fade>
      </DialogContent>
    </Dialog>
  );
}

