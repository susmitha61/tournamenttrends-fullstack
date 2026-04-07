import React from 'react';
import { BrowserRouter, Routes, Route, Navigate, useNavigate, useLocation } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import PlayersPage from './pages/PlayersPage';
import RecommendationsPage from './pages/RecommendationsPage';
import UsersPage from './pages/UsersPage';
import ProfilePage from './pages/ProfilePage';
import './styles/globals.css';

function RequireAuth({ children }: { children: React.ReactNode }) {
  const { isLoggedIn } = useAuth();
  const location = useLocation();
  if (!isLoggedIn) return <Navigate to="/login" state={{ from: location }} replace />;
  return <>{children}</>;
}

function RequireAdmin({ children }: { children: React.ReactNode }) {
  const { isLoggedIn, role } = useAuth();
  const location = useLocation();
  if (!isLoggedIn) return <Navigate to="/login" state={{ from: location }} replace />;
  if (role !== 'ADMIN') return <Navigate to="/players" replace />;
  return <>{children}</>;
}

function RedirectIfLoggedIn({ children }: { children: React.ReactNode }) {
  const { isLoggedIn } = useAuth();
  if (isLoggedIn) return <Navigate to="/players" replace />;
  return <>{children}</>;
}

function AppRoutes() {
  const { isLoggedIn } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const activePage = location.pathname.replace('/', '') || 'players';

  const handleNavigate = (page: string) => {
    navigate(`/${page}`);
  };

  return (
    <Routes>
      
      <Route path="/login" element={
        <RedirectIfLoggedIn>
          <LoginPage onGoRegister={() => navigate('/register')} />
        </RedirectIfLoggedIn>
      } />
      <Route path="/register" element={
        <RedirectIfLoggedIn>
          <RegisterPage onGoLogin={() => navigate('/login')} />
        </RedirectIfLoggedIn>
      } />

      
      <Route path="/players" element={
        <RequireAuth>
          <Layout activePage="players" onNavigate={handleNavigate}>
            <PlayersPage />
          </Layout>
        </RequireAuth>
      } />
      <Route path="/recommendations" element={
        <RequireAuth>
          <Layout activePage="recommendations" onNavigate={handleNavigate}>
            <RecommendationsPage />
          </Layout>
        </RequireAuth>
      } />
      <Route path="/users" element={
        <RequireAdmin>
          <Layout activePage="users" onNavigate={handleNavigate}>
            <UsersPage />
          </Layout>
        </RequireAdmin>
      } />
      <Route path="/profile" element={
        <RequireAuth>
          <Layout activePage="profile" onNavigate={handleNavigate}>
            <ProfilePage />
          </Layout>
        </RequireAuth>
      } />

      
      <Route path="/" element={<Navigate to={isLoggedIn ? "/players" : "/login"} replace />} />
      <Route path="*" element={<Navigate to={isLoggedIn ? "/players" : "/login"} replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}