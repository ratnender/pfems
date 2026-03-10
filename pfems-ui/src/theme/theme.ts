import { createTheme, alpha } from '@mui/material/styles';

// ── Modern Yellow / Green / Red / White palette ──────────────
const YELLOW  = { main: '#F5A623', light: '#FFD54F', dark: '#E09100', contrastText: '#1a1a1a' };   // warm amber-gold
const GREEN   = { main: '#2E7D32', light: '#4CAF50', dark: '#1B5E20', contrastText: '#ffffff' };   // forest → emerald
const RED     = { main: '#D32F2F', light: '#EF5350', dark: '#B71C1C', contrastText: '#ffffff' };   // vivid red
const WHITE_BG = '#FAFAF7';    // warm off-white page background
const PAPER    = '#FFFFFF';

const theme = createTheme({
  palette: {
    primary:    GREEN,
    secondary:  YELLOW,
    error:      RED,
    success:    { main: '#43A047', light: '#66BB6A', dark: '#2E7D32' },
    warning:    { main: '#F5A623', light: '#FFB74D', dark: '#E09100' },
    info:       { main: '#0288D1', light: '#4FC3F7', dark: '#01579B' },
    background: { default: WHITE_BG, paper: PAPER },
    divider: alpha('#2E7D32', 0.10),
    text: {
      primary:   '#1a1a1a',
      secondary: '#5f6368',
    },
  },
  typography: {
    fontFamily: "'Inter', 'Segoe UI', sans-serif",
    h4: { fontWeight: 700, color: '#1a1a1a' },
    h5: { fontWeight: 600 },
    h6: { fontWeight: 600 },
  },
  shape: { borderRadius: 14 },
  components: {
    MuiCssBaseline: {
      styleOverrides: {
        body: {
          background: `linear-gradient(160deg, ${alpha('#2E7D32', 0.03)} 0%, ${WHITE_BG} 40%, ${alpha('#F5A623', 0.03)} 100%)`,
        },
      },
    },
    MuiAppBar: {
      styleOverrides: {
        root: {
          backgroundColor: PAPER,
          color: '#1a1a1a',
          borderBottom: `2px solid ${alpha('#2E7D32', 0.12)}`,
        },
      },
    },
    MuiDrawer: {
      styleOverrides: {
        paper: {
          backgroundColor: '#1B2A1D',
          color: '#E8F5E9',
          borderRight: 'none',
          backgroundImage: `linear-gradient(180deg, #1B2A1D 0%, #0D1F0F 100%)`,
        },
      },
    },
    MuiListItemButton: {
      styleOverrides: {
        root: {
          borderRadius: 10,
          margin: '2px 8px',
          color: '#A5D6A7',
          '&:hover': {
            backgroundColor: alpha('#4CAF50', 0.15),
            color: '#fff',
          },
          '&.Mui-selected': {
            backgroundColor: alpha('#F5A623', 0.2),
            color: '#FFD54F',
            '&:hover': { backgroundColor: alpha('#F5A623', 0.28) },
          },
        },
      },
    },
    MuiListItemIcon: {
      styleOverrides: {
        root: { color: 'inherit', minWidth: 40 },
      },
    },
    MuiButton: {
      styleOverrides: {
        root: { textTransform: 'none', fontWeight: 600, borderRadius: 10 },
        containedPrimary: {
          background: `linear-gradient(135deg, ${GREEN.main} 0%, ${GREEN.dark} 100%)`,
          boxShadow: `0 4px 14px ${alpha(GREEN.main, 0.35)}`,
          '&:hover': {
            background: `linear-gradient(135deg, ${GREEN.light} 0%, ${GREEN.main} 100%)`,
            boxShadow: `0 6px 20px ${alpha(GREEN.main, 0.4)}`,
          },
        },
        containedSecondary: {
          background: `linear-gradient(135deg, ${YELLOW.main} 0%, ${YELLOW.dark} 100%)`,
          color: '#1a1a1a',
          boxShadow: `0 4px 14px ${alpha(YELLOW.main, 0.35)}`,
          '&:hover': {
            background: `linear-gradient(135deg, ${YELLOW.light} 0%, ${YELLOW.main} 100%)`,
          },
        },
      },
    },
    MuiCard: {
      styleOverrides: {
        root: {
          boxShadow: `0 2px 12px ${alpha('#000', 0.06)}`,
          border: `1px solid ${alpha('#2E7D32', 0.08)}`,
          '&:hover': {
            boxShadow: `0 4px 20px ${alpha('#2E7D32', 0.10)}`,
          },
        },
      },
    },
    MuiChip: {
      styleOverrides: {
        root: { fontWeight: 600 },
        colorPrimary:   { backgroundColor: alpha(GREEN.main, 0.12), color: GREEN.dark },
        colorSecondary: { backgroundColor: alpha(YELLOW.main, 0.15), color: YELLOW.dark },
        colorError:     { backgroundColor: alpha(RED.main, 0.10), color: RED.dark },
        colorSuccess:   { backgroundColor: alpha('#43A047', 0.12), color: '#1B5E20' },
        colorWarning:   { backgroundColor: alpha(YELLOW.main, 0.15), color: '#E09100' },
      },
    },
    MuiTextField: {
      defaultProps: { variant: 'outlined', size: 'small' },
      styleOverrides: {
        root: {
          '& .MuiOutlinedInput-root': {
            '&.Mui-focused fieldset': { borderColor: GREEN.main },
          },
        },
      },
    },
    MuiTableHead: {
      styleOverrides: {
        root: {
          '& .MuiTableCell-root': {
            backgroundColor: alpha(GREEN.main, 0.06),
            fontWeight: 700,
            color: GREEN.dark,
          },
        },
      },
    },
    MuiLinearProgress: {
      styleOverrides: {
        root: { borderRadius: 8, height: 8 },
        colorPrimary: { backgroundColor: alpha(GREEN.main, 0.12) },
      },
    },
    MuiAvatar: {
      styleOverrides: {
        root: { fontWeight: 700 },
      },
    },
  },
});

export default theme;

