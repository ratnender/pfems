import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Box, Typography, Card, CardContent, Grid, TextField, Button, MenuItem, CircularProgress, Alert } from '@mui/material';
import { useForm, Controller } from 'react-hook-form';
import { useAuth } from '@/context/AuthContext';
import { createIncome, updateIncome, getIncomeById } from '@/api/incomeService';
import { getActiveAccounts } from '@/api/accountService';
import { INCOME_TYPE_LABELS } from '@/utils/constants';
import type { IncomeRecordDTO, AccountResponse } from '@/types';

export default function IncomeFormPage() {
  const { id }       = useParams<{ id: string }>();
  const isEdit       = !!id;
  const { profileId } = useAuth();
  const navigate     = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError]     = useState('');
  const [accounts, setAccounts] = useState<AccountResponse[]>([]);

  const { register, handleSubmit, control, reset, formState: { errors } } = useForm<IncomeRecordDTO>({
    defaultValues: { profileId, incomeType: 'SALARY' },
  });

  useEffect(() => {
    getActiveAccounts(profileId).then(r => setAccounts(r.data));
    if (isEdit) {
      setLoading(true);
      getIncomeById(Number(id)).then(r => reset({ ...r.data, profileId })).finally(() => setLoading(false));
    }
  }, [id, profileId]);

  const onSubmit = async (data: IncomeRecordDTO) => {
    setError(''); setLoading(true);
    try {
      if (isEdit) await updateIncome(Number(id), { ...data, profileId });
      else        await createIncome({ ...data, profileId });
      navigate('/income');
    } catch (e: any) { setError(e.response?.data?.message || e.message || 'Failed to save'); }
    finally { setLoading(false); }
  };

  if (loading && isEdit) return <Box display="flex" justifyContent="center" mt={10}><CircularProgress /></Box>;

  return (
    <Box>
      <Typography variant="h4" mb={3}>{isEdit ? 'Edit Income' : 'Add Income Record'}</Typography>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      <form onSubmit={handleSubmit(onSubmit)}>
        <Card>
          <CardContent>
            <Grid container spacing={2}>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller name="incomeType" control={control} rules={{ required: 'Required' }}
                  render={({ field }) => (
                    <TextField select fullWidth label="Income Type" {...field}>
                      {Object.entries(INCOME_TYPE_LABELS).map(([k, v]) => <MenuItem key={k} value={k}>{v}</MenuItem>)}
                    </TextField>
                  )} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller name="accountId" control={control}
                  render={({ field }) => (
                    <TextField select fullWidth label="Credit to Account (optional)" {...field} value={field.value ?? ''}>
                      <MenuItem value="">— None —</MenuItem>
                      {accounts.map(a => <MenuItem key={a.id} value={a.id}>{a.accountName} ({a.accountTypeLabel})</MenuItem>)}
                    </TextField>
                  )} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Gross Amount" type="number"
                  {...register('grossAmount', { required: 'Required', valueAsNumber: true })}
                  error={!!errors.grossAmount} helperText={errors.grossAmount?.message} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Net Amount" type="number"
                  {...register('netAmount', { required: 'Required', valueAsNumber: true })}
                  error={!!errors.netAmount} helperText={errors.netAmount?.message} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="PF (Employee)" type="number" {...register('pfEmployee', { valueAsNumber: true })} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="PF (Employer)" type="number" {...register('pfEmployer', { valueAsNumber: true })} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Tax Deducted (TDS)" type="number" {...register('taxDeducted', { valueAsNumber: true })} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Other Deductions" type="number" {...register('otherDeductions', { valueAsNumber: true })} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Transaction Date" type="date" InputLabelProps={{ shrink: true }}
                  {...register('transactionDate', { required: 'Required' })}
                  error={!!errors.transactionDate} helperText={errors.transactionDate?.message} />
              </Grid>
              <Grid size={{ xs: 12 }}>
                <TextField fullWidth label="Description" multiline rows={2} {...register('description')} />
              </Grid>
            </Grid>
          </CardContent>
        </Card>

        <Box display="flex" gap={2} mt={3}>
          <Button variant="contained" type="submit" size="large" disabled={loading}>
            {loading ? <CircularProgress size={22} /> : isEdit ? 'Update' : 'Create'}
          </Button>
          <Button variant="outlined" size="large" onClick={() => navigate('/income')}>Cancel</Button>
        </Box>
      </form>
    </Box>
  );
}

