import React, { useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Layout } from '../components/Layout';
import { AccountSettings } from '../components/AccountSettings';
import api from '../api/client';
import { MapPin, Calendar, Info, Edit, Phone, X, Save, ChevronLeft, AlertCircle, Mail } from 'lucide-react';

interface UserProfile {
  id: number;
  nickname: string;
  access_status: string;
  city: string;
  birth_date: string | null;
  phone_number: string | null;
  about_me: string | null;
  contact_details: string | null;
}

export const ProfilePage = () => {
  const { id: urlId } = useParams();
  const queryClient = useQueryClient();
  const [isEditing, setIsEditing] = useState(false);
  const [editData, setEditData] = useState<Partial<UserProfile>>({});
  const [updateError, setUpdateError] = useState('');

  // 1. Получаем данные о СЕБЕ, чтобы знать свой ID
  const { data: me } = useQuery<UserProfile>({
    queryKey: ['me'],
    queryFn: async () => {
      const response = await api.get('/user/me');
      return response.data;
    }
  });

  // 2. Определяем, чей профиль мы смотрим. Если в URL нет ID - смотрим свой.
  const targetId = urlId || 'me';
  const isOwnProfile = !urlId || (me && String(me.id) === String(urlId));

  // 3. Загружаем данные целевого профиля
  const { data: user, isLoading: userLoading, error } = useQuery<UserProfile>({
    queryKey: ['user', targetId],
    queryFn: async () => {
      const endpoint = targetId === 'me' ? '/user/me' : `/user/${targetId}`;
      const response = await api.get(endpoint);
      return response.data;
    }
  });

  // 4. Загружаем email (только для своего профиля)
  const { data: authMe } = useQuery({
    queryKey: ['authMe'],
    queryFn: async () => {
      const response = await api.get('/auth/me');
      return response.data;
    },
    enabled: isOwnProfile
  });

  const updateMutation = useMutation({
    mutationFn: (data: any) => api.patch('/user/me', data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['me'] });
      queryClient.invalidateQueries({ queryKey: ['user', 'me'] });
      setIsEditing(false);
      setUpdateError('');
    },
    onError: (err: any) => {
      if (err.response?.status === 409) {
        setUpdateError('Никнейм уже занят');
      } else {
        setUpdateError(err.response?.data?.message || 'Ошибка при обновлении профиля');
      }
    }
  });

  const startEdit = () => {
    if (user) {
      setEditData({
        nickname: user.nickname,
        city: user.city,
        about_me: user.about_me,
        phone_number: user.phone_number,
        contact_details: user.contact_details,
        birth_date: user.birth_date
      });
      setIsEditing(true);
    }
  };

  const handleSave = () => {
    updateMutation.mutate(editData);
  };

  if (userLoading) return <Layout><div className="animate-pulse h-64 bg-white rounded-3xl"></div></Layout>;
  if (error || !user) return (
    <Layout>
      <div className="text-center p-8 bg-red-50 text-red-600 rounded-3xl border border-red-100">
        <h2 className="text-xl font-black mb-2 font-bold">Профиль не найден</h2>
        <p className="font-medium text-sm">Пользователь не найден или у вас нет прав на его просмотр.</p>
        <Link to="/" className="inline-block mt-4 text-red-700 font-bold underline">На главную</Link>
      </div>
    </Layout>
  );

  return (
    <Layout>
      <div className="space-y-6">
        {urlId && (
          <Link to={-1 as any} className="flex items-center gap-1.5 text-slate-400 hover:text-blue-600 mb-2 font-bold transition-all group">
            <ChevronLeft className="w-5 h-5 transition-transform group-hover:-translate-x-1" /> Назад
          </Link>
        )}

        <div className="bg-white p-8 rounded-3xl shadow-xl shadow-slate-100 border border-slate-100 relative overflow-hidden">
          {/* Status Badge (Only show if blocked) */}
          {user.access_status !== 'UNBLOCKED' && (
            <div className="absolute top-0 right-0">
               <div className="px-6 py-2 rounded-bl-3xl text-[10px] font-black uppercase tracking-widest bg-red-500 text-white shadow-sm">
                  Заблокирован
               </div>
            </div>
          )}

          <div className="flex flex-col md:flex-row items-center gap-8 mb-8">
            <div className="w-32 h-32 bg-gradient-to-br from-blue-500 to-blue-700 rounded-3xl flex items-center justify-center text-white text-5xl font-black shadow-lg shadow-blue-200">
              {user.nickname ? user.nickname[0].toUpperCase() : 'U'}
            </div>
            
            <div className="text-center md:text-left flex-1">
              {isEditing ? (
                <div className="space-y-3 max-w-sm">
                  <input 
                    className={`text-2xl font-black w-full border-b-2 outline-none ${updateError ? 'border-red-500 text-red-600' : 'border-blue-500 text-slate-900'}`}
                    value={editData.nickname || ''}
                    onChange={e => {
                      setEditData({...editData, nickname: e.target.value});
                      if (updateError) setUpdateError('');
                    }}
                    placeholder="Никнейм"
                  />
                  {updateError && (
                    <p className="text-red-500 text-xs font-bold flex items-center gap-1">
                      <AlertCircle className="w-3 h-3" /> {updateError}
                    </p>
                  )}
                  <input 
                    className="text-slate-500 font-medium w-full border-b border-slate-200 outline-none"
                    value={editData.city || ''}
                    onChange={e => setEditData({...editData, city: e.target.value})}
                    placeholder="Город"
                  />
                </div>
              ) : (
                <>
                  <h1 className="text-4xl font-black text-slate-900 tracking-tight mb-1">{user.nickname}</h1>
                  <p className="text-slate-500 font-medium flex items-center justify-center md:justify-start gap-1.5 font-black uppercase tracking-widest text-[10px]">
                    <MapPin className="w-4 h-4 text-red-400" /> {user.city || 'Город не указан'}
                  </p>
                  {isOwnProfile && authMe && (
                    <p className={`font-medium flex items-center justify-center md:justify-start gap-1.5 font-black uppercase tracking-widest text-[10px] mt-1 ${authMe.email ? 'text-slate-500' : 'text-red-500/70'}`}>
                      <Mail className={`w-4 h-4 ${authMe.email ? 'text-blue-400' : 'text-red-400'}`} /> {authMe.email || 'Email не указан'}
                    </p>
                  )}
                </>
              )}
              
              {isOwnProfile && (
                <div className="mt-6 flex gap-3 justify-center md:justify-start">
                  {isEditing ? (
                    <>
                      <button onClick={handleSave} disabled={updateMutation.isPending} className="flex items-center gap-2 px-6 py-2.5 bg-green-600 text-white rounded-xl text-sm font-bold hover:bg-green-700 transition-all shadow-lg shadow-green-100">
                        <Save className="w-4 h-4" /> Сохранить
                      </button>
                      <button onClick={() => setIsEditing(false)} className="flex items-center gap-2 px-6 py-2.5 bg-slate-100 text-slate-600 rounded-xl text-sm font-bold hover:bg-slate-200 transition-all">
                        <X className="w-4 h-4" /> Отмена
                      </button>
                    </>
                  ) : (
                    <button onClick={startEdit} className="flex items-center gap-2 px-6 py-2.5 bg-slate-900 text-white rounded-xl text-sm font-bold hover:bg-slate-800 transition-all shadow-lg shadow-slate-200">
                      <Edit className="w-4 h-4" /> Редактировать
                    </button>
                  )}
                </div>
              )}
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-8 pt-8 border-t border-slate-50">
            <div className="space-y-4">
               <h3 className="font-black text-slate-900 uppercase text-[10px] tracking-[0.2em] flex items-center gap-2 opacity-50">
                 <Info className="w-4 h-4" /> О пользователе
               </h3>
               {isEditing ? (
                 <textarea 
                   className="w-full text-sm leading-relaxed bg-slate-50 p-4 rounded-2xl border border-slate-200 outline-none focus:ring-2 focus:ring-blue-500 min-h-[120px] resize-none font-medium"
                   value={editData.about_me || ''}
                   onChange={e => setEditData({...editData, about_me: e.target.value})}
                   placeholder="Расскажите о себе..."
                 />
               ) : (
                 <p className="text-slate-600 text-sm leading-relaxed bg-slate-50 p-5 rounded-2xl border border-slate-100 min-h-[120px] font-medium">
                   {user.about_me || 'Описание не заполнено'}
                 </p>
               )}
            </div>

            <div className="space-y-4">
               <h3 className="font-black text-slate-900 uppercase text-[10px] tracking-[0.2em] flex items-center gap-2 opacity-50">
                 <Phone className="w-4 h-4" /> Контактная информация
               </h3>
               <div className="bg-slate-50 p-5 rounded-2xl border border-slate-100 space-y-4">
                  <div className="flex flex-col gap-1">
                    <span className="text-[10px] font-black text-slate-400 uppercase tracking-widest">Телефон</span>
                    {isEditing ? (
                      <input 
                        className="bg-white border border-slate-200 px-3 py-1.5 rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 font-bold"
                        value={editData.phone_number || ''}
                        onChange={e => setEditData({...editData, phone_number: e.target.value})}
                      />
                    ) : (
                      <span className="text-sm font-bold text-slate-700">{user.phone_number || 'Не указан'}</span>
                    )}
                  </div>
                  <div className="flex flex-col gap-1 border-t border-slate-200/50 pt-3">
                    <span className="text-[10px] font-black text-slate-400 uppercase tracking-widest">Дата рождения</span>
                    {isEditing ? (
                      <input 
                        type="date"
                        className="bg-white border border-slate-200 px-3 py-1.5 rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 font-bold"
                        value={editData.birth_date || ''}
                        onChange={e => setEditData({...editData, birth_date: e.target.value})}
                      />
                    ) : (
                      <span className="text-sm font-bold text-slate-700">{user.birth_date || 'Не указана'}</span>
                    )}
                  </div>
                  <div className="flex flex-col gap-1 border-t border-slate-200/50 pt-3">
                    <span className="text-[10px] font-black text-slate-400 uppercase tracking-widest">Дополнительно</span>
                    {isEditing ? (
                      <input 
                        className="bg-white border border-slate-200 px-3 py-1.5 rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 font-bold"
                        value={editData.contact_details || ''}
                        onChange={e => setEditData({...editData, contact_details: e.target.value})}
                      />
                    ) : (
                      <span className="text-sm font-bold text-slate-700">{user.contact_details || 'Нет информации'}</span>
                    )}
                  </div>
               </div>
               </div>
               </div>
               </div>

               {/* Account Settings (Only for own profile) */}
               {isOwnProfile && <AccountSettings linkedProviders={authMe?.linked_providers || []} />}
               </div>
               </Layout>
               );
               };

