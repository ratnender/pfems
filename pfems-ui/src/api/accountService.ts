import api from './axiosClient';
import type { AccountDTO, AccountResponse } from '@/types';

/* ── CRUD ─────────────────────────────────────────────────── */
export const createAccount       = (data: AccountDTO)                   => api.post<AccountResponse>('/accounts', data);
export const updateAccount       = (id: number, data: AccountDTO)       => api.put<AccountResponse>(`/accounts/${id}`, data);
export const getAccount          = (id: number)                         => api.get<AccountResponse>(`/accounts/${id}`);
export const getAccountsByProfile = (profileId: number)                 => api.get<AccountResponse[]>(`/accounts/profile/${profileId}`);
export const getActiveAccounts   = (profileId: number)                  => api.get<AccountResponse[]>(`/accounts/profile/${profileId}/active`);
export const getAccountsByType   = (profileId: number, type: string)    => api.get<AccountResponse[]>(`/accounts/profile/${profileId}/type/${type}`);
export const deleteAccount       = (id: number)                         => api.delete(`/accounts/${id}`);
export const toggleAccountStatus = (id: number)                         => api.patch<AccountResponse>(`/accounts/${id}/toggle-status`);
export const updateBalance       = (id: number, balance: number)        => api.patch<AccountResponse>(`/accounts/${id}/balance`, null, { params: { balance } });

/* ── Loan ─────────────────────────────────────────────────── */
export const getActiveLoans      = (profileId: number)                  => api.get<AccountResponse[]>(`/accounts/profile/${profileId}/loans`);
export const getLoanSummary      = (profileId: number)                  => api.get(`/accounts/profile/${profileId}/loans/summary`);
export const getUpcomingEmi      = (profileId: number, days = 30)       => api.get<AccountResponse[]>(`/accounts/profile/${profileId}/loans/upcoming-emi`, { params: { daysAhead: days } });

/* ── Credit Card ──────────────────────────────────────────── */
export const getActiveCreditCards   = (profileId: number)               => api.get<AccountResponse[]>(`/accounts/profile/${profileId}/credit-cards`);
export const getCreditCardSummary   = (profileId: number)               => api.get(`/accounts/profile/${profileId}/credit-cards/summary`);
export const getUpcomingCcDues      = (profileId: number, days = 30)    => api.get<AccountResponse[]>(`/accounts/profile/${profileId}/credit-cards/upcoming-due`, { params: { daysAhead: days } });

