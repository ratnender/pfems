import api from './axiosClient';
import type { PfRecord, PfRecordDTO, PfBulkCreateRequest, PfMarkSubmittedRequest } from '@/types';

export const createPfRecord     = (dto: PfRecordDTO) => api.post<PfRecord>('/pf-records', dto);
export const updatePfRecord     = (id: number, dto: PfRecordDTO) => api.put<PfRecord>(`/pf-records/${id}`, dto);
export const bulkCreatePfRecord = (req: PfBulkCreateRequest) => api.post<PfRecord[]>('/pf-records/bulk', req);
export const markPfSubmitted    = (req: PfMarkSubmittedRequest) => api.patch('/pf-records/mark-submitted', req);
export const getPfByProfile     = (profileId: number) => api.get<PfRecord[]>(`/pf-records/profile/${profileId}`);
export const getPfByYear        = (profileId: number, year: number) => api.get<PfRecord[]>(`/pf-records/profile/${profileId}/year/${year}`);
export const getPendingPf       = (profileId: number) => api.get<PfRecord[]>(`/pf-records/profile/${profileId}/pending`);
export const deletePfRecord     = (id: number) => api.delete(`/pf-records/${id}`);

