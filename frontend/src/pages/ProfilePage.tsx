import React, { useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient, useInfiniteQuery } from '@tanstack/react-query';
import { Layout } from '../components/Layout';
import { Avatar } from '../components/Avatar';
import api from '../api/client';
import { MapPin, Calendar, Info, Edit, Phone, X, Save, ChevronLeft, AlertCircle, Mail, Settings, Users, Search, UserPlus, UserMinus, Loader2, Star } from 'lucide-react';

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

interface Event {
  id: string;
  title: string;
  city: string;
  event_date: string;
  start_time: string;
  required_participants: number;
  owner_id: string;
  is_favourite: boolean;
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

  // 5. Загружаем созданные пользователем мероприятия (с пагинацией)
  const EVENTS_PAGE_SIZE = 6;
  const { 
    data: eventsPages, 
    isLoading: eventsLoading,
    fetchNextPage: fetchNextEvents,
    hasNextPage: hasNextEvents,
    isFetchingNextPage: isFetchingNextEvents
  } = useInfiniteQuery({
    queryKey: ['userEvents', user?.id],
    initialPageParam: undefined as string | undefined,
    queryFn: async ({ pageParam }) => {
      const response = await api.get(`/event`, { 
        params: { 
          ownerId: user?.id,
          start: pageParam,
          count: EVENTS_PAGE_SIZE
        } 
      });
      return response.data as { events: Event[] };
    },
    getNextPageParam: (lastPage) => {
      if (lastPage.events.length < EVENTS_PAGE_SIZE) return undefined;
      return lastPage.events[lastPage.events.length - 1].id;
    },
    enabled: !!user?.id
  });

  const createdEvents = eventsPages?.pages.flatMap(page => page.events) || [];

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

  const uploadAvatarMutation = useMutation({
    mutationFn: async (file: File) => {
      const buffer = await file.arrayBuffer();
      return api.post('/profile/avatar', buffer, {
        headers: {
          'Content-Type': 'application/octet-stream'
        }
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['avatar-blob', 'me'] });
      queryClient.invalidateQueries({ queryKey: ['user', 'me'] });
      if (user?.id) queryClient.invalidateQueries({ queryKey: ['avatar-blob', user.id] });
    }
  });

  const deleteAvatarMutation = useMutation({
    mutationFn: () => api.delete('/profile/avatar'),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['avatar-blob', 'me'] });
      queryClient.invalidateQueries({ queryKey: ['user', 'me'] });
      if (user?.id) queryClient.invalidateQueries({ queryKey: ['avatar-blob', user.id] });
    }
  });

  // Проверка подписки
  const { data: subCheck, isLoading: subCheckLoading } = useQuery({
    queryKey: ['subscription-check', user?.id],
    queryFn: async () => {
      const response = await api.get(`/event-subscription/${user?.id}`);
      return response.data;
    },
    enabled: !!user?.id && !isOwnProfile
  });

  const toggleSubMutation = useMutation({
    mutationFn: async () => {
      const isSubscribed = subCheck?.subscribed;
      if (isSubscribed) {
        return api.delete(`/event-subscription/${user?.id}`);
      } else {
        return api.post(`/event-subscription/${user?.id}`);
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['subscription-check', user?.id] });
      queryClient.invalidateQueries({ queryKey: ['subscribers', user?.id] });
      queryClient.invalidateQueries({ queryKey: ['subscribers', 'me'] });
    }
  });

  const favoriteMutation = useMutation({
    mutationFn: async ({ eventId, isFavourite }: { eventId: string, isFavourite: boolean }) => {
      if (isFavourite) {
        return api.delete(`/favorites/${eventId}`);
      } else {
        return api.post(`/favorites/${eventId}`);
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['userEvents'] });
      queryClient.invalidateQueries({ queryKey: ['events'] });
      queryClient.invalidateQueries({ queryKey: ['favorite-events'] });
    }
  });

  // Запрос подписчиков (только для своего профиля)
  const { data: subscribersData } = useQuery({
    queryKey: ['subscribers', 'me'],
    queryFn: async () => {
      const response = await api.get('/event-subscription/subscribers', {
        params: { count: 100 }
      });
      return response.data;
    },
    enabled: isOwnProfile
  });

  // Запрос моих подписок (только для своего профиля)
  const { data: mySubscriptionsData } = useQuery({
    queryKey: ['my-subscriptions'],
    queryFn: async () => {
      const response = await api.get(`/event-subscription/my`, {
        params: { count: 100 }
      });
      return response.data;
    },
    enabled: isOwnProfile
  });

  const subscribersCount = subscribersData?.subscribers?.length || 0;
  const subscriptionsCount = mySubscriptionsData?.subscriptions?.length || 0;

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

  const handleEditChange = (name: string, value: string) => {
    let filteredValue = value;

    if (name === 'nickname') {
      filteredValue = value.replace(/[^a-zA-Z0-9_.-]/g, '');
    } else if (name === 'phone_number') {
      filteredValue = value.replace(/[^0-9+() -]/g, '');
    } else if (['city', 'contact_details', 'about_me'].includes(name)) {
      filteredValue = value.replace(/[<>{}\\ |]/g, '');
    }

    setEditData({ ...editData, [name]: filteredValue });
    if (name === 'nickname' && updateError) setUpdateError('');
  };

  const handleSave = () => {
    // Валидация даты рождения
    if (editData.birth_date) {
      const birth = new Date(editData.birth_date);
      if (birth > new Date()) {
        setUpdateError('Дата рождения не может быть в будущем');
        return;
      }
    }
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
            <Avatar 
              userId={user.id} 
              nickname={user.nickname} 
              size="xl" 
              editable={isOwnProfile}
              onUpload={(file) => uploadAvatarMutation.mutate(file)}
              onDelete={() => deleteAvatarMutation.mutate()}
              isUploading={uploadAvatarMutation.isPending || deleteAvatarMutation.isPending}
              className="shadow-2xl shadow-blue-200/50 border-4 border-white"
            />
            
            <div className="text-center md:text-left flex-1">
              {isEditing ? (
                <div className="space-y-3 max-w-sm">
                  <input 
                    className={`text-2xl font-black w-full border-b-2 outline-none ${updateError ? 'border-red-500 text-red-600' : 'border-blue-500 text-slate-900'}`}
                    value={editData.nickname || ''}
                    maxLength={100}
                    onChange={e => handleEditChange('nickname', e.target.value)}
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
                    maxLength={150}
                    onChange={e => handleEditChange('city', e.target.value)}
                    placeholder="Город"
                  />
                </div>
              ) : (
                <>
                  <h1 className="text-4xl font-black text-slate-900 tracking-tight mb-1">{user.nickname}</h1>
                  <p className="text-slate-500 font-medium flex items-center justify-center md:justify-start gap-1.5 font-black uppercase tracking-widest text-[10px]">
                    <MapPin className="w-4 h-4 text-red-400" /> {user.city || 'Город не указан'}
                  </p>
                  
                  {!isOwnProfile && (
                    <div className="mt-4 flex justify-center md:justify-start">
                      <button 
                        onClick={() => toggleSubMutation.mutate()}
                        disabled={subCheckLoading || toggleSubMutation.isPending}
                        className={`flex items-center gap-2 px-6 py-2.5 rounded-2xl text-[10px] font-black uppercase tracking-[0.15em] transition-all shadow-sm ${
                          subCheck?.subscribed 
                            ? 'bg-white text-slate-400 border border-slate-200 hover:border-red-200 hover:text-red-500' 
                            : 'bg-blue-600 text-white hover:bg-blue-700 shadow-blue-100'
                        }`}
                      >
                        {toggleSubMutation.isPending ? (
                          <Loader2 className="w-3.5 h-3.5 animate-spin" />
                        ) : subCheck?.subscribed ? (
                          <UserMinus className="w-3.5 h-3.5" />
                        ) : (
                          <UserPlus className="w-3.5 h-3.5" />
                        )}
                        {subCheck?.subscribed ? 'Вы подписаны' : 'Подписаться'}
                      </button>
                    </div>
                  )}

                  {isOwnProfile && authMe && (
                    <p className={`font-medium flex items-center justify-center md:justify-start gap-1.5 font-black uppercase tracking-widest text-[10px] mt-1 ${authMe.email ? 'text-slate-500' : 'text-red-500/70'}`}>
                      <Mail className={`w-4 h-4 ${authMe.email ? 'text-blue-400' : 'text-red-400'}`} /> {authMe.email || 'Email не указан'}
                    </p>
                  )}

                  {isOwnProfile && (
                    <div className="flex justify-center md:justify-start gap-8 mt-6 pt-6 border-t border-slate-50">
                      <div className="flex flex-col items-center md:items-start cursor-pointer group">
                        <span className="text-2xl font-black text-slate-900 group-hover:text-blue-600 transition-colors">{subscribersCount}</span>
                        <span className="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em]">Подписчики</span>
                      </div>
                      <div className="flex flex-col items-center md:items-start cursor-pointer group">
                        <span className="text-2xl font-black text-slate-900 group-hover:text-blue-600 transition-colors">{subscriptionsCount}</span>
                        <span className="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em]">Подписки</span>
                      </div>
                    </div>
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
                    <>
                      <button onClick={startEdit} className="flex items-center gap-2 px-6 py-2.5 bg-slate-900 text-white rounded-xl text-sm font-bold hover:bg-slate-800 transition-all shadow-lg shadow-slate-200">
                        <Edit className="w-4 h-4" /> Редактировать
                      </button>
                      <Link to="/settings" className="flex items-center gap-2 px-6 py-2.5 bg-slate-100 text-slate-700 hover:bg-slate-200 rounded-xl text-sm font-bold transition-all">
                        <Settings className="w-4 h-4" /> Настройки
                      </Link>
                    </>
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
                   maxLength={1000}
                   onChange={e => handleEditChange('about_me', e.target.value)}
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
                        maxLength={30}
                        onChange={e => handleEditChange('phone_number', e.target.value)}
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
                        max={new Date().toISOString().split('T')[0]}
                        onChange={e => handleEditChange('birth_date', e.target.value)}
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
                        maxLength={500}
                        onChange={e => handleEditChange('contact_details', e.target.value)}
                      />
                    ) : (
                      <span className="text-sm font-bold text-slate-700">{user.contact_details || 'Нет информации'}</span>
                    )}
                  </div>
               </div>
            </div>
          </div>

          {/* Created Events Section */}
          <div className="mt-8 pt-8 border-t border-slate-100">
            <h3 className="font-bold text-slate-700 text-lg flex items-center gap-2 mb-6">
              <Calendar className="w-5 h-5 text-blue-500" /> Мероприятия пользователя
            </h3>

            {eventsLoading ? (
              <div className="animate-pulse space-y-4">
                <div className="h-32 bg-white rounded-3xl border border-slate-100"></div>
              </div>
            ) : createdEvents.length === 0 ? (
              <div className="text-center py-12 bg-slate-50 rounded-[2rem] border-2 border-dashed border-slate-100">
                <Search className="w-12 h-12 text-slate-200 mx-auto mb-4" />
                <p className="text-slate-400 font-bold uppercase text-[10px] tracking-widest">Нет созданных мероприятий</p>
              </div>
            ) : (
              <div className="space-y-6">
                <div className="flex flex-wrap justify-center gap-4">
                   {createdEvents.map((event: Event) => (
                     <Link 
                       key={event.id} 
                       to={`/events/${event.id}`}
                       className="flex-1 min-w-[280px] max-w-md bg-slate-50 p-6 rounded-3xl border border-slate-100 hover:border-blue-300 hover:shadow-xl hover:shadow-slate-100 transition-all group flex flex-col justify-between"
                     >
                        <div className="flex justify-between items-start mb-3">
                          <h3 className="text-lg font-black text-slate-900 group-hover:text-blue-600 transition-colors tracking-tight truncate pr-4">
                            {event.title}
                          </h3>
                          <div className="flex items-center shrink-0 gap-1.5 px-3 py-1 bg-blue-100 text-blue-700 rounded-full text-xs font-black uppercase tracking-wider">
                            <Users className="w-3 h-3" /> {event.required_participants}
                          </div>
                        </div>
                        
                        <div className="flex justify-between items-end">
                          <div className="flex flex-wrap gap-x-4 gap-y-1 text-[10px] font-bold text-slate-400 uppercase tracking-widest">
                            <div className="flex items-center gap-1">
                              <Calendar className="w-3.5 h-3.5 text-blue-500" /> {event.event_date}
                            </div>
                            <div className="flex items-center gap-1">
                              <MapPin className="w-3.5 h-3.5 text-red-500" /> {event.city}
                            </div>
                            </div>

                            {event.owner_id !== me?.id && (
                            <button
                              onClick={(e) => {
                                e.preventDefault();
                                e.stopPropagation();
                                favoriteMutation.mutate({ eventId: event.id, isFavourite: event.is_favourite });
                              }}
                              disabled={favoriteMutation.isPending}
                              className={`w-8 h-8 flex items-center justify-center rounded-xl transition-all shadow-md ${
                                event.is_favourite 
                                  ? 'bg-amber-50 text-amber-500 shadow-amber-100' 
                                  : 'bg-white text-slate-300 hover:text-amber-400 hover:bg-amber-50 shadow-slate-100'
                              }`}
                            >
                              <Star className={`w-4 h-4 ${event.is_favourite ? 'fill-current' : ''}`} />
                            </button>
                            )}
                            </div>
                            </Link>                   ))}
                </div>

                {hasNextEvents && (
                  <div className="flex justify-center pt-4">
                    <button
                      onClick={() => fetchNextEvents()}
                      disabled={isFetchingNextEvents}
                      className="px-8 py-3 bg-white border border-slate-200 text-slate-600 rounded-2xl font-black text-xs uppercase tracking-widest hover:border-blue-500 hover:text-blue-600 transition-all shadow-xl shadow-slate-100/50 disabled:opacity-50"
                    >
                      {isFetchingNextEvents ? 'Загрузка...' : 'Загрузить ещё'}
                    </button>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      </div>
    </Layout>
  );
};
