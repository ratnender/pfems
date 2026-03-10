import api from './axiosClient';
import type { AuthRequest, AuthResponse, ForgotPasswordRequest, VerifyOtpRequest, ResetPasswordRequest, PasswordResetResponse } from '@/types';

export const login            = (data: AuthRequest)           => api.post<AuthResponse>('/auth/login', data);
export const forgotPassword   = (data: ForgotPasswordRequest) => api.post<PasswordResetResponse>('/auth/forgot-password', data);
export const verifyOtp        = (data: VerifyOtpRequest)      => api.post<PasswordResetResponse>('/auth/verify-otp', data);
export const resetPassword    = (data: ResetPasswordRequest)  => api.post<PasswordResetResponse>('/auth/reset-password', data);

