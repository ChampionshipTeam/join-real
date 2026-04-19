import React, { useState } from 'react';
import { useMutation, useQueryClient, useQuery } from '@tanstack/react-query';
import api from '../api/client';
import { AlertCircle, Key, Mail, Trash2 } from 'lucide-react';

const translateError = (message: string, defaultMessage: string) => {
  if (!message) return defaultMessage;
  if (message.includes('User with this email already exists')) return 'Пользователь с таким email уже существует';
  if (message.includes('User credentials not found')) return 'Учетные данные не найдены';
  if (message.includes('Old password is required')) return 'Для смены пароля необходимо указать старый пароль';
  if (message.includes('Invalid old password')) return 'Неверный старый пароль';
  if (message.includes('Cannot unlink the only login method')) return 'Невозможно отвязать единственный способ входа. Сначала установите пароль.';
  if (message.includes('Social account not found')) return 'Привязка к этой социальной сети не найдена';
  return message; // Если неизвестная ошибка
};

export const AccountSettings = () => {
  const queryClient = useQueryClient();
  const [email, setEmail] = useState('');
  const [oldPassword, setOldPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [message, setMessage] = useState({ type: '', text: '' });

  const { data: authMe } = useQuery({
    queryKey: ['authMe'],
    queryFn: async () => {
      const response = await api.get('/auth/me');
      return response.data;
    }
  });

  const emailMutation = useMutation({
    mutationFn: (newEmail: string) => api.put('/auth/email', { newEmail }),
    onSuccess: () => {
      setMessage({ type: 'success', text: 'Email успешно изменен' });
      queryClient.invalidateQueries({ queryKey: ['authMe'] }); // Обновляем email в профиле
      setEmail('');
    },
    onError: (err: any) => setMessage({ type: 'error', text: translateError(err.response?.data?.message, 'Ошибка изменения email') })
  });

  const passwordMutation = useMutation({
    mutationFn: () => api.put('/auth/password', { oldPassword, newPassword }),
    onSuccess: () => {
      setMessage({ type: 'success', text: 'Пароль успешно изменен' });
      setOldPassword('');
      setNewPassword('');
    },
    onError: (err: any) => setMessage({ type: 'error', text: translateError(err.response?.data?.message, 'Ошибка изменения пароля') })
  });

  const unlinkMutation = useMutation({
    mutationFn: (provider: string) => api.delete(`/auth/oauth2/${provider}`),
    onSuccess: async () => {
      setMessage({ type: 'success', text: 'Привязка успешно удалена' });
      await queryClient.invalidateQueries({ queryKey: ['authMe'] });
      await queryClient.refetchQueries({ queryKey: ['authMe'] });
    },
    onError: (err: any) => setMessage({ type: 'error', text: translateError(err.response?.data?.message, 'Ошибка удаления привязки') })
  });

  const handleLinkYandex = () => {
    const token = localStorage.getItem('token');
    if (token) {
      document.cookie = `link_token=${token}; path=/; max-age=60`;
    }
    window.location.href = '/oauth2/authorization/yandex';
  };

  const linkedProviders = authMe?.linked_providers || [];
  const isYandexLinked = linkedProviders.includes('yandex');

  return (
    <div className="bg-white p-8 rounded-3xl shadow-xl shadow-slate-100 border border-slate-100 mt-8">
      <h2 className="text-xl font-black text-slate-900 mb-6 flex items-center gap-2">
        <Key className="w-5 h-5 text-amber-600" /> Настройки аккаунта
      </h2>

      {message.text && (
        <div className={`p-4 mb-6 rounded-xl font-bold text-sm flex items-center gap-2 ${message.type === 'success' ? 'bg-green-50 text-green-700 border border-green-200' : 'bg-red-50 text-red-700 border border-red-200'}`}>
          <AlertCircle className="w-4 h-4" /> {message.text}
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
        {/* Email */}
        <div className="space-y-4">
          <h3 className="font-bold text-slate-700 text-sm flex items-center gap-2">
            <Mail className="w-4 h-4" /> Изменить Email
          </h3>
          <input
            type="email"
            placeholder="Новый Email"
            value={email}
            maxLength={255}
            onChange={(e) => setEmail(e.target.value)}
            className="w-full bg-slate-50 border border-slate-200 px-4 py-2.5 rounded-xl text-sm outline-none focus:ring-2 focus:ring-yellow-400"
          />
          <button
            onClick={() => emailMutation.mutate(email)}
            disabled={!email || emailMutation.isPending}
            className="px-4 py-2 bg-yellow-100 text-slate-900 hover:bg-yellow-200 font-bold rounded-xl text-sm transition-all disabled:opacity-50"
          >
            Сохранить Email
          </button>
        </div>

        {/* Password */}
        <div className="space-y-4">
          <h3 className="font-bold text-slate-700 text-sm flex items-center gap-2">
            <Key className="w-4 h-4" /> Изменить Пароль
          </h3>
          <input
            type="password"
            placeholder="Старый пароль (оставьте пустым, если не было)"
            value={oldPassword}
            maxLength={100}
            onChange={(e) => setOldPassword(e.target.value)}
            className="w-full bg-slate-50 border border-slate-200 px-4 py-2.5 rounded-xl text-sm outline-none focus:ring-2 focus:ring-yellow-400"
          />
          <input
            type="password"
            placeholder="Новый пароль"
            value={newPassword}
            maxLength={100}
            onChange={(e) => setNewPassword(e.target.value)}
            className="w-full bg-slate-50 border border-slate-200 px-4 py-2.5 rounded-xl text-sm outline-none focus:ring-2 focus:ring-yellow-400"
          />
          <button
            onClick={() => passwordMutation.mutate()}
            disabled={!newPassword || passwordMutation.isPending}
            className="px-4 py-2 bg-yellow-100 text-slate-900 hover:bg-yellow-200 font-bold rounded-xl text-sm transition-all disabled:opacity-50"
          >
            Сохранить Пароль
          </button>
        </div>
      </div>

      <div className="mt-8 pt-8 border-t border-slate-100">
        <h3 className="font-bold text-slate-700 text-sm flex items-center gap-2 mb-4">
          <Trash2 className="w-4 h-4" /> Социальные сети
        </h3>
        <div className="flex gap-4">
          {isYandexLinked ? (
            <button
              onClick={() => unlinkMutation.mutate('yandex')}
              disabled={unlinkMutation.isPending}
              className="px-4 py-2 bg-red-50 text-red-600 hover:bg-red-100 font-bold rounded-xl text-sm transition-all disabled:opacity-50 flex items-center gap-2"
            >
              <span className="w-4 h-4 bg-red-600 rounded flex items-center justify-center text-white text-[8px] font-black">Я</span>
              Отвязать Яндекс ID
            </button>
          ) : (
            <button
              onClick={handleLinkYandex}
              className="px-4 py-2 bg-yellow-50 text-amber-600 hover:bg-yellow-100 font-bold rounded-xl text-sm transition-all flex items-center gap-2"
            >
              <span className="w-4 h-4 bg-red-600 rounded flex items-center justify-center text-white text-[8px] font-black">Я</span>
              Привязать Яндекс ID
            </button>
          )}
        </div>
        <p className="text-xs text-slate-400 mt-3 font-medium">
          Внимание: Отвязка возможна только если у вас установлен пароль или привязана другая социальная сеть.
        </p>
      </div>
    </div>
  );
};
