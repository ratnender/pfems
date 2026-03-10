import { useEffect, useState } from 'react';
import {
  Box, Typography, Button, Card, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, Chip, Checkbox, TextField, MenuItem, Grid, IconButton,
  CircularProgress, Dialog, DialogTitle, DialogContent, DialogActions, Alert,
} from '@mui/material';
import { Add, CheckCircle, Delete } from '@mui/icons-material';
import dayjs from 'dayjs';
import { useAuth } from '@/context/AuthContext';
import {
  getTaxByFY, createTaxDeduction, bulkCreateTaxDeduction,
  markTaxSubmitted, deleteTaxDeduction,
} from '@/api/taxDeductionService';
import { fmtCurrency, fmtDate } from '@/utils/format';
import type { TaxDeductionRecord } from '@/types';

const MONTH_NAMES = ['', 'Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

function currentFY(): string {
  const now = dayjs();
  const year = now.month() >= 3 ? now.year() : now.year() - 1; // Indian FY: Apr-Mar
  return `${year}-${String(year + 1).slice(2)}`;
}

function fyOptions(): string[] {
  const fy: string[] = [];
  const base = dayjs().year();
  for (let y = base + 1; y >= base - 4; y--) fy.push(`${y}-${String(y + 1).slice(2)}`);
  return fy;
}

export default function TaxTrackerPage() {
  const { profileId } = useAuth();
  const [fy, setFy]             = useState(currentFY());
  const [records, setRecords]   = useState<TaxDeductionRecord[]>([]);
  const [selected, setSelected] = useState<number[]>([]);
  const [loading, setLoading]   = useState(true);
  const [error, setError]       = useState('');

  // Dialog state
  const [dialogOpen, setDialogOpen]   = useState(false);
  const [dialogMode, setDialogMode]   = useState<'single' | 'bulk' | 'submit'>('single');
  const [formMonth, setFormMonth]     = useState<number>(dayjs().month() + 1);
  const [formMonths, setFormMonths]   = useState<number[]>([]);
  const [formAmount, setFormAmount]   = useState<number>(0);
  const [formTan, setFormTan]         = useState('');
  const [formDesc, setFormDesc]       = useState('');
  const [formDate, setFormDate]       = useState(dayjs().format('YYYY-MM-DD'));

  const load = () => {
    setLoading(true); setSelected([]);
    getTaxByFY(profileId, fy).then(r => setRecords(r.data)).catch(() => setRecords([])).finally(() => setLoading(false));
  };
  useEffect(load, [profileId, fy]);

  const totalDeducted  = records.reduce((s, r) => s + r.taxDeducted, 0);
  const totalSubmitted = records.filter(r => r.submittedTo26as).reduce((s, r) => s + r.taxDeducted, 0);
  const totalPending   = totalDeducted - totalSubmitted;

  const toggleSelect = (id: number) => setSelected(prev => prev.includes(id) ? prev.filter(x => x !== id) : [...prev, id]);
  const selectAll = () => {
    const pendingIds = records.filter(r => !r.submittedTo26as).map(r => r.id);
    setSelected(prev => prev.length === pendingIds.length ? [] : pendingIds);
  };

  const openDialog = (mode: 'single' | 'bulk' | 'submit') => {
    setDialogMode(mode); setDialogOpen(true); setError('');
  };

  const handleSingleCreate = async () => {
    try {
      await createTaxDeduction({ profileId, financialYear: fy, month: formMonth, taxDeducted: formAmount, tanOfDeductor: formTan || undefined, description: formDesc || undefined });
      setDialogOpen(false); load();
    } catch (e: any) { setError(e.response?.data?.message || e.message); }
  };

  const handleBulkCreate = async () => {
    if (formMonths.length === 0) { setError('Select at least one month'); return; }
    try {
      await bulkCreateTaxDeduction({ profileId, financialYear: fy, months: formMonths, taxDeducted: formAmount, tanOfDeductor: formTan || undefined, description: formDesc || undefined });
      setDialogOpen(false); load();
    } catch (e: any) { setError(e.response?.data?.message || e.message); }
  };

  const handleMarkSubmitted = async () => {
    if (selected.length === 0) { setError('Select records first'); return; }
    try {
      await markTaxSubmitted({ ids: selected, submissionDate: formDate });
      setDialogOpen(false); load();
    } catch (e: any) { setError(e.response?.data?.message || e.message); }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Delete this record?')) return;
    await deleteTaxDeduction(id); load();
  };

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3} flexWrap="wrap" gap={2}>
        <Typography variant="h4">Tax Deduction Tracker (26AS)</Typography>
        <Box display="flex" gap={1}>
          <Button variant="contained" startIcon={<Add />} onClick={() => openDialog('single')}>Add Single</Button>
          <Button variant="outlined" startIcon={<Add />} onClick={() => openDialog('bulk')}>Bulk Add</Button>
        </Box>
      </Box>

      {/* Filters + summary */}
      <Grid container spacing={2} mb={3} alignItems="center">
        <Grid size={{ xs: 12, sm: 3 }}>
          <TextField select fullWidth label="Financial Year" value={fy} onChange={e => setFy(e.target.value)}>
            {fyOptions().map(f => <MenuItem key={f} value={f}>{f}</MenuItem>)}
          </TextField>
        </Grid>
        <Grid size={{ xs: 12, sm: 3 }}>
          <Card sx={{ p: 2, textAlign: 'center' }}><Typography variant="caption">Total Deducted</Typography><Typography variant="h6" color="primary">{fmtCurrency(totalDeducted)}</Typography></Card>
        </Grid>
        <Grid size={{ xs: 12, sm: 3 }}>
          <Card sx={{ p: 2, textAlign: 'center' }}><Typography variant="caption">Submitted (26AS)</Typography><Typography variant="h6" color="success.main">{fmtCurrency(totalSubmitted)}</Typography></Card>
        </Grid>
        <Grid size={{ xs: 12, sm: 3 }}>
          <Card sx={{ p: 2, textAlign: 'center' }}><Typography variant="caption">Pending</Typography><Typography variant="h6" color="error.main">{fmtCurrency(totalPending)}</Typography></Card>
        </Grid>
      </Grid>

      {/* Mark submitted action */}
      {selected.length > 0 && (
        <Box mb={2}>
          <Button variant="contained" color="success" startIcon={<CheckCircle />} onClick={() => openDialog('submit')}>
            Mark {selected.length} as Submitted to 26AS
          </Button>
        </Box>
      )}

      {loading ? <Box display="flex" justifyContent="center" mt={5}><CircularProgress /></Box> : (
        <Card>
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell padding="checkbox"><Checkbox checked={selected.length > 0 && selected.length === records.filter(r => !r.submittedTo26as).length} onChange={selectAll} /></TableCell>
                  <TableCell>Month</TableCell>
                  <TableCell>Quarter</TableCell>
                  <TableCell align="right">Tax Deducted</TableCell>
                  <TableCell>26AS Status</TableCell>
                  <TableCell>Submission Date</TableCell>
                  <TableCell>TAN</TableCell>
                  <TableCell>Description</TableCell>
                  <TableCell align="center">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {records.length === 0 ? (
                  <TableRow><TableCell colSpan={9} align="center">No records for FY {fy}. Add tax deductions to track.</TableCell></TableRow>
                ) : records.map(r => (
                  <TableRow key={r.id} hover selected={selected.includes(r.id)}>
                    <TableCell padding="checkbox">
                      <Checkbox checked={selected.includes(r.id)} onChange={() => toggleSelect(r.id)} disabled={r.submittedTo26as} />
                    </TableCell>
                    <TableCell><strong>{MONTH_NAMES[r.month]}</strong></TableCell>
                    <TableCell>{r.quarter || '—'}</TableCell>
                    <TableCell align="right">{fmtCurrency(r.taxDeducted)}</TableCell>
                    <TableCell>
                      <Chip label={r.submittedTo26as ? 'Submitted' : 'Pending'} size="small"
                        color={r.submittedTo26as ? 'success' : 'warning'} variant={r.submittedTo26as ? 'filled' : 'outlined'} />
                    </TableCell>
                    <TableCell>{fmtDate(r.submissionDate)}</TableCell>
                    <TableCell>{r.tanOfDeductor || '—'}</TableCell>
                    <TableCell>{r.description || '—'}</TableCell>
                    <TableCell align="center">
                      <IconButton size="small" onClick={() => handleDelete(r.id)} color="error"><Delete fontSize="small" /></IconButton>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </Card>
      )}

      {/* ── Dialog ── */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} fullWidth maxWidth="sm">
        <DialogTitle>
          {dialogMode === 'single' ? 'Add Tax Deduction' : dialogMode === 'bulk' ? 'Bulk Add Tax Deductions' : 'Mark as Submitted to 26AS'}
        </DialogTitle>
        <DialogContent>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

          {dialogMode === 'submit' ? (
            <TextField fullWidth label="Submission Date" type="date" value={formDate}
              onChange={e => setFormDate(e.target.value)} InputLabelProps={{ shrink: true }} sx={{ mt: 1 }} />
          ) : (
            <Grid container spacing={2} sx={{ mt: 0.5 }}>
              {dialogMode === 'single' && (
                <Grid size={{ xs: 12, sm: 6 }}>
                  <TextField select fullWidth label="Month" value={formMonth} onChange={e => setFormMonth(Number(e.target.value))}>
                    {MONTH_NAMES.slice(1).map((m, i) => <MenuItem key={i + 1} value={i + 1}>{m}</MenuItem>)}
                  </TextField>
                </Grid>
              )}
              {dialogMode === 'bulk' && (
                <Grid size={{ xs: 12 }}>
                  <Typography variant="body2" mb={1}>Select Months:</Typography>
                  <Box display="flex" flexWrap="wrap" gap={1}>
                    {MONTH_NAMES.slice(1).map((m, i) => (
                      <Chip key={i + 1} label={m} clickable variant={formMonths.includes(i + 1) ? 'filled' : 'outlined'}
                        color={formMonths.includes(i + 1) ? 'primary' : 'default'}
                        onClick={() => setFormMonths(prev => prev.includes(i + 1) ? prev.filter(x => x !== i + 1) : [...prev, i + 1])} />
                    ))}
                  </Box>
                </Grid>
              )}
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Tax Deducted (₹)" type="number" inputProps={{ step: '0.01' }}
                  value={formAmount} onChange={e => setFormAmount(Number(e.target.value))} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="TAN of Deductor" value={formTan} onChange={e => setFormTan(e.target.value)} />
              </Grid>
              <Grid size={{ xs: 12 }}>
                <TextField fullWidth label="Description" value={formDesc} onChange={e => setFormDesc(e.target.value)} />
              </Grid>
            </Grid>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={dialogMode === 'single' ? handleSingleCreate : dialogMode === 'bulk' ? handleBulkCreate : handleMarkSubmitted}>
            {dialogMode === 'submit' ? 'Mark Submitted' : 'Create'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}

