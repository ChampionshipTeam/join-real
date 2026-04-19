import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { LoginPage } from './pages/LoginPage';
import { RegisterPage } from './pages/RegisterPage';
import { LoginCallbackPage } from './pages/LoginCallbackPage';
import { FeedPage } from './pages/FeedPage';
import { CreateEventPage } from './pages/CreateEventPage';
import { EditEventPage } from './pages/EditEventPage';
import { EventDetailsPage } from './pages/EventDetailsPage';
import { ProfilePage } from './pages/ProfilePage';
import { SettingsPage } from './pages/SettingsPage';
import { NotificationsPage } from './pages/NotificationsPage';
import { ApplicationsPage } from './pages/ApplicationsPage';
import { FavoritesPage } from './pages/FavoritesPage';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false, // Отключаем автообновление при смене фокуса
      retry: false, // Отключаем повторные попытки при ошибке (удобнее для отладки)
      staleTime: 5 * 60 * 1000, // Данные считаются свежими 5 минут
    },
  },
});

// Simple auth check component
const PrivateRoute = ({ children }: { children: React.ReactNode }) => {
  const token = localStorage.getItem('token');
  return token ? <>{children}</> : <Navigate to="/login" />;
};

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <Router>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/login/callback" element={<LoginCallbackPage />} />
          
          <Route path="/" element={
            <PrivateRoute>
              <FeedPage />
            </PrivateRoute>
          } />
          
          <Route path="/events/create" element={
            <PrivateRoute>
              <CreateEventPage />
            </PrivateRoute>
          } />

          <Route path="/events/:id/edit" element={
            <PrivateRoute>
              <EditEventPage />
            </PrivateRoute>
          } />

          <Route path="/events/:id" element={
            <PrivateRoute>
              <EventDetailsPage />
            </PrivateRoute>
          } />

          <Route path="/profile" element={
            <PrivateRoute>
              <ProfilePage />
            </PrivateRoute>
          } />

          <Route path="/profile/:id" element={
            <PrivateRoute>
              <ProfilePage />
            </PrivateRoute>
          } />

          <Route path="/settings" element={
            <PrivateRoute>
              <SettingsPage />
            </PrivateRoute>
          } />

          <Route path="/notifications" element={
            <PrivateRoute>
              <NotificationsPage />
            </PrivateRoute>
          } />

          <Route path="/applications" element={
            <PrivateRoute>
              <ApplicationsPage />
            </PrivateRoute>
          } />

          <Route path="/favorites" element={
            <PrivateRoute>
              <FavoritesPage />
            </PrivateRoute>
          } />
        </Routes>
      </Router>
    </QueryClientProvider>
  );
}

export default App;
