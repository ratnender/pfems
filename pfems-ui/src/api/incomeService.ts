import api from './axiosClient';
import type { IncomeRecordDTO } from '@/types';

export const createIncome          = (data: IncomeRecordDTO)         => api.post('/income', data);
export const updateIncome          = (id: number, data: IncomeRecordDTO) => api.put(`/income/${id}`, data);
export const getIncomeByProfile    = (profileId: number)             => api.get(`/income/profile/${profileId}`);
export const getIncomeById         = (id: number)                    => api.get(`/income/${id}`);
export const deleteIncome          = (id: number)                    => api.delete(`/income/${id}`);

