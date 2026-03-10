import api from './axiosClient';
import type { Transaction, MonthlySummary, TransactionDTO } from '@/types';

export const getTransactions = (profileId: number, startDate: string, endDate: string) =>
  api.get<Transaction[]>('/transactions', { params: { profileId, startDate, endDate } });

export const createTransaction = (data: TransactionDTO) =>
  api.post<Transaction>('/transactions', data);

export const deleteTransaction = (id: number) =>
  api.delete(`/transactions/${id}`);

export const getMonthlySummary = (profileId: number, startDate: string, endDate: string) =>
  api.get<MonthlySummary>('/summary/monthly', { params: { profileId, startDate, endDate } });

export const exportStatement = (profileId: number, startDate: string, endDate: string) =>
  api.post('/statements/export', null, { params: { profileId, startDate, endDate } });

