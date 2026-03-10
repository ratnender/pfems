import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box, Typography, Button, Card, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, IconButton, Chip, Menu, MenuItem, TextField, InputAdornment,
  CircularProgress,
} from '@mui/material';
import { Add, Edit, Delete, MoreVert, Search, Visibility } from '@mui/icons-material';
import { useAuth } from '@/context/AuthContext';
import { getAccountsByProfile, deleteAccount, toggleAccountStatus } from '@/api/accountService';
import { fmtCurrency } from '@/utils/format';
import AccountDetailDialog from '@/components/AccountDetailDialog';
import type { AccountResponse } from '@/types';

export default function AccountListPage() {
  const { profileId } = useAuth();
  const navigate = useNavigate();
  const [accounts, setAccounts] = useState<AccountResponse[]>([]);
  const [search, setSearch]     = useState('');
  const [loading, setLoading]   = useState(true);
  const [menuAnchor, setMenuAnchor] = useState<{ el: HTMLElement; id: number } | null>(null);
  const [selectedAccount, setSelectedAccount] = useState<AccountResponse | null>(null);

  const load = () => {
    setLoading(true);
    getAccountsByProfile(profileId).then(r => setAccounts(r.data)).finally(() => setLoading(false));
  };
  useEffect(load, [profileId]);

  const filtered = accounts.filter(a =>
    a.accountName.toLowerCase().includes(search.toLowerCase()) ||
    a.accountTypeLabel?.toLowerCase().includes(search.toLowerCase()) ||
    a.bankName?.toLowerCase().includes(search.toLowerCase())
  );

  const handleDelete = async (id: number) => {
    if (!confirm('Delete this account?')) return;
    await deleteAccount(id);
    load();
  };

  const handleToggle = async (id: number) => {
    await toggleAccountStatus(id);
    load();
  };

  const chipColor = (type: string) => {
    if (type === 'LOAN') return 'error';
    if (type === 'CREDIT_CARD') return 'warning';
    if (['FD', 'RD', 'PPF', 'NPS'].includes(type)) return 'success';
    return 'primary';
  };

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3} flexWrap="wrap" gap={2}>
        <Typography variant="h4">Accounts</Typography>
        <Button variant="contained" startIcon={<Add />} onClick={() => navigate('/accounts/new')}>
          Add Account
        </Button>
      </Box>

      <TextField fullWidth placeholder="Search by name, type, or bank..." value={search} onChange={e => setSearch(e.target.value)}
        sx={{ mb: 2 }} InputProps={{ startAdornment: <InputAdornment position="start"><Search /></InputAdornment> }} />

      {loading ? <Box display="flex" justifyContent="center" mt={5}><CircularProgress /></Box> : (
        <Card>
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Name</TableCell>
                  <TableCell>Type</TableCell>
                  <TableCell>Bank</TableCell>
                  <TableCell align="right">Balance</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell align="center">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {filtered.length === 0 ? (
                  <TableRow><TableCell colSpan={6} align="center">No accounts found. Click "Add Account" to create one.</TableCell></TableRow>
                ) : filtered.map(acc => (
                  <TableRow key={acc.id} hover sx={{ cursor: 'pointer' }} onClick={() => setSelectedAccount(acc)}>
                    <TableCell>
                      <Typography fontWeight={600}>{acc.accountName}</Typography>
                      {acc.accountNumber && <Typography variant="caption" color="text.secondary">{acc.accountNumber}</Typography>}
                    </TableCell>
                    <TableCell><Chip label={acc.accountTypeLabel} size="small" color={chipColor(acc.accountType)} variant="outlined" /></TableCell>
                    <TableCell>{acc.bankName || '—'}</TableCell>
                    <TableCell align="right">{fmtCurrency(acc.currentBalance)}</TableCell>
                    <TableCell>
                      <Chip label={acc.isActive ? 'Active' : 'Inactive'} size="small"
                        color={acc.isActive ? 'success' : 'default'} />
                    </TableCell>
                    <TableCell align="center">
                      <IconButton size="small" onClick={(e) => { e.stopPropagation(); setMenuAnchor({ el: e.currentTarget, id: acc.id }); }}>
                        <MoreVert fontSize="small" />
                      </IconButton>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </Card>
      )}

      <Menu anchorEl={menuAnchor?.el} open={!!menuAnchor} onClose={() => setMenuAnchor(null)}>
        <MenuItem onClick={() => {
          const acc = accounts.find(a => a.id === menuAnchor?.id);
          if (acc) setSelectedAccount(acc);
          setMenuAnchor(null);
        }}>
          <Visibility fontSize="small" sx={{ mr: 1 }} /> View Details
        </MenuItem>
        <MenuItem onClick={() => { navigate(`/accounts/${menuAnchor?.id}/edit`); setMenuAnchor(null); }}>
          <Edit fontSize="small" sx={{ mr: 1 }} /> Edit
        </MenuItem>
        <MenuItem onClick={() => { handleToggle(menuAnchor!.id); setMenuAnchor(null); }}>Toggle Status</MenuItem>
        <MenuItem onClick={() => { handleDelete(menuAnchor!.id); setMenuAnchor(null); }} sx={{ color: 'error.main' }}>
          <Delete fontSize="small" sx={{ mr: 1 }} /> Delete
        </MenuItem>
      </Menu>

      <AccountDetailDialog
        account={selectedAccount}
        open={!!selectedAccount}
        onClose={() => setSelectedAccount(null)}
      />
    </Box>
  );
}

