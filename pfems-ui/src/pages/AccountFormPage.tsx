import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  Box, Typography, Card, CardContent, Grid, TextField, Button, MenuItem, Divider,
  CircularProgress, Alert,
} from '@mui/material';
import { useForm, Controller } from 'react-hook-form';
import { useAuth } from '@/context/AuthContext';
import { createAccount, updateAccount, getAccount, getAccountsByProfile } from '@/api/accountService';
import { ACCOUNT_TYPE_LABELS, LOAN_TYPE_LABELS, CARD_NETWORK_LABELS } from '@/utils/constants';
import type { AccountDTO, AccountType, AccountResponse, LoanType, CardNetwork } from '@/types';

export default function AccountFormPage() {
  const { id }       = useParams<{ id: string }>();
  const isEdit       = !!id;
  const { profileId } = useAuth();
  const navigate     = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError]     = useState('');
  const [bankAccounts, setBankAccounts] = useState<AccountResponse[]>([]);

  const { register, handleSubmit, control, watch, reset, formState: { errors } } = useForm<AccountDTO>({
    defaultValues: { profileId, accountType: 'SAVINGS' as AccountType },
  });

  const accountType = watch('accountType');

  useEffect(() => {
    if (isEdit) {
      setLoading(true);
      getAccount(Number(id)).then(r => reset({ ...r.data, profileId })).finally(() => setLoading(false));
    }
  }, [id]);

  // Load salary/savings accounts for PF linked bank account dropdown
  useEffect(() => {
    if (profileId) {
      getAccountsByProfile(profileId).then(r => {
        setBankAccounts(r.data.filter(a => a.isActive && ['SALARY', 'SAVINGS', 'CURRENT'].includes(a.accountType)));
      }).catch(() => {});
    }
  }, [profileId]);

  const onSubmit = async (data: AccountDTO) => {
    setError(''); setLoading(true);
    try {
      if (isEdit) await updateAccount(Number(id), { ...data, profileId });
      else        await createAccount({ ...data, profileId });
      navigate('/accounts');
    } catch (e: any) { setError(e.response?.data?.message || e.message || 'Failed to save account'); }
    finally { setLoading(false); }
  };

  if (loading && isEdit) return <Box display="flex" justifyContent="center" mt={10}><CircularProgress /></Box>;

  return (
    <Box>
      <Typography variant="h4" mb={3}>{isEdit ? 'Edit Account' : 'Add New Account'}</Typography>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      <form onSubmit={handleSubmit(onSubmit)}>
        {/* ── Basic Fields ──────────────────────────────── */}
        <Card sx={{ mb: 3 }}>
          <CardContent>
            <Typography variant="h6" mb={2}>Basic Information</Typography>
            <Grid container spacing={2}>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Account Name" {...register('accountName', { required: 'Required' })}
                  error={!!errors.accountName} helperText={errors.accountName?.message} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller name="accountType" control={control} rules={{ required: 'Required' }}
                  render={({ field }) => (
                    <TextField select fullWidth label="Account Type" {...field}>
                      {Object.entries(ACCOUNT_TYPE_LABELS).map(([k, v]) => <MenuItem key={k} value={k}>{v}</MenuItem>)}
                    </TextField>
                  )} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Account Number" {...register('accountNumber')} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Bank / Institution" {...register('bankName')} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Branch" {...register('branchName')} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="IFSC Code" {...register('ifscCode')} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Current Balance" type="number" inputProps={{ step: '0.01' }} {...register('currentBalance', { valueAsNumber: true })} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Balance As-Of Date" type="date" InputLabelProps={{ shrink: true }} {...register('balanceAsOfDate')}
                  helperText="Date when this balance was last verified" />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Interest Rate (%)" type="number" inputProps={{ step: '0.01', min: 0 }} {...register('interestRate', { valueAsNumber: true })} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Opening Date" type="date" InputLabelProps={{ shrink: true }} {...register('openingDate')} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Nominee Name" {...register('nomineeName')} />
              </Grid>
              <Grid size={{ xs: 12 }}>
                <TextField fullWidth label="Notes" multiline rows={2} {...register('notes')} />
              </Grid>
            </Grid>
          </CardContent>
        </Card>

        {/* ── Salary Account Fields ──────────────────── */}
        {accountType === 'SALARY' && (
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" mb={2}>Salary & CTC Details</Typography>
              <Grid container spacing={2}>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Employer Name" {...register('employerName')} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Annual CTC" type="number" inputProps={{ step: '0.01' }} {...register('totalCtc', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Monthly Basic Salary" type="number" inputProps={{ step: '0.01' }} {...register('basicSalary', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Monthly HRA" type="number" inputProps={{ step: '0.01' }} {...register('hra', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="LTA (Annual, part of CTC)" type="number" inputProps={{ step: '0.01' }} {...register('lta', { valueAsNumber: true })}
                    helperText="Leave Travel Allowance" />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Other Allowances (Monthly)" type="number" inputProps={{ step: '0.01' }} {...register('otherAllowance', { valueAsNumber: true })}
                    helperText="Special, conveyance, medical, etc." />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Variable / Annual Bonus (part of CTC)" type="number" inputProps={{ step: '0.01' }} {...register('variableBonus', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Additional Bonus (outside CTC)" type="number" inputProps={{ step: '0.01' }} {...register('additionalBonus', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Monthly PF Deduction" type="number" inputProps={{ step: '0.01' }} {...register('monthlyPfDeduction', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Monthly Tax Deduction (TDS)" type="number" inputProps={{ step: '0.01' }} {...register('monthlyTaxDeduction', { valueAsNumber: true })} />
                </Grid>
              </Grid>
            </CardContent>
          </Card>
        )}

        {/* ── PF Account Fields ────────────────────────── */}
        {accountType === 'PF' && (
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" mb={2}>Provident Fund Details</Typography>
              <Alert severity="info" sx={{ mb: 2 }}>Only one PF account is allowed per profile.</Alert>
              <Grid container spacing={2}>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="UAN Number" {...register('uanNumber')} placeholder="e.g., 101234567890"
                    helperText="Universal Account Number assigned by EPFO" />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="PF Account Number" {...register('pfAccountNumber')} placeholder="e.g., MH/BOM/12345/000/0012345"
                    helperText="Member ID / PF Account Number from employer" />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Employer Name" {...register('employerName')} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <Controller name="linkedBankAccountId" control={control} render={({ field }) => (
                    <TextField select fullWidth label="Linked Bank Account" {...field} value={field.value ?? ''}
                      helperText="Salary or savings account linked to this PF">
                      <MenuItem value="">— None —</MenuItem>
                      {bankAccounts.map(a => (
                        <MenuItem key={a.id} value={a.id}>
                          {a.accountName} ({a.accountTypeLabel}) — {a.bankName || 'N/A'}
                        </MenuItem>
                      ))}
                    </TextField>
                  )} />
                </Grid>
              </Grid>
            </CardContent>
          </Card>
        )}

        {/* ── PPF Account Fields ───────────────────────── */}
        {accountType === 'PPF' && (
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" mb={2}>Public Provident Fund Details</Typography>
              <Grid container spacing={2}>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="PPF Account Number" {...register('pfAccountNumber')} placeholder="e.g., 1234567890"
                    helperText="PPF account number at bank/post office" />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Maturity Date" type="date" InputLabelProps={{ shrink: true }} {...register('maturityDate')} />
                </Grid>
              </Grid>
            </CardContent>
          </Card>
        )}

        {/* ── FD / RD Fields ───────────────────────────── */}
        {['FD', 'RD'].includes(accountType) && (
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" mb={2}>Deposit Details</Typography>
              <Grid container spacing={2}>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Maturity Date" type="date" InputLabelProps={{ shrink: true }} {...register('maturityDate')} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Credit Limit / Target" type="number" inputProps={{ step: '0.01' }} {...register('creditLimit', { valueAsNumber: true })} />
                </Grid>
              </Grid>
            </CardContent>
          </Card>
        )}

        {/* ── Loan Fields ──────────────────────────────── */}
        {accountType === 'LOAN' && (
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" mb={2}>Loan Details</Typography>
              <Grid container spacing={2}>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <Controller name="loanType" control={control} rules={{ required: 'Required for loans' }}
                    render={({ field }) => (
                      <TextField select fullWidth label="Loan Type" {...field} error={!!errors.loanType} helperText={errors.loanType?.message}>
                        {Object.entries(LOAN_TYPE_LABELS).map(([k, v]) => <MenuItem key={k} value={k}>{v}</MenuItem>)}
                      </TextField>
                    )} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Lender Name" {...register('lenderName')} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Loan Amount" type="number" inputProps={{ step: '0.01' }} {...register('loanAmount', { required: 'Required', valueAsNumber: true })}
                    error={!!errors.loanAmount} helperText={errors.loanAmount?.message} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Outstanding Balance" type="number" inputProps={{ step: '0.01' }} {...register('outstandingBalance', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="EMI Amount" type="number" inputProps={{ step: '0.01' }} {...register('emiAmount', { required: 'Required', valueAsNumber: true })}
                    error={!!errors.emiAmount} helperText={errors.emiAmount?.message} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Loan Term (Months)" type="number" {...register('loanTermMonths', { required: 'Required', valueAsNumber: true })}
                    error={!!errors.loanTermMonths} helperText={errors.loanTermMonths?.message} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Balance Tenure (Months)" type="number" {...register('balanceTenureMonths', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="EMI Day of Month (1-28)" type="number" {...register('emiDayOfMonth', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Loan Start Date" type="date" InputLabelProps={{ shrink: true }} {...register('loanStartDate')} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Loan End Date" type="date" InputLabelProps={{ shrink: true }} {...register('loanEndDate')} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Next EMI Due Date" type="date" InputLabelProps={{ shrink: true }} {...register('nextEmiDueDate')} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Processing Fee" type="number" inputProps={{ step: '0.01' }} {...register('processingFee', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Foreclosure Charges (%)" type="number" inputProps={{ step: '0.01' }} {...register('foreclosureCharges', { valueAsNumber: true })} />
                </Grid>
              </Grid>
            </CardContent>
          </Card>
        )}

        {/* ── Credit Card Fields ────────────────────────── */}
        {accountType === 'CREDIT_CARD' && (
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" mb={2}>Credit Card Details</Typography>
              <Grid container spacing={2}>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <Controller name="cardNetwork" control={control}
                    render={({ field }) => (
                      <TextField select fullWidth label="Card Network" {...field}>
                        {Object.entries(CARD_NETWORK_LABELS).map(([k, v]) => <MenuItem key={k} value={k}>{v}</MenuItem>)}
                      </TextField>
                    )} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Card Holder Name" {...register('cardHolderName')} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Last 4 Digits" {...register('cardLastFourDigits')} inputProps={{ maxLength: 4 }} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Card Expiry Date" type="date" InputLabelProps={{ shrink: true }} {...register('cardExpiryDate')} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Credit Limit" type="number" inputProps={{ step: '0.01' }}
                    {...register('creditLimit', { required: 'Required for credit cards', valueAsNumber: true })}
                    error={!!errors.creditLimit} helperText={errors.creditLimit?.message} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Available Credit Limit" type="number" inputProps={{ step: '0.01' }} {...register('availableCreditLimit', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Outstanding Amount" type="number" inputProps={{ step: '0.01' }} {...register('outstandingAmount', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Total Due Amount" type="number" inputProps={{ step: '0.01' }} {...register('totalDueAmount', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Minimum Due Amount" type="number" inputProps={{ step: '0.01' }} {...register('minimumDueAmount', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Billing Cycle Day (1-28)" type="number" {...register('billingCycleDay', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Payment Due Day (1-28)" type="number" {...register('paymentDueDay', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Next Payment Due Date" type="date" InputLabelProps={{ shrink: true }} {...register('nextPaymentDueDate')} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Annual Fee" type="number" inputProps={{ step: '0.01' }} {...register('annualFee', { valueAsNumber: true })} />
                </Grid>
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField fullWidth label="Reward Points" type="number" {...register('rewardPoints', { valueAsNumber: true })} />
                </Grid>
              </Grid>
            </CardContent>
          </Card>
        )}

        {/* ── Actions ───────────────────────────────────── */}
        <Box display="flex" gap={2}>
          <Button variant="contained" type="submit" size="large" disabled={loading}>
            {loading ? <CircularProgress size={22} /> : isEdit ? 'Update Account' : 'Create Account'}
          </Button>
          <Button variant="outlined" size="large" onClick={() => navigate('/accounts')}>Cancel</Button>
        </Box>
      </form>
    </Box>
  );
}

