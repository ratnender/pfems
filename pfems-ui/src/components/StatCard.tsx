import { Card, CardContent, Typography, Box, type SxProps } from '@mui/material';
import type { ReactNode } from 'react';

interface Props {
  title: string;
  value: string;
  icon: ReactNode;
  color?: string;
  sx?: SxProps;
}

export default function StatCard({ title, value, icon, color = '#2E7D32', sx }: Props) {
  return (
    <Card sx={{ height: '100%', ...sx }}>
      <CardContent>
        <Box display="flex" justifyContent="space-between" alignItems="flex-start">
          <Box>
            <Typography variant="body2" color="text.secondary" gutterBottom>{title}</Typography>
            <Typography variant="h5" fontWeight={700}>{value}</Typography>
          </Box>
          <Box sx={{ bgcolor: `${color}14`, borderRadius: 2, p: 1, color, display: 'flex', alignItems: 'center' }}>
            {icon}
          </Box>
        </Box>
      </CardContent>
    </Card>
  );
}

