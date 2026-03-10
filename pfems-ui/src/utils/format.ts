import dayjs from 'dayjs';

export const fmtCurrency = (v?: number | null) =>
  v == null ? '—' : new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(v);

export const fmtDate = (v?: string | null) =>
  v ? dayjs(v).format('DD MMM YYYY') : '—';

export const fmtPercent = (v?: number | null) =>
  v == null ? '—' : `${v.toFixed(2)}%`;

