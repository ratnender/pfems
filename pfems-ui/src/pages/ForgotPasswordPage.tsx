import { useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { Box, Card, CardContent, TextField, Button, Typography, Alert, Stepper, Step, StepLabel, CircularProgress } from '@mui/material';
import { useForm } from 'react-hook-form';
import { forgotPassword, verifyOtp, resetPassword } from '@/api/authService';

export default function ForgotPasswordPage() {
  const [step, setStep]       = useState(0);
  const [token, setToken]     = useState('');
  const [msg, setMsg]         = useState('');
  const [error, setError]     = useState('');
  const [loading, setLoading] = useState(false);

  /* Step 0 — Email */
  const emailForm = useForm<{ email: string }>();
  const onEmail = async (data: { email: string }) => {
    setError(''); setLoading(true);
    try {
      const res = await forgotPassword(data);
      setToken(res.data.token || '');
      setMsg(res.data.message);
      setStep(1);
    } catch (e: any) { setError(e.response?.data?.message || 'Failed to send OTP'); }
    finally { setLoading(false); }
  };

  /* Step 1 — OTP */
  const otpForm = useForm<{ otp: string }>();
  const onOtp = async (data: { otp: string }) => {
    setError(''); setLoading(true);
    try {
      const res = await verifyOtp({ token, otp: data.otp });
      setToken(res.data.token || token);
      setMsg(res.data.message);
      setStep(2);
    } catch (e: any) { setError(e.response?.data?.message || 'Invalid OTP'); }
    finally { setLoading(false); }
  };

  /* Step 2 — New Password */
  const pwForm = useForm<{ newPassword: string; confirmPassword: string }>();
  const onReset = async (data: { newPassword: string; confirmPassword: string }) => {
    setError(''); setLoading(true);
    try {
      const res = await resetPassword({ token, ...data });
      setMsg(res.data.message);
      setStep(3);
    } catch (e: any) { setError(e.response?.data?.message || 'Failed to reset password'); }
    finally { setLoading(false); }
  };

  return (
    <Box display="flex" justifyContent="center" alignItems="center" minHeight="100vh"
         sx={{ background: 'linear-gradient(160deg, #1B5E20 0%, #2E7D32 30%, #FAFAF7 60%, #FFF8E1 100%)' }}>
      <Card sx={{ width: 480, mx: 2, boxShadow: '0 12px 40px rgba(0,0,0,0.12)' }}>
        <CardContent sx={{ p: 4 }}>
          <Typography variant="h5" fontWeight={700} mb={2} textAlign="center">Reset Password</Typography>

          <Stepper activeStep={step} alternativeLabel sx={{ mb: 3 }}>
            {['Email', 'Verify OTP', 'New Password'].map((l) => <Step key={l}><StepLabel>{l}</StepLabel></Step>)}
          </Stepper>

          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          {msg && step > 0 && <Alert severity="success" sx={{ mb: 2 }}>{msg}</Alert>}

          {step === 0 && (
            <form onSubmit={emailForm.handleSubmit(onEmail)}>
              <TextField fullWidth label="Email Address" margin="normal"
                {...emailForm.register('email', { required: 'Email is required' })}
                error={!!emailForm.formState.errors.email} helperText={emailForm.formState.errors.email?.message} />
              <Button fullWidth variant="contained" type="submit" sx={{ mt: 2 }} disabled={loading}>
                {loading ? <CircularProgress size={22} /> : 'Send OTP'}
              </Button>
            </form>
          )}

          {step === 1 && (
            <form onSubmit={otpForm.handleSubmit(onOtp)}>
              <TextField fullWidth label="Enter OTP" margin="normal"
                {...otpForm.register('otp', { required: 'OTP is required', minLength: { value: 6, message: 'OTP must be 6 digits' } })}
                error={!!otpForm.formState.errors.otp} helperText={otpForm.formState.errors.otp?.message} />
              <Button fullWidth variant="contained" type="submit" sx={{ mt: 2 }} disabled={loading}>
                {loading ? <CircularProgress size={22} /> : 'Verify OTP'}
              </Button>
            </form>
          )}

          {step === 2 && (
            <form onSubmit={pwForm.handleSubmit(onReset)}>
              <TextField fullWidth label="New Password" type="password" margin="normal"
                {...pwForm.register('newPassword', { required: 'Required', minLength: { value: 8, message: 'Min 8 characters' } })}
                error={!!pwForm.formState.errors.newPassword} helperText={pwForm.formState.errors.newPassword?.message} />
              <TextField fullWidth label="Confirm Password" type="password" margin="normal"
                {...pwForm.register('confirmPassword', { required: 'Required' })}
                error={!!pwForm.formState.errors.confirmPassword} helperText={pwForm.formState.errors.confirmPassword?.message} />
              <Button fullWidth variant="contained" type="submit" sx={{ mt: 2 }} disabled={loading}>
                {loading ? <CircularProgress size={22} /> : 'Reset Password'}
              </Button>
            </form>
          )}

          {step === 3 && (
            <Box textAlign="center">
              <Alert severity="success" sx={{ mb: 2 }}>Password reset successfully!</Alert>
              <Button component={RouterLink} to="/login" variant="contained">Go to Login</Button>
            </Box>
          )}

          {step < 3 && (
            <Box textAlign="center" mt={2}>
              <Typography variant="body2" component={RouterLink} to="/login" color="primary">← Back to Login</Typography>
            </Box>
          )}
        </CardContent>
      </Card>
    </Box>
  );
}

