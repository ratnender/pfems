import { useState, useEffect } from 'react';
import {
  Box, Typography, Card, Table, TableBody, TableCell, TableContainer, TableHead,
  TableRow, TextField, Button, Chip, CircularProgress, Grid, Dialog, DialogTitle,
  DialogContent, DialogActions, DialogContentText, MenuItem, FormControl, InputLabel,
  Select, ToggleButtonGroup, ToggleButton, Alert, Snackbar, IconButton, Tooltip,
} from '@mui/material';
import { Add, DeleteOutline } from '@mui/icons-material';
import dayjs from 'dayjs';
import { useAuth } from '@/context/AuthContext';
import { getTransactions, createTransaction, deleteTransaction } from '@/api/financeService';
import { getActiveAccounts } from '@/api/accountService';
import { fmtCurrency, fmtDate } from '@/utils/format';
import type { Transaction, TransactionDTO, AccountResponse, TransactionType, ReferenceType } from '@/types';

const TRANSACTION_TYPES: TransactionType[] = ['INCOME', 'EXPENSE', 'INVESTMENT', 'TAX', 'TRANSFER'];
const REFERENCE_TYPES: ReferenceType[]     = ['INCOME_RECORD', 'EXPENSE', 'INVESTMENT', 'STOCK_TRANSACTION', 'TAX_RECORD', 'EMI', 'INSURANCE'];

const INITIAL_FORM: TransactionDTO = {
  profileId: 0,
  accountId: 0,
  transactionType: 'INCOME',
  referenceType: 'INCOME_RECORD',
  debitAmount: undefined,
  creditAmount: undefined,
  transactionDate: dayjs().format('YYYY-MM-DD'),
  description: '',
};

export default function TransactionsPage() {
  const { profileId } = useAuth();
  const [start, setStart] = useState(dayjs().startOf('month').format('YYYY-MM-DD'));
  const [end, setEnd]     = useState(dayjs().endOf('month').format('YYYY-MM-DD'));
  const [rows, setRows]   = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(false);

  // ── Dialog state ──
  const [open, setOpen]         = useState(false);
  const [accounts, setAccounts] = useState<AccountResponse[]>([]);
  const [mode, setMode]         = useState<'CREDIT' | 'DEBIT'>('CREDIT');
  const [form, setForm]         = useState<TransactionDTO>({ ...INITIAL_FORM, profileId });
  const [saving, setSaving]     = useState(false);
  const [snack, setSnack]       = useState<{ open: boolean; msg: string; severity: 'success' | 'error' }>({ open: false, msg: '', severity: 'success' });

  // ── Delete confirmation state ──
  const [deleteTarget, setDeleteTarget] = useState<Transaction | null>(null);
  const [deleting, setDeleting]         = useState(false);

  // ── Load accounts once ──
  useEffect(() => {
    if (profileId) {
      getActiveAccounts(profileId).then(r => setAccounts(r.data));
    }
  }, [profileId]);

  const load = () => {
    setLoading(true);
    getTransactions(profileId, start, end).then(r => setRows(r.data)).finally(() => setLoading(false));
  };

  const openDialog = () => {
    setForm({ ...INITIAL_FORM, profileId });
    setMode('CREDIT');
    setOpen(true);
  };

  const handleChange = (field: keyof TransactionDTO, value: unknown) => {
    setForm(prev => ({ ...prev, [field]: value }));
  };

  const handleSubmit = async () => {
    if (!form.accountId) {
      setSnack({ open: true, msg: 'Please select an account', severity: 'error' });
      return;
    }
    const amount = mode === 'CREDIT' ? form.creditAmount : form.debitAmount;
    if (!amount || amount <= 0) {
      setSnack({ open: true, msg: 'Please enter a valid amount', severity: 'error' });
      return;
    }

    const payload: TransactionDTO = {
      ...form,
      debitAmount: mode === 'DEBIT' ? amount : undefined,
      creditAmount: mode === 'CREDIT' ? amount : undefined,
    };

    setSaving(true);
    try {
      await createTransaction(payload);
      setSnack({ open: true, msg: 'Transaction created successfully!', severity: 'success' });
      setOpen(false);
      load(); // refresh list
    } catch (err: any) {
      setSnack({ open: true, msg: err.response?.data?.message || 'Failed to create transaction', severity: 'error' });
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await deleteTransaction(deleteTarget.id);
      setSnack({ open: true, msg: 'Transaction deleted. Account balance reversed.', severity: 'success' });
      setDeleteTarget(null);
      load();
    } catch (err: any) {
      setSnack({ open: true, msg: err.response?.data?.message || err.response?.data?.error || 'Failed to delete transaction', severity: 'error' });
    } finally {
      setDeleting(false);
    }
  };

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3} flexWrap="wrap" gap={2}>
        <Typography variant="h4">Transactions</Typography>
        <Button variant="contained" startIcon={<Add />} onClick={openDialog}>
          New Transaction
        </Button>
      </Box>

      <Grid container spacing={2} mb={3} alignItems="center">
        <Grid size={{ xs: 12, sm: 4 }}>
          <TextField fullWidth label="Start Date" type="date" value={start} onChange={e => setStart(e.target.value)} InputLabelProps={{ shrink: true }} />
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <TextField fullWidth label="End Date" type="date" value={end} onChange={e => setEnd(e.target.value)} InputLabelProps={{ shrink: true }} />
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <Button variant="contained" fullWidth onClick={load} disabled={loading} sx={{ height: 40 }}>
            {loading ? <CircularProgress size={22} /> : 'Fetch'}
          </Button>
        </Grid>
      </Grid>

      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Date</TableCell>
                <TableCell>Type</TableCell>
                <TableCell>Ref</TableCell>
                <TableCell align="right">Debit</TableCell>
                <TableCell align="right">Credit</TableCell>
                <TableCell>Description</TableCell>
                <TableCell align="center">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {rows.length === 0 ? (
                <TableRow><TableCell colSpan={7} align="center">No transactions. Select a date range and click Fetch.</TableCell></TableRow>
              ) : rows.map(t => (
                <TableRow key={t.id} hover>
                  <TableCell>{fmtDate(t.transactionDate)}</TableCell>
                  <TableCell><Chip label={t.transactionType} size="small" variant="outlined" /></TableCell>
                  <TableCell>{t.referenceType}</TableCell>
                  <TableCell align="right" sx={{ color: 'error.main' }}>{t.debitAmount ? fmtCurrency(t.debitAmount) : '—'}</TableCell>
                  <TableCell align="right" sx={{ color: 'success.main' }}>{t.creditAmount ? fmtCurrency(t.creditAmount) : '—'}</TableCell>
                  <TableCell>{t.description || '—'}</TableCell>
                  <TableCell align="center">
                    <Tooltip title="Delete transaction">
                      <IconButton size="small" color="error" onClick={() => setDeleteTarget(t)}>
                        <DeleteOutline fontSize="small" />
                      </IconButton>
                    </Tooltip>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      </Card>

      {/* ── New Transaction Dialog ── */}
      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="sm">
        <DialogTitle>New Transaction</DialogTitle>
        <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2.5, pt: '16px !important' }}>
          {/* Credit / Debit toggle */}
          <ToggleButtonGroup
            value={mode}
            exclusive
            onChange={(_, v) => { if (v) setMode(v); }}
            fullWidth
            color={mode === 'CREDIT' ? 'success' : 'error'}
          >
            <ToggleButton value="CREDIT">💰 Credit (Money In)</ToggleButton>
            <ToggleButton value="DEBIT">💸 Debit (Money Out)</ToggleButton>
          </ToggleButtonGroup>

          {/* Account selector */}
          <FormControl fullWidth required>
            <InputLabel>Account</InputLabel>
            <Select
              value={form.accountId || ''}
              label="Account"
              onChange={e => handleChange('accountId', Number(e.target.value))}
            >
              {accounts.map(acc => (
                <MenuItem key={acc.id} value={acc.id}>
                  {acc.accountName} — {acc.accountTypeLabel} {acc.bankName ? `(${acc.bankName})` : ''}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          {/* Amount */}
          <TextField
            fullWidth required type="number" label={mode === 'CREDIT' ? 'Credit Amount (₹)' : 'Debit Amount (₹)'}
            value={mode === 'CREDIT' ? (form.creditAmount ?? '') : (form.debitAmount ?? '')}
            onChange={e => {
              const val = e.target.value ? parseFloat(e.target.value) : undefined;
              handleChange(mode === 'CREDIT' ? 'creditAmount' : 'debitAmount', val);
            }}
            inputProps={{ min: 0, step: '0.01' }}
          />

          {/* Transaction Type */}
          <FormControl fullWidth>
            <InputLabel>Transaction Type</InputLabel>
            <Select value={form.transactionType} label="Transaction Type"
              onChange={e => handleChange('transactionType', e.target.value)}>
              {TRANSACTION_TYPES.map(t => <MenuItem key={t} value={t}>{t}</MenuItem>)}
            </Select>
          </FormControl>

          {/* Reference Type */}
          <FormControl fullWidth>
            <InputLabel>Reference Type</InputLabel>
            <Select value={form.referenceType} label="Reference Type"
              onChange={e => handleChange('referenceType', e.target.value)}>
              {REFERENCE_TYPES.map(t => <MenuItem key={t} value={t}>{t}</MenuItem>)}
            </Select>
          </FormControl>

          {/* Transaction Date */}
          <TextField fullWidth required type="date" label="Transaction Date"
            value={form.transactionDate}
            onChange={e => handleChange('transactionDate', e.target.value)}
            InputLabelProps={{ shrink: true }}
          />

          {/* Description */}
          <TextField fullWidth multiline rows={2} label="Description (optional)"
            value={form.description}
            onChange={e => handleChange('description', e.target.value)}
          />
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleSubmit} disabled={saving}
            color={mode === 'CREDIT' ? 'success' : 'error'}>
            {saving ? <CircularProgress size={22} /> : mode === 'CREDIT' ? 'Add Credit' : 'Add Debit'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* ── Delete Confirmation Dialog ── */}
      <Dialog open={!!deleteTarget} onClose={() => setDeleteTarget(null)} maxWidth="xs" fullWidth>
        <DialogTitle>Delete Transaction?</DialogTitle>
        <DialogContent>
          <DialogContentText>
            This will permanently delete this transaction and <strong>reverse its impact on the account balance</strong>.
            {deleteTarget && (
              <Box component="span" display="block" mt={1} sx={{ fontFamily: 'monospace', fontSize: 13 }}>
                {deleteTarget.debitAmount ? `Debit: ${fmtCurrency(deleteTarget.debitAmount)}` : ''}
                {deleteTarget.creditAmount ? `Credit: ${fmtCurrency(deleteTarget.creditAmount)}` : ''}
                {' — '}{fmtDate(deleteTarget.transactionDate)}
                {deleteTarget.description ? ` — ${deleteTarget.description}` : ''}
              </Box>
            )}
          </DialogContentText>
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={() => setDeleteTarget(null)}>Cancel</Button>
          <Button variant="contained" color="error" onClick={handleDelete} disabled={deleting}>
            {deleting ? <CircularProgress size={20} /> : 'Delete'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* ── Snackbar feedback ── */}
      <Snackbar open={snack.open} autoHideDuration={4000} onClose={() => setSnack(prev => ({ ...prev, open: false }))}>
        <Alert severity={snack.severity} onClose={() => setSnack(prev => ({ ...prev, open: false }))} variant="filled">
          {snack.msg}
        </Alert>
      </Snackbar>
    </Box>
  );
}

