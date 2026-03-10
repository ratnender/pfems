import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box, Typography, Button, Card, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, IconButton, Chip, CircularProgress,
} from '@mui/material';
import { Add, Edit, Delete } from '@mui/icons-material';
import { useAuth } from '@/context/AuthContext';
import { getIncomeByProfile, deleteIncome } from '@/api/incomeService';
import { fmtCurrency, fmtDate } from '@/utils/format';

export default function IncomeListPage() {
  const { profileId } = useAuth();
  const navigate = useNavigate();
  const [records, setRecords] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    getIncomeByProfile(profileId).then(r => setRecords(r.data)).finally(() => setLoading(false));
  };
  useEffect(load, [profileId]);

  const handleDelete = async (id: number) => {
    if (!confirm('Delete this income record?')) return;
    await deleteIncome(id);
    load();
  };

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3} flexWrap="wrap" gap={2}>
        <Typography variant="h4">Income Records</Typography>
        <Button variant="contained" startIcon={<Add />} onClick={() => navigate('/income/new')}>Add Income</Button>
      </Box>

      {loading ? <Box display="flex" justifyContent="center" mt={5}><CircularProgress /></Box> : (
        <Card>
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Type</TableCell>
                  <TableCell>Date</TableCell>
                  <TableCell align="right">Gross</TableCell>
                  <TableCell align="right">Net</TableCell>
                  <TableCell align="right">Tax</TableCell>
                  <TableCell>Description</TableCell>
                  <TableCell align="center">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {records.length === 0 ? (
                  <TableRow><TableCell colSpan={7} align="center">No income records. Click "Add Income" to create one.</TableCell></TableRow>
                ) : records.map((r: any) => (
                  <TableRow key={r.id} hover>
                    <TableCell><Chip label={r.incomeType} size="small" color="success" variant="outlined" /></TableCell>
                    <TableCell>{fmtDate(r.transactionDate)}</TableCell>
                    <TableCell align="right">{fmtCurrency(r.grossAmount)}</TableCell>
                    <TableCell align="right">{fmtCurrency(r.netAmount)}</TableCell>
                    <TableCell align="right">{fmtCurrency(r.taxDeducted)}</TableCell>
                    <TableCell>{r.description || '—'}</TableCell>
                    <TableCell align="center">
                      <IconButton size="small" onClick={() => navigate(`/income/${r.id}/edit`)}><Edit fontSize="small" /></IconButton>
                      <IconButton size="small" onClick={() => handleDelete(r.id)} color="error"><Delete fontSize="small" /></IconButton>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </Card>
      )}
    </Box>
  );
}

