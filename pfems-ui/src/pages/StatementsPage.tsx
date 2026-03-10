import { useState } from 'react';
import { Box, Typography, Card, CardContent, Grid, TextField, Button, Alert, CircularProgress } from '@mui/material';
import { Email } from '@mui/icons-material';
import dayjs from 'dayjs';
import { useAuth } from '@/context/AuthContext';
import { exportStatement } from '@/api/financeService';

export default function StatementsPage() {
  const { profileId } = useAuth();
  const [start, setStart] = useState(dayjs().startOf('month').format('YYYY-MM-DD'));
  const [end, setEnd]     = useState(dayjs().endOf('month').format('YYYY-MM-DD'));
  const [loading, setLoading] = useState(false);
  const [msg, setMsg]         = useState('');
  const [error, setError]     = useState('');

  const handleExport = async () => {
    setMsg(''); setError(''); setLoading(true);
    try {
      await exportStatement(profileId, start, end);
      setMsg('Statement export triggered! Check your email shortly.');
    } catch (e: any) { setError(e.response?.data?.message || 'Export failed'); }
    finally { setLoading(false); }
  };

  return (
    <Box>
      <Typography variant="h4" mb={3}>Statements & Export</Typography>

      <Card sx={{ maxWidth: 600 }}>
        <CardContent>
          <Typography variant="h6" mb={2}>Export Statement to Email</Typography>
          <Typography variant="body2" color="text.secondary" mb={3}>
            A detailed financial statement for the selected period will be generated and sent to your registered email.
          </Typography>

          {msg && <Alert severity="success" sx={{ mb: 2 }}>{msg}</Alert>}
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

          <Grid container spacing={2}>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField fullWidth label="Start Date" type="date" value={start} onChange={e => setStart(e.target.value)} InputLabelProps={{ shrink: true }} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField fullWidth label="End Date" type="date" value={end} onChange={e => setEnd(e.target.value)} InputLabelProps={{ shrink: true }} />
            </Grid>
          </Grid>

          <Button variant="contained" startIcon={loading ? <CircularProgress size={20} /> : <Email />}
            onClick={handleExport} disabled={loading} sx={{ mt: 3 }} fullWidth size="large">
            Export & Email Statement
          </Button>
        </CardContent>
      </Card>
    </Box>
  );
}

