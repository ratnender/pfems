import { useState } from 'react';
import { useNavigate, Link as RouterLink } from 'react-router-dom';
import { Box, Card, CardContent, TextField, Button, Typography, Alert, CircularProgress } from '@mui/material';
import { LockOutlined } from '@mui/icons-material';
import { useForm } from 'react-hook-form';
import { login as loginApi } from '@/api/authService';
import { useAuth } from '@/context/AuthContext';
import type { AuthRequest } from '@/types';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate   = useNavigate();
  const { register, handleSubmit, formState: { errors } } = useForm<AuthRequest>();
  const [error, setError]     = useState('');
  const [loading, setLoading] = useState(false);

  const onSubmit = async (data: AuthRequest) => {
    setError('');
    setLoading(true);
    try {
      const res = await loginApi(data);
      login(res.data);
      navigate('/dashboard', { replace: true });
    } catch (err: any) {
      setError(err.response?.data?.message || 'Invalid username or password');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box display="flex" justifyContent="center" alignItems="center" minHeight="100vh"
         sx={{ background: 'linear-gradient(160deg, #1B5E20 0%, #2E7D32 30%, #FAFAF7 60%, #FFF8E1 100%)' }}>
      <Card sx={{ width: 420, mx: 2, boxShadow: '0 12px 40px rgba(0,0,0,0.12)' }}>
        <CardContent sx={{ p: 4 }}>
          <Box textAlign="center" mb={3}>
            <LockOutlined sx={{ fontSize: 48, color: 'primary.main', mb: 1 }} />
            <Typography variant="h5" fontWeight={700}>Welcome to PFEMS</Typography>
            <Typography variant="body2" color="text.secondary">Sign in to manage your finances</Typography>
          </Box>

          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

          <form onSubmit={handleSubmit(onSubmit)}>
            <TextField
              fullWidth label="Username" margin="normal"
              {...register('username', { required: 'Username is required' })}
              error={!!errors.username} helperText={errors.username?.message}
            />
            <TextField
              fullWidth label="Password" type="password" margin="normal"
              {...register('password', { required: 'Password is required' })}
              error={!!errors.password} helperText={errors.password?.message}
            />
            <Button fullWidth variant="contained" type="submit" size="large" sx={{ mt: 2, mb: 2 }} disabled={loading}>
              {loading ? <CircularProgress size={24} /> : 'Sign In'}
            </Button>
          </form>

          <Box textAlign="center">
            <Typography variant="body2" component={RouterLink} to="/forgot-password" color="primary">
              Forgot Password?
            </Typography>
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
}

