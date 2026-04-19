import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import api from '../api/client';
import { UserPlus, Mail, Lock, UserCircle } from 'lucide-react';

export const RegisterPage = () => {
  const [formData, setFormData] = useState({
    login: '', // email
    password: '',
    nickname: '',
    city: ''
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    
    try {
      // Ключевое соответствие с RegisterRequest.java и UserInfoDTO.java
      // Используем snake_case для всех полей
      const payload = {
        login: formData.login,
        password: formData.password,
        user_info: {
          nickname: formData.nickname,
          city: formData.city
        }
      };
      
      const response = await api.post('/auth/register', payload);
      localStorage.setItem('token', response.data.access_token);
      localStorage.setItem('refreshToken', response.data.refresh_token);
      navigate('/');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Ошибка при регистрации. Проверьте формат данных.');
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    let value = e.target.value;
    const name = e.target.name;

    // Специфическая фильтрация для никнейма
    if (name === 'nickname') {
      value = value.replace(/[^a-zA-Z0-9_.-]/g, '');
    } 
    // Общая фильтрация для остальных текстовых полей (кроме пароля)
    else if (name !== 'password' && name !== 'login') {
      value = value.replace(/[<>{}\\\\|]/g, '');
    }

    setFormData({ ...formData, [name]: value });
  };

  return (
    <div className="flex items-center justify-center min-h-screen bg-slate-50 p-4">
      <div className="w-full max-w-md bg-white rounded-3xl shadow-xl p-8 border border-slate-100">
        <div className="flex flex-col items-center mb-8">
          <div className="w-14 h-14 bg-yellow-400 rounded-2xl flex items-center justify-center mb-4 shadow-lg shadow-yellow-100">
            <UserPlus className="text-white w-7 h-7" />
          </div>
          <h1 className="text-3xl font-black text-yellow-400 tracking-tight mb-1">На<span className="text-slate-900">Столье</span></h1>
          <p className="text-slate-500 font-bold uppercase text-[10px] tracking-widest mb-4">Регистрация нового игрока</p>
        </div>

        {error && (
          <div className="mb-6 p-4 bg-red-50 border-l-4 border-red-500 text-red-700 text-sm font-semibold rounded-r-lg">
            {error}
          </div>
        )}

        <form onSubmit={handleRegister} className="space-y-5">
          <div>
            <label className="block text-sm font-bold text-slate-700 mb-1.5 ml-1">Email / Логин</label>
            <div className="relative">
              <Mail className="absolute left-3 top-3 w-5 h-5 text-slate-400" />
              <input
                type="email"
                name="login"
                required
                maxLength={255}
                className="w-full pl-10 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:ring-2 focus:ring-yellow-400 transition-all shadow-sm"
                placeholder="example@mail.com"
                value={formData.login}
                onChange={handleChange}
              />
            </div>
          </div>

          <div>
            <label className="block text-sm font-bold text-slate-700 mb-1.5 ml-1">Никнейм</label>
            <div className="relative">
              <UserCircle className="absolute left-3 top-3 w-5 h-5 text-slate-400" />
              <input
                type="text"
                name="nickname"
                required
                maxLength={100}
                pattern="^[a-zA-Z0-9_.-]+$"
                title="Только латинские буквы, цифры, точки, дефисы и подчеркивания"
                className="w-full pl-10 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:ring-2 focus:ring-yellow-400 transition-all shadow-sm"
                placeholder="Ваш никнейм"
                value={formData.nickname}
                onChange={handleChange}
              />
            </div>
          </div>

          <div>
            <label className="block text-sm font-bold text-slate-700 mb-1.5 ml-1">Город</label>
            <input
              type="text"
              name="city"
              maxLength={150}
              className="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:ring-2 focus:ring-yellow-400 transition-all shadow-sm"
              placeholder="Москва"
              value={formData.city}
              onChange={handleChange}
            />
          </div>

          <div>
            <label className="block text-sm font-bold text-slate-700 mb-1.5 ml-1">Пароль</label>
            <div className="relative">
              <Lock className="absolute left-3 top-3 w-5 h-5 text-slate-400" />
              <input
                type="password"
                name="password"
                required
                minLength={8}
                maxLength={100}
                className="w-full pl-10 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl outline-none focus:ring-2 focus:ring-yellow-400 transition-all shadow-sm"
                placeholder="Минимум 8 символов (буквы + цифры)"
                value={formData.password}
                onChange={handleChange}
              />
            </div>
            <p className="text-[10px] text-slate-400 mt-1 ml-1 font-medium">Должен содержать хотя бы одну букву и цифру</p>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-yellow-400 hover:bg-yellow-500 text-white py-4 rounded-xl font-bold text-lg shadow-lg shadow-yellow-100 transition-all active:scale-95 disabled:opacity-50 mt-4"
          >
            {loading ? 'Регистрация...' : 'Зарегистрироваться'}
          </button>
        </form>

        <p className="mt-8 text-center text-slate-600 font-medium">
          Есть аккаунт?{' '}
          <Link to="/login" className="text-amber-600 font-bold hover:underline transition-all">
            Войти
          </Link>
        </p>
      </div>
    </div>
  );
};
