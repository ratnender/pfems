import api from './axiosClient';
import type { TaxDeductionRecord, TaxDeductionRecordDTO, TaxBulkCreateRequest, TaxMarkSubmittedRequest } from '@/types';

export const createTaxDeduction     = (dto: TaxDeductionRecordDTO) => api.post<TaxDeductionRecord>('/tax-deductions', dto);
export const updateTaxDeduction     = (id: number, dto: TaxDeductionRecordDTO) => api.put<TaxDeductionRecord>(`/tax-deductions/${id}`, dto);
export const bulkCreateTaxDeduction = (req: TaxBulkCreateRequest) => api.post<TaxDeductionRecord[]>('/tax-deductions/bulk', req);
export const markTaxSubmitted       = (req: TaxMarkSubmittedRequest) => api.patch('/tax-deductions/mark-submitted', req);
export const getTaxByProfile        = (profileId: number) => api.get<TaxDeductionRecord[]>(`/tax-deductions/profile/${profileId}`);
export const getTaxByFY             = (profileId: number, fy: string) => api.get<TaxDeductionRecord[]>(`/tax-deductions/profile/${profileId}/fy/${fy}`);
export const getPendingTax          = (profileId: number) => api.get<TaxDeductionRecord[]>(`/tax-deductions/profile/${profileId}/pending`);
export const deleteTaxDeduction     = (id: number) => api.delete(`/tax-deductions/${id}`);

