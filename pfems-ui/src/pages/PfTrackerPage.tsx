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
  getPfByYear, createPfRecord, bulkCreatePfRecord,
  markPfSubmitted, deletePfRecord,
} from '@/api/pfRecordService';
import { fmtCurrency, fmtDate } from '@/utils/format';
import type { PfRecord } from '@/types';

const MONTH_NAMES = ['', 'Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

function yearOptions(): number[] {
  const y = dayjs().year();
  return [y + 1, y, y - 1, y - 2, y - 3];
}

export default function PfTrackerPage() {
  const { profileId } = useAuth();
  const [year, setYear]           = useState(dayjs().year());
  const [records, setRecords]     = useState<PfRecord[]>([]);
  const [selected, setSelected]   = useState<number[]>([]);
  const [loading, setLoading]     = useState(true);
  const [error, setError]         = useState('');

  // Dialog
  const [dialogOpen, setDialogOpen]     = useState(false);
  const [dialogMode, setDialogMode]     = useState<'single' | 'bulk' | 'submit'>('single');
  const [formMonth, setFormMonth]       = useState(dayjs().month() + 1);
  const [formMonths, setFormMonths]     = useState<number[]>([]);
  const [formEmployee, setFormEmployee] = useState(0);
  const [formEmployer, setFormEmployer] = useState(0);
  const [formVpf, setFormVpf]           = useState(0);
  const [formUan, setFormUan]           = useState('');
  const [formDesc, setFormDesc]         = useState('');
  const [formDate, setFormDate]         = useState(dayjs().format('YYYY-MM-DD'));

  const load = () => {
    setLoading(true); setSelected([]);
    getPfByYear(profileId, year).then(r => setRecords(r.data)).catch(() => setRecords([])).finally(() => setLoading(false));
  };
  useEffect(load, [profileId, year]);

  const totalEmployee  = records.reduce((s, r) => s + r.employeeContribution, 0);
  const totalEmployer  = records.reduce((s, r) => s + r.employerContribution, 0);
  const totalAll       = records.reduce((s, r) => s + r.totalContribution, 0);
  const totalSubmitted = records.filter(r => r.submittedToPassbook).reduce((s, r) => s + r.totalContribution, 0);
  const totalPending   = totalAll - totalSubmitted;

  const toggleSelect = (id: number) => setSelected(prev => prev.includes(id) ? prev.filter(x => x !== id) : [...prev, id]);
  const selectAll = () => {
    const pendingIds = records.filter(r => !r.submittedToPassbook).map(r => r.id);
    setSelected(prev => prev.length === pendingIds.length ? [] : pendingIds);
  };

  const openDialog = (mode: 'single' | 'bulk' | 'submit') => {
    setDialogMode(mode); setDialogOpen(true); setError('');
  };

  const handleSingleCreate = async () => {
    try {
      await createPfRecord({ profileId, year, month: formMonth, employeeContribution: formEmployee, employerContribution: formEmployer, vpfContribution: formVpf || undefined, uanNumber: formUan || undefined, description: formDesc || undefined });
      setDialogOpen(false); load();
    } catch (e: any) { setError(e.response?.data?.message || e.message); }
  };

  const handleBulkCreate = async () => {
    if (formMonths.length === 0) { setError('Select at least one month'); return; }
    try {
      await bulkCreatePfRecord({ profileId, year, months: formMonths, employeeContribution: formEmployee, employerContribution: formEmployer, vpfContribution: formVpf || undefined, uanNumber: formUan || undefined, description: formDesc || undefined });
      setDialogOpen(false); load();
    } catch (e: any) { setError(e.response?.data?.message || e.message); }
  };

  const handleMarkSubmitted = async () => {
    if (selected.length === 0) { setError('Select records first'); return; }
    try {
      await markPfSubmitted({ ids: selected, submissionDate: formDate });
      setDialogOpen(false); load();
    } catch (e: any) { setError(e.response?.data?.message || e.message); }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Delete this record?')) return;
    await deletePfRecord(id); load();
  };

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3} flexWrap="wrap" gap={2}>
        <Typography variant="h4">PF Contribution Tracker</Typography>
        <Box display="flex" gap={1}>
          <Button variant="contained" startIcon={<Add />} onClick={() => openDialog('single')}>Add Single</Button>
          <Button variant="outlined" startIcon={<Add />} onClick={() => openDialog('bulk')}>Bulk Add</Button>
        </Box>
      </Box>

      {/* Filters + summary */}
      <Grid container spacing={2} mb={3} alignItems="center">
        <Grid size={{ xs: 12, sm: 2 }}>
          <TextField select fullWidth label="Year" value={year} onChange={e => setYear(Number(e.target.value))}>
            {yearOptions().map(y => <MenuItem key={y} value={y}>{y}</MenuItem>)}
          </TextField>
        </Grid>
        <Grid size={{ xs: 6, sm: 2 }}>
          <Card sx={{ p: 2, textAlign: 'center' }}><Typography variant="caption">Employee</Typography><Typography variant="h6" color="primary">{fmtCurrency(totalEmployee)}</Typography></Card>
        </Grid>
        <Grid size={{ xs: 6, sm: 2 }}>
          <Card sx={{ p: 2, textAlign: 'center' }}><Typography variant="caption">Employer</Typography><Typography variant="h6" color="secondary">{fmtCurrency(totalEmployer)}</Typography></Card>
        </Grid>
        <Grid size={{ xs: 6, sm: 2 }}>
          <Card sx={{ p: 2, textAlign: 'center' }}><Typography variant="caption">Total</Typography><Typography variant="h6" color="success.main">{fmtCurrency(totalAll)}</Typography></Card>
        </Grid>
        <Grid size={{ xs: 6, sm: 2 }}>
          <Card sx={{ p: 2, textAlign: 'center' }}><Typography variant="caption">In Passbook</Typography><Typography variant="h6" color="success.main">{fmtCurrency(totalSubmitted)}</Typography></Card>
        </Grid>
        <Grid size={{ xs: 6, sm: 2 }}>
          <Card sx={{ p: 2, textAlign: 'center' }}><Typography variant="caption">Pending</Typography><Typography variant="h6" color="error.main">{fmtCurrency(totalPending)}</Typography></Card>
        </Grid>
      </Grid>

      {selected.length > 0 && (
        <Box mb={2}>
          <Button variant="contained" color="success" startIcon={<CheckCircle />} onClick={() => openDialog('submit')}>
            Mark {selected.length} as Submitted to Passbook
          </Button>
        </Box>
      )}

      {loading ? <Box display="flex" justifyContent="center" mt={5}><CircularProgress /></Box> : (
        <Card>
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell padding="checkbox"><Checkbox checked={selected.length > 0 && selected.length === records.filter(r => !r.submittedToPassbook).length} onChange={selectAll} /></TableCell>
                  <TableCell>Month</TableCell>
                  <TableCell align="right">Employee</TableCell>
                  <TableCell align="right">Employer</TableCell>
                  <TableCell align="right">VPF</TableCell>
                  <TableCell align="right">Total</TableCell>
                  <TableCell>Passbook Status</TableCell>
                  <TableCell>Submission Date</TableCell>
                  <TableCell>UAN</TableCell>
                  <TableCell align="center">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {records.length === 0 ? (
                  <TableRow><TableCell colSpan={10} align="center">No PF records for {year}. Add contributions to track.</TableCell></TableRow>
                ) : records.map(r => (
                  <TableRow key={r.id} hover selected={selected.includes(r.id)}>
                    <TableCell padding="checkbox">
                      <Checkbox checked={selected.includes(r.id)} onChange={() => toggleSelect(r.id)} disabled={r.submittedToPassbook} />
                    </TableCell>
                    <TableCell><strong>{MONTH_NAMES[r.month]}</strong></TableCell>
                    <TableCell align="right">{fmtCurrency(r.employeeContribution)}</TableCell>
                    <TableCell align="right">{fmtCurrency(r.employerContribution)}</TableCell>
                    <TableCell align="right">{fmtCurrency(r.vpfContribution)}</TableCell>
                    <TableCell align="right"><strong>{fmtCurrency(r.totalContribution)}</strong></TableCell>
                    <TableCell>
                      <Chip label={r.submittedToPassbook ? 'In Passbook' : 'Pending'} size="small"
                        color={r.submittedToPassbook ? 'success' : 'warning'} variant={r.submittedToPassbook ? 'filled' : 'outlined'} />
                    </TableCell>
                    <TableCell>{fmtDate(r.submissionDate)}</TableCell>
                    <TableCell>{r.uanNumber || '—'}</TableCell>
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
          {dialogMode === 'single' ? 'Add PF Record' : dialogMode === 'bulk' ? 'Bulk Add PF Records' : 'Mark as Submitted to Passbook'}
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
                <TextField fullWidth label="Employee Contribution (₹)" type="number" inputProps={{ step: '0.01' }}
                  value={formEmployee} onChange={e => setFormEmployee(Number(e.target.value))} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="Employer Contribution (₹)" type="number" inputProps={{ step: '0.01' }}
                  value={formEmployer} onChange={e => setFormEmployer(Number(e.target.value))} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="VPF Contribution (₹)" type="number" inputProps={{ step: '0.01' }}
                  value={formVpf} onChange={e => setFormVpf(Number(e.target.value))} />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <TextField fullWidth label="UAN Number" value={formUan} onChange={e => setFormUan(e.target.value)} />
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

