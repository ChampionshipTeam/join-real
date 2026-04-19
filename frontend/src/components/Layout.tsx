import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import api from '../api/client';
import { Avatar } from './Avatar';
import { Home, PlusSquare, User, LogOut, Bell, ClipboardList, Star } from 'lucide-react';

interface LayoutProps {
  children: React.ReactNode;
}

export const Layout: React.FC<LayoutProps> = ({ children }) => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const { data: me } = useQuery({
    queryKey: ['me'],
    queryFn: async () => {
      const response = await api.get('/user/me');
      return response.data;
    }
  });

  const handleLogout = () => {
    localStorage.removeItem('token');
    queryClient.clear();
    navigate('/login');
  };

  return (
    <div className="min-h-screen bg-slate-50 flex flex-col">
      {/* Header */}
      <header className="bg-white border-b border-slate-200 sticky top-0 z-50">
        <div className="max-w-5xl mx-auto px-4 h-16 flex items-center justify-between">
          <Link to="/" className="text-xl font-bold flex items-center gap-2">
            <span className="bg-yellow-400 text-slate-900 p-1 rounded-lg">НС</span>
            <span className="hidden sm:inline text-slate-900">На<span className="text-yellow-400">Столье</span></span>
          </Link>

          <nav className="flex items-center gap-1 sm:gap-4">
            <Link to="/" className="p-2 text-slate-600 hover:bg-slate-100 rounded-lg transition-colors" title="Лента">
              <Home className="w-6 h-6" />
            </Link>
            <Link to="/events/create" className="p-2 text-slate-600 hover:bg-slate-100 rounded-lg transition-colors" title="Создать событие">
              <PlusSquare className="w-6 h-6" />
            </Link>
            <Link to="/applications" className="p-2 text-slate-600 hover:bg-slate-100 rounded-lg transition-colors" title="Мои заявки">
              <ClipboardList className="w-6 h-6" />
            </Link>
            <Link to="/favorites" className="p-2 text-slate-600 hover:bg-slate-100 rounded-lg transition-colors" title="Избранное">
              <Star className="w-6 h-6" />
            </Link>
            <Link to="/notifications" className="p-2 text-slate-600 hover:bg-slate-100 rounded-lg transition-colors relative" title="Уведомления">
              <Bell className="w-6 h-6" />
            </Link>
            <Link to="/profile" className="p-1 hover:bg-slate-100 rounded-xl transition-all" title="Профиль">
              <Avatar userId={me?.id} nickname={me?.nickname} size="sm" />
            </Link>
            <button 
              onClick={handleLogout}
              className="p-2 text-slate-600 hover:bg-red-50 hover:text-red-600 rounded-lg transition-colors" 
              title="Выйти"
            >
              <LogOut className="w-6 h-6" />
            </button>
          </nav>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 max-w-5xl mx-auto w-full p-4">
        {children}
      </main>

      {/* Mobile Bottom Nav (optional, for PWA feel) */}
      <div className="sm:hidden bg-white border-t border-slate-200 fixed bottom-0 left-0 right-0 h-16 flex items-center justify-around px-4 z-50">
         <Link to="/" className="flex flex-col items-center text-amber-600">
            <Home className="w-6 h-6" />
            <span className="text-[10px]">Главная</span>
         </Link>
         <Link to="/events/create" className="flex flex-col items-center text-slate-500">
            <PlusSquare className="w-6 h-6" />
            <span className="text-[10px]">Создать</span>
         </Link>
         <Link to="/applications" className="flex flex-col items-center text-slate-500">
            <ClipboardList className="w-6 h-6" />
            <span className="text-[10px]">Заявки</span>
         </Link>
         <Link to="/favorites" className="flex flex-col items-center text-slate-500">
            <Star className="w-6 h-6" />
            <span className="text-[10px]">Избранное</span>
         </Link>
         <Link to="/profile" className="flex flex-col items-center gap-0.5">
            <Avatar userId={me?.id} nickname={me?.nickname} size="sm" />
            <span className="text-[10px] text-slate-500">Профиль</span>
         </Link>
      </div>
      <div className="h-16 sm:hidden"></div> {/* Spacer for bottom nav */}
    </div>
  );
};
