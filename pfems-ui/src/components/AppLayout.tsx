import { useState } from 'react';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import {
  AppBar, Box, CssBaseline, Divider, Drawer, IconButton, List, ListItemButton,
  ListItemIcon, ListItemText, Toolbar, Typography, Avatar, Menu, MenuItem, useMediaQuery,
  useTheme,
} from '@mui/material';
import {
  Menu as MenuIcon, Dashboard, AccountBalance, TrendingUp, Receipt, Assessment,
  CreditCard, DirectionsCar, Summarize, Logout, Person, Gavel, Savings,
} from '@mui/icons-material';
import { useAuth } from '@/context/AuthContext';
import { DRAWER_WIDTH } from '@/utils/constants';

const navItems = [
  { label: 'Dashboard',    path: '/dashboard',            icon: <Dashboard /> },
  { label: 'Accounts',     path: '/accounts',             icon: <AccountBalance /> },
  { label: 'Loans',        path: '/accounts/loans',       icon: <DirectionsCar /> },
  { label: 'Credit Cards', path: '/accounts/credit-cards', icon: <CreditCard /> },
  { label: 'Income',       path: '/income',               icon: <TrendingUp /> },
  { label: 'Transactions', path: '/transactions',         icon: <Receipt /> },
  { label: 'Tax Tracker',  path: '/tax-tracker',          icon: <Gavel /> },
  { label: 'PF Tracker',   path: '/pf-tracker',           icon: <Savings /> },
  { label: 'Summary',      path: '/summary',              icon: <Assessment /> },
  { label: 'Statements',   path: '/statements',           icon: <Summarize /> },
];

export default function AppLayout() {
  const theme    = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('md'));
  const [mobileOpen, setMobileOpen] = useState(false);
  const [anchorEl, setAnchorEl]     = useState<null | HTMLElement>(null);
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const handleLogout = () => { logout(); navigate('/login'); };

  const drawer = (
    <Box>
      <Toolbar sx={{ justifyContent: 'center' }}>
        <Typography variant="h6" sx={{ color: '#FFD54F', fontWeight: 800, letterSpacing: 1 }}>💰 PFEMS</Typography>
      </Toolbar>
      <Divider sx={{ borderColor: 'rgba(255,255,255,0.08)' }} />
      <List sx={{ px: 1 }}>
        {navItems.map((item) => (
          <ListItemButton
            key={item.path}
            selected={location.pathname === item.path}
            onClick={() => { navigate(item.path); if (isMobile) setMobileOpen(false); }}
            sx={{ borderRadius: 2, mb: 0.5 }}
          >
            <ListItemIcon sx={{ minWidth: 40 }}>{item.icon}</ListItemIcon>
            <ListItemText primary={item.label} />
          </ListItemButton>
        ))}
      </List>
    </Box>
  );

  return (
    <Box sx={{ display: 'flex' }}>
      <CssBaseline />

      {/* ── Top bar ──────────────────────────────────────── */}
      <AppBar position="fixed" elevation={0}
        sx={{ width: { md: `calc(100% - ${DRAWER_WIDTH}px)` }, ml: { md: `${DRAWER_WIDTH}px` }, bgcolor: 'background.paper', color: 'text.primary', borderBottom: '2px solid', borderColor: 'divider' }}>
        <Toolbar>
          {isMobile && (
            <IconButton edge="start" onClick={() => setMobileOpen(!mobileOpen)} sx={{ mr: 2 }}>
              <MenuIcon />
            </IconButton>
          )}
          <Typography variant="h6" noWrap sx={{ flexGrow: 1 }}>Personal Finance & Expense Management</Typography>
          <IconButton onClick={(e) => setAnchorEl(e.currentTarget)}>
            <Avatar sx={{ width: 34, height: 34, bgcolor: 'primary.main', fontSize: 14 }}>
              {user?.username?.charAt(0)?.toUpperCase() || <Person />}
            </Avatar>
          </IconButton>
          <Menu anchorEl={anchorEl} open={!!anchorEl} onClose={() => setAnchorEl(null)}>
            <MenuItem disabled><Typography variant="body2">{user?.email}</Typography></MenuItem>
            <Divider />
            <MenuItem onClick={handleLogout}><Logout fontSize="small" sx={{ mr: 1 }} /> Logout</MenuItem>
          </Menu>
        </Toolbar>
      </AppBar>

      {/* ── Sidebar ──────────────────────────────────────── */}
      <Box component="nav" sx={{ width: { md: DRAWER_WIDTH }, flexShrink: 0 }}>
        {isMobile ? (
          <Drawer variant="temporary" open={mobileOpen} onClose={() => setMobileOpen(false)}
            ModalProps={{ keepMounted: true }}
            sx={{ '& .MuiDrawer-paper': { boxSizing: 'border-box', width: DRAWER_WIDTH } }}>
            {drawer}
          </Drawer>
        ) : (
          <Drawer variant="permanent" open
            sx={{ '& .MuiDrawer-paper': { boxSizing: 'border-box', width: DRAWER_WIDTH } }}>
            {drawer}
          </Drawer>
        )}
      </Box>

      {/* ── Content ──────────────────────────────────────── */}
      <Box component="main" sx={{ flexGrow: 1, p: 3, mt: 8, width: { md: `calc(100% - ${DRAWER_WIDTH}px)` } }}>
        <Outlet />
      </Box>
    </Box>
  );
}

