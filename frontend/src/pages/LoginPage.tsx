import React, { useState, useEffect } from 'react';
import { useNavigate, Link, useLocation } from 'react-router-dom';
import api from '../api/client';
import { LogIn, Mail, Lock } from 'lucide-react';

export const LoginPage = () => {
  const [login, setLogin] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const location = useLocation();

  useEffect(() => {
    const params = new URLSearchParams(location.search);
    const errorParam = params.get('error');
    if (errorParam) {
      let decodedError = decodeURIComponent(errorParam);
      if (decodedError.includes('Email already taken')) {
        decodedError = 'Этот email уже зарегистрирован. Войдите по паролю для привязки аккаунта.';
      }
      setError(decodedError);
    }
  }, [location]);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    
    try {
      // Поля login и password, как в LoginRequest.java
      const response = await api.post('/auth/login', { login, password });
      
      // response.data: { access_token, refresh_token, ... }
      localStorage.setItem('token', response.data.access_token);
      localStorage.setItem('refreshToken', response.data.refresh_token);
      
      navigate('/');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Неверный email или пароль');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex items-center justify-center min-h-screen bg-slate-50 p-4">
      <div className="w-full max-w-md bg-white rounded-3xl shadow-xl p-8 border border-slate-100">
        <div className="flex flex-col items-center mb-8">
          <div className="w-14 h-14 bg-yellow-400 rounded-2xl flex items-center justify-center mb-4 shadow-lg shadow-yellow-100">
            <LogIn className="text-white w-7 h-7" />
          </div>
          <h1 className="text-3xl font-black text-yellow-400 tracking-tight">На<span className="text-slate-900">Столье</span></h1>
          <p className="text-slate-500 mt-2 text-center">Рады видеть вас снова!</p>
        </div>

        {error && (
          <div className="mb-6 p-4 bg-red-50 border-l-4 border-red-500 text-red-700 text-sm font-semibold rounded-r-lg">
            {error}
          </div>
        )}

        <form onSubmit={handleLogin} className="space-y-5">
          <div>
            <label className="block text-sm font-bold text-slate-700 mb-1.5 ml-1">Email</label>
            <div className="relative">
              <Mail className="absolute left-3 top-3 w-5 h-5 text-slate-400" />
              <input
                type="email"
                required
                className="w-full pl-10 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:ring-2 focus:ring-yellow-400 transition-all shadow-sm focus:shadow-md"
                value={login}
                onChange={(e) => setLogin(e.target.value)}
                placeholder="example@mail.com"
              />
            </div>
          </div>
          <div>
            <label className="block text-sm font-bold text-slate-700 mb-1.5 ml-1">Пароль</label>
            <div className="relative">
              <Lock className="absolute left-3 top-3 w-5 h-5 text-slate-400" />
              <input
                type="password"
                required
                className="w-full pl-10 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:ring-2 focus:ring-yellow-400 transition-all shadow-sm focus:shadow-md"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••"
              />
            </div>
          </div>
          <button
            type="submit"
            disabled={loading}
            className="w-full bg-yellow-400 hover:bg-yellow-500 text-white py-4 rounded-xl font-bold text-lg shadow-lg shadow-yellow-100 transition-all active:scale-95 disabled:opacity-50 mt-4"
          >
            {loading ? 'Вход...' : 'Войти'}
          </button>
        </form>

        <div className="relative my-8">
          <div className="absolute inset-0 flex items-center">
            <span className="w-full border-t border-slate-200"></span>
          </div>
          <div className="relative flex justify-center text-sm">
            <span className="px-2 bg-white text-slate-500 font-medium uppercase tracking-wider">или войти через</span>
          </div>
        </div>

        <button
          onClick={() => window.location.href = '/oauth2/authorization/yandex'}
          className="w-full bg-white hover:bg-slate-50 text-slate-700 border-2 border-slate-200 py-3.5 rounded-xl font-bold text-lg transition-all active:scale-95 flex items-center justify-center gap-3"
        >
          <span className="w-6 h-6 bg-red-600 rounded flex items-center justify-center text-white text-xs font-black">Я</span>
          Яндекс ID
        </button>

        <p className="mt-8 text-center text-slate-600 font-medium">
          Нет аккаунта?{' '}
          <Link to="/register" className="text-amber-600 font-bold hover:underline transition-all">
            Зарегистрироваться
          </Link>
        </p>
      </div>
    </div>
  );
};
