import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Layout } from '../components/Layout';
import api from '../api/client';
import { Calendar, MapPin, Users, ChevronLeft, MessageSquare, CheckCircle, Clock, XCircle, AlertCircle, User as UserIcon } from 'lucide-react';

interface Application {
  id: string;
  event_id: string;
  user_id: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  comment?: string;
}

// Вспомогательный компонент для загрузки никнейма пользователя по ID
const UserNickname = ({ userId, className }: { userId: string | number, className?: string }) => {
  const { data: user, isLoading } = useQuery({
    queryKey: ['user', userId],
    queryFn: async () => {
      const response = await api.get(`/user/${userId}`);
      return response.data;
    },
    staleTime: 5 * 60 * 1000, // Кэшируем на 5 минут
  });

  if (isLoading) return <span className="animate-pulse bg-slate-200 h-4 w-20 rounded inline-block"></span>;
  return <span className={className}>{user?.nickname || `Игрок #${userId}`}</span>;
};

export const EventDetailsPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [comment, setComment] = useState('');
  const [submitError, setSubmitError] = useState('');

  const { data: currentUser } = useQuery({
    queryKey: ['me'],
    queryFn: async () => {
      const response = await api.get('/user/me');
      return response.data;
    }
  });

  const { data: event, isLoading: eventLoading } = useQuery({
    queryKey: ['event', id],
    queryFn: async () => {
      const response = await api.get(`/event/${id}`);
      return response.data;
    }
  });

  const { data: appsData, isLoading: appsLoading } = useQuery<{applications: Application[]}>({
    queryKey: ['event-applications', id],
    queryFn: async () => {
      const response = await api.get(`/application/event/${id}`);
      return response.data;
    },
    enabled: !!event
  });

  const isCreator = currentUser?.id === event?.owner_id;
  const applications = appsData?.applications || [];
  const myApplication = applications.find(a => String(a.user_id) === String(currentUser?.id));

  const joinMutation = useMutation({
    mutationFn: (comment: string) => api.post(`/application/submit/${id}`, { comment }),
    onSuccess: () => {
      setSubmitError('');
      queryClient.invalidateQueries({ queryKey: ['event-applications', id] });
    },
    onError: (err: any) => {
      setSubmitError(err.response?.data?.message || 'Не удалось отправить заявку.');
    }
  });

  const handleApprove = useMutation({
    mutationFn: (appId: string) => api.post(`/application/${appId}/approve`),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['event-applications', id] })
  });

  const handleReject = useMutation({
    mutationFn: (appId: string) => api.post(`/application/${appId}/reject`),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['event-applications', id] })
  });

  if (eventLoading || appsLoading) return <Layout><div className="animate-pulse h-96 bg-white rounded-[2.5rem]"></div></Layout>;
  if (!event) return <Layout><div className="text-center p-12">Событие не найдено</div></Layout>;

  return (
    <Layout>
      <button onClick={() => navigate(-1)} className="flex items-center gap-1.5 text-slate-400 hover:text-blue-600 mb-6 font-bold transition-all group">
        <ChevronLeft className="w-5 h-5 transition-transform group-hover:-translate-x-1" /> Назад к ленте
      </button>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 space-y-6">
          <div className="bg-white p-8 md:p-10 rounded-[2.5rem] shadow-xl shadow-slate-100 border border-slate-100">
            <h1 className="text-4xl font-black text-slate-900 mb-6 tracking-tight">{event.title}</h1>
            
            <div className="flex flex-wrap gap-3 mb-6">
              <div className="flex items-center gap-2 bg-blue-50/50 px-5 py-2.5 rounded-2xl border border-blue-100/50">
                <Calendar className="w-5 h-5 text-blue-500" />
                <span className="text-sm font-bold text-blue-700">{event.event_date} в {event.start_time}</span>
              </div>
              <div className="flex items-center gap-2 bg-red-50/50 px-5 py-2.5 rounded-2xl border border-red-100/50">
                <MapPin className="w-5 h-5 text-red-500" />
                <span className="text-sm font-bold text-red-700">{event.city}</span>
              </div>
              <div className="flex items-center gap-2 bg-green-50/50 px-5 py-2.5 rounded-2xl border border-green-100/50">
                <Users className="w-5 h-5 text-green-500" />
                <span className="text-sm font-bold text-green-700">Нужно: {event.required_participants}</span>
              </div>
            </div>

            {event.tags && event.tags.length > 0 && (
              <div className="flex flex-wrap gap-2 pt-6 border-t border-slate-50">
                {event.tags.map((tag: string) => (
                  <span key={tag} className="px-4 py-1.5 bg-slate-100 text-slate-500 rounded-xl text-[10px] font-black uppercase tracking-widest border border-slate-200/50">
                    #{tag}
                  </span>
                ))}
              </div>
            )}
          </div>

          {!isCreator && (
            <div className="bg-white p-8 md:p-10 rounded-[2.5rem] shadow-xl shadow-slate-100 border border-slate-100">
              {myApplication ? (
                <div className={`p-8 rounded-3xl border-2 flex flex-col items-center text-center gap-4 ${
                  myApplication.status === 'APPROVED' ? 'bg-green-50 border-green-200' :
                  myApplication.status === 'REJECTED' ? 'bg-red-50 border-red-200' :
                  'bg-slate-50 border-slate-200'
                }`}>
                  {myApplication.status === 'APPROVED' ? (
                    <>
                      <div className="w-16 h-16 bg-green-500 rounded-full flex items-center justify-center text-white shadow-lg shadow-green-200">
                        <CheckCircle className="w-10 h-10" />
                      </div>
                      <h3 className="text-2xl font-black text-green-900">Вас приняли!</h3>
                    </>
                  ) : myApplication.status === 'REJECTED' ? (
                    <>
                      <div className="w-16 h-16 bg-red-500 rounded-full flex items-center justify-center text-white shadow-lg shadow-red-200">
                        <XCircle className="w-10 h-10" />
                      </div>
                      <h3 className="text-2xl font-black text-red-900">Заявка отклонена</h3>
                    </>
                  ) : (
                    <>
                      <div className="w-16 h-16 bg-slate-400 rounded-full flex items-center justify-center text-white shadow-lg shadow-slate-200">
                        <Clock className="w-10 h-10" />
                      </div>
                      <h3 className="text-2xl font-black text-slate-700">Заявка подана</h3>
                    </>
                  )}
                </div>
              ) : (
                <div className="space-y-6">
                  <h3 className="text-2xl font-black text-slate-900 tracking-tight">Присоединиться к игре</h3>
                  {submitError && (
                    <div className="p-4 bg-red-50 border-l-4 border-red-500 text-red-700 text-sm font-bold rounded-r-2xl flex items-center gap-3">
                      <AlertCircle className="w-5 h-5 shrink-0" />
                      <span>{submitError}</span>
                    </div>
                  )}
                  <textarea
                    className="w-full p-6 bg-slate-50 border border-slate-100 rounded-3xl outline-none focus:ring-2 focus:ring-blue-500 focus:bg-white transition-all min-h-[120px] resize-none font-medium"
                    placeholder="Напишите организатору пару слов о себе..."
                    value={comment}
                    onChange={(e) => setComment(e.target.value)}
                  />
                  <button 
                    onClick={() => joinMutation.mutate(comment)}
                    disabled={joinMutation.isPending}
                    className="w-full bg-blue-600 hover:bg-blue-700 text-white py-5 rounded-3xl font-black text-lg shadow-xl shadow-blue-200 transition-all active:scale-[0.98] disabled:opacity-50"
                  >
                    {joinMutation.isPending ? 'Отправка...' : 'Отправить заявку'}
                  </button>
                </div>
              )}
            </div>
          )}
        </div>

        <div className="space-y-6">
           <div className="bg-slate-900 p-8 rounded-[2.5rem] text-white shadow-xl shadow-slate-200">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] opacity-50 mb-6 flex items-center gap-2">
                <UserIcon className="w-3 h-3" /> Организатор
              </h3>
              <div className="flex items-center gap-4">
                 <div className="w-14 h-14 bg-gradient-to-br from-blue-400 to-blue-600 rounded-2xl flex items-center justify-center font-black text-2xl shadow-lg uppercase">
                    {isCreator ? 'ВЫ' : <UserIcon className="w-8 h-8 text-white opacity-50" />}
                 </div>
                 <div>
                    <div className="font-black text-lg tracking-tight">
                      {isCreator ? 'Это ваше событие' : <UserNickname userId={event.owner_id} />}
                    </div>
                    <div className="text-xs font-bold text-blue-400 uppercase tracking-widest mt-0.5">В сети</div>
                 </div>
              </div>
           </div>

           {isCreator && (
              <div className="bg-white p-8 rounded-[2.5rem] shadow-xl shadow-slate-100 border border-slate-100">
                <div className="flex items-center justify-between mb-6">
                  <h3 className="font-black text-slate-900 uppercase text-xs tracking-widest">Заявки</h3>
                  <span className="px-3 py-1 bg-slate-100 text-slate-500 rounded-full text-[10px] font-black">{applications.length}</span>
                </div>
                
                {applications.length === 0 ? (
                  <div className="text-center py-10">
                    <Users className="w-10 h-10 text-slate-100 mx-auto mb-3" />
                    <p className="text-sm font-bold text-slate-300">Пока никто не откликнулся</p>
                  </div>
                ) : (
                  <div className="space-y-4">
                    {applications.map((req) => (
                      <div key={req.id} className="p-5 bg-slate-50 rounded-3xl border border-slate-100 group transition-all hover:bg-white hover:shadow-lg hover:shadow-slate-100">
                        <div className="font-black text-sm text-slate-900 mb-1">
                          <UserNickname userId={req.user_id} />
                        </div>
                        {req.comment && <p className="text-xs text-slate-500 mb-4 italic leading-relaxed">"{req.comment}"</p>}
                        
                        {req.status === 'PENDING' ? (
                          <div className="flex gap-2">
                            <button onClick={() => handleApprove.mutate(req.id)} className="flex-1 bg-green-600 text-white py-2 rounded-xl text-xs font-black uppercase hover:bg-green-700 transition-all shadow-lg shadow-green-100">Принять</button>
                            <button onClick={() => handleReject.mutate(req.id)} className="flex-1 bg-white text-red-500 border border-red-100 py-2 rounded-xl text-xs font-black uppercase hover:bg-red-50 transition-all">Отказ</button>
                          </div>
                        ) : (
                          <div className={`text-[10px] font-black text-center py-2 rounded-xl uppercase tracking-[0.2em] ${
                            req.status === 'APPROVED' ? 'bg-green-100 text-green-600' : 'bg-red-100 text-red-600'
                          }`}>
                            {req.status === 'APPROVED' ? 'Принят' : 'Отклонен'}
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </div>
           )}
        </div>
      </div>
    </Layout>
  );
};
