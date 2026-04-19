import React, { useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient, useInfiniteQuery } from '@tanstack/react-query';
import { Layout } from '../components/Layout';
import { Avatar } from '../components/Avatar';
import api from '../api/client';
import { Calendar, MapPin, Users, ChevronLeft, CheckCircle, Clock, XCircle, AlertCircle, User as UserIcon, QrCode, MessageSquare, Send, X, Star } from 'lucide-react';
import { ScannerModal } from '../components/ScannerModal';
import { TicketModal } from '../components/TicketModal';

interface Application {
  id: string;
  event_id: string;
  user_id: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  applicant_comment?: string;
  organizer_comment?: string;
}

// Вспомогательный компонент для загрузки никнейма пользователя по ID
const UserNickname = ({ userId, className }: { userId: string | number, className?: string }) => {
  const { data: user, isLoading } = useQuery({
    queryKey: ['user', userId],
    queryFn: async () => {
      const response = await api.get(`/user/${userId}`);
      return response.data;
    },
    staleTime: 5 * 60 * 1000,
  });

  if (isLoading) return <span className="animate-pulse bg-slate-200 h-4 w-20 rounded inline-block"></span>;
  return <span className={className}>{user?.nickname || `Игрок #${userId}`}</span>;
};

export const EventDetailsPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [submitError, setSubmitError] = useState('');
  const [applicantComment, setApplicantComment] = useState('');
  const [organizerComment, setOrganizerComment] = useState('');
  const [isScannerOpen, setIsScannerOpen] = useState(false);
  const [isTicketOpen, setIsTicketOpen] = useState(false);
  
  // Состояние для управления процессом одобрения/отклонения
  const [pendingAction, setPendingAction] = useState<{ id: string, type: 'APPROVE' | 'REJECT' } | null>(null);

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

  const { data: owner } = useQuery({
    queryKey: ['user', event?.owner_id],
    queryFn: async () => {
      const response = await api.get(`/user/${event?.owner_id}`);
      return response.data;
    },
    enabled: !!event?.owner_id && event?.owner_id !== currentUser?.id
  });

  const APPS_PAGE_SIZE = 10;
  const { 
    data: appsPages, 
    isLoading: appsLoading,
    fetchNextPage: fetchNextApps,
    hasNextPage: hasNextApps,
    isFetchingNextPage: isFetchingNextApps
  } = useInfiniteQuery({
    queryKey: ['event-applications', id],
    initialPageParam: 0 as number,
    queryFn: async ({ pageParam }) => {
      const response = await api.get(`/application/event/${id}`, {
        params: {
          start: pageParam,
          count: APPS_PAGE_SIZE
        }
      });
      return response.data as { applications: Application[] };
    },
    getNextPageParam: (lastPage, allPages) => {
      if (lastPage.applications.length < APPS_PAGE_SIZE) return undefined;
      return allPages.reduce((acc, page) => acc + page.applications.length, 0);
    },
    enabled: !!event
  });

  const isCreator = currentUser && event && String(currentUser.id) === String(event.owner_id);
  const applications = appsPages?.pages.flatMap(page => page.applications) || [];
  const myApplication = applications.find(a => String(a.user_id) === String(currentUser?.id));

  const joinMutation = useMutation({
    mutationFn: () => api.post(`/application/submit/${id}`, { applicant_comment: applicantComment }),
    onSuccess: () => {
      setSubmitError('');
      setApplicantComment('');
      queryClient.invalidateQueries({ queryKey: ['event-applications', id] });
    },
    onError: (err: any) => {
      setSubmitError(err.response?.data?.message || 'Не удалось отправить заявку.');
    }
  });

  const favoriteMutation = useMutation({
    mutationFn: async () => {
      if (event?.is_favourite) {
        return api.delete(`/favorites/${id}`);
      } else {
        return api.post(`/favorites/${id}`);
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['event', id] });
    }
  });

  const handleApprove = useMutation({
    mutationFn: (appId: string) => api.post(`/application/${appId}/approve`, { comment: organizerComment }),
    onSuccess: () => {
      setOrganizerComment('');
      setPendingAction(null);
      queryClient.invalidateQueries({ queryKey: ['event-applications', id] });
    }
  });

  const handleReject = useMutation({
    mutationFn: (appId: string) => api.post(`/application/${appId}/reject`, { comment: organizerComment }),
    onSuccess: () => {
      setOrganizerComment('');
      setPendingAction(null);
      queryClient.invalidateQueries({ queryKey: ['event-applications', id] });
    }
  });

  if (eventLoading || (appsLoading && !applications.length)) return <Layout><div className="animate-pulse h-96 bg-white rounded-[2.5rem]"></div></Layout>;
  if (!event) return <Layout><div className="text-center p-12">Событие не найдено</div></Layout>;

  return (
    <Layout>
      <button onClick={() => navigate(-1)} className="flex items-center gap-1.5 text-slate-400 hover:text-blue-600 mb-6 font-bold transition-all group">
        <ChevronLeft className="w-5 h-5 transition-transform group-hover:-translate-x-1" /> Назад к ленте
      </button>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 space-y-6">
          {/* Основная карточка события */}
          <div className="bg-white p-8 md:p-10 rounded-[2.5rem] shadow-xl shadow-slate-100 border border-slate-100">
            <div className="flex justify-between items-start mb-6">
              <div className="flex flex-col gap-3">
                <div className="flex items-center gap-4">
                  <h1 className="text-4xl font-black text-slate-900 tracking-tight">{event.title}</h1>
                  {!isCreator && (
                    <button
                      onClick={() => favoriteMutation.mutate()}
                      disabled={favoriteMutation.isPending}
                      className={`w-12 h-12 flex items-center justify-center rounded-2xl transition-all shadow-lg ${
                        event.is_favourite 
                          ? 'bg-amber-50 text-amber-500 shadow-amber-100' 
                          : 'bg-slate-50 text-slate-300 hover:text-amber-400 hover:bg-amber-50 shadow-slate-100'
                      }`}
                      title={event.is_favourite ? "Удалить из избранного" : "Добавить в избранное"}
                    >
                      <Star className={`w-6 h-6 ${event.is_favourite ? 'fill-current' : ''}`} />
                    </button>
                  )}
                </div>
                <div className="flex items-center">
                  {event.status === 'OPEN' && <span className="px-3 py-1 bg-green-100 text-green-700 text-[10px] font-black uppercase tracking-widest rounded-xl">Открыто</span>}
                  {event.status === 'CLOSED' && <span className="px-3 py-1 bg-slate-200 text-slate-700 text-[10px] font-black uppercase tracking-widest rounded-xl">Закрыто</span>}
                  {event.status === 'CANCELLED' && <span className="px-3 py-1 bg-red-100 text-red-700 text-[10px] font-black uppercase tracking-widest rounded-xl">Отменено</span>}
                  {event.status === 'SUSPENDED' && <span className="px-3 py-1 bg-amber-100 text-amber-700 text-[10px] font-black uppercase tracking-widest rounded-xl">Приостановлено</span>}
                </div>
              </div>
              {isCreator && (
                <Link to={`/events/${id}/edit`} className="flex items-center gap-2 px-4 py-2 bg-slate-100 text-slate-600 rounded-2xl text-xs font-black uppercase tracking-widest hover:bg-slate-200 transition-all shrink-0">
                  Редактировать
                </Link>
              )}
            </div>
            
            <p className="text-slate-600 mb-8 font-medium whitespace-pre-wrap leading-relaxed">
              {event.description || 'Описание не предоставлено организатором.'}
            </p>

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

          {/* Блок действий: Подача заявки для игрока ИЛИ Список заявок для организатора */}
          <div className="bg-white p-8 md:p-10 rounded-[2.5rem] shadow-xl shadow-slate-100 border border-slate-100">
            {isCreator ? (
              <div className="space-y-6">
                <div className="flex items-center justify-between mb-4">
                  <h3 className="text-2xl font-black text-slate-900 tracking-tight">Заявки на участие</h3>
                  <div className="flex items-center gap-3">
                    <button 
                      onClick={() => setIsScannerOpen(true)}
                      className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-2xl text-xs font-black uppercase tracking-widest hover:bg-indigo-700 transition-all shadow-lg shadow-indigo-100"
                    >
                      <QrCode className="w-4 h-4" /> Сканер
                    </button>
                    <span className="px-4 py-1.5 bg-blue-50 text-blue-600 rounded-2xl text-xs font-black uppercase tracking-widest border border-blue-100/50">
                      Загружено: {applications.length}
                    </span>
                  </div>
                </div>

                {applications.length === 0 && !appsLoading ? (
                  <div className="text-center py-12 bg-slate-50 rounded-[2rem] border-2 border-dashed border-slate-100">
                    <Users className="w-12 h-12 text-slate-200 mx-auto mb-4" />
                    <p className="text-slate-400 font-bold uppercase text-[10px] tracking-widest">Пока заявок нет</p>
                  </div>
                ) : (
                  <div className="space-y-4">
                    <div className="space-y-4">
                      {applications.map((req) => (
                        <div key={req.id} className="bg-slate-50 rounded-3xl border border-slate-100 flex flex-col overflow-hidden group hover:bg-white hover:shadow-xl hover:shadow-slate-100 transition-all">
                          <div className="flex items-stretch">
                             {/* Левая часть: Игрок */}
                             <div className="flex-1 p-6 flex items-center gap-4 min-w-0">
                                <Link to={`/profile/${req.user_id}`} className="hover:scale-105 transition-transform shrink-0">
                                   <Avatar userId={req.user_id} size="md" />
                                </Link>
                                <div className="min-w-0 flex flex-col">
                                   <Link to={`/profile/${req.user_id}`} className="font-black text-slate-900 tracking-tight text-lg truncate hover:text-blue-600 transition-colors">
                                      <UserNickname userId={req.user_id} />
                                   </Link>
                                   {req.applicant_comment && (
                                      <p className="text-xs text-slate-500 font-medium italic truncate max-w-xs flex items-center gap-1 mt-0.5">
                                         <MessageSquare className="w-3 h-3 shrink-0" /> {req.applicant_comment}
                                      </p>
                                   )}
                                </div>
                             </div>

                             {/* Правая часть: Статус или Кнопки действий */}
                             <div className="shrink-0 flex">
                             {req.status === 'PENDING' ? (
                                <div className="px-6 flex items-center gap-2 border-l border-slate-200 bg-slate-50/50">
                                   {pendingAction?.id === req.id ? (
                                      <button 
                                        onClick={() => { setPendingAction(null); setOrganizerComment(''); }} 
                                        className="p-2.5 bg-slate-200 text-slate-600 rounded-xl hover:bg-slate-300 transition-all"
                                        title="Отмена"
                                      >
                                         <X className="w-5 h-5" />
                                      </button>
                                   ) : (
                                      <>
                                         <button 
                                           onClick={() => { setPendingAction({ id: req.id, type: 'APPROVE' }); setOrganizerComment(''); }} 
                                           className="px-6 py-2.5 bg-green-600 text-white rounded-xl text-xs font-black uppercase hover:bg-green-700 transition-all shadow-lg shadow-green-100"
                                         >
                                           Принять
                                         </button>
                                         <button 
                                           onClick={() => { setPendingAction({ id: req.id, type: 'REJECT' }); setOrganizerComment(''); }} 
                                           className="px-6 py-2.5 bg-white text-red-500 border border-red-100 rounded-xl text-xs font-black uppercase hover:bg-red-50 transition-all"
                                         >
                                           Отказ
                                         </button>
                                      </>
                                   )}
                                </div>
                             ) : (
                                <div className={`w-32 sm:w-40 flex flex-col items-center justify-center border-l border-white/20 transition-all ${
                                   req.status === 'APPROVED' ? 'bg-green-600 text-white' : 'bg-red-500 text-white opacity-80'
                                }`}>
                                   {req.status === 'APPROVED' ? (
                                   <>
                                      <CheckCircle className="w-6 h-6 mb-1" />
                                      <span className="text-[10px] font-black uppercase tracking-widest text-center">Принято</span>
                                   </>
                                   ) : (
                                   <>
                                      <XCircle className="w-6 h-6 mb-1" />
                                      <span className="text-[10px] font-black uppercase tracking-widest text-center">Отклонено</span>
                                   </>
                                   )}
                                </div>
                             )}
                             </div>
                          </div>

                          {/* Вспомогательная форма комментария при действии */}
                          {pendingAction?.id === req.id && (
                             <div className="px-6 pb-6 pt-2 bg-slate-100/30 border-t border-slate-100 animate-in slide-in-from-top-2 duration-200">
                                <div className="flex flex-col gap-3">
                                   <label className="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1 block">
                                      Комментарий к ответу ({pendingAction.type === 'APPROVE' ? 'Одобрение' : 'Отказ'})
                                   </label>
                                   <div className="flex gap-2">
                                      <textarea 
                                         className="flex-1 p-3 bg-white border border-slate-200 rounded-xl outline-none focus:ring-2 focus:ring-blue-500 font-medium min-h-[50px] resize-none text-sm"
                                         placeholder="Ваше сообщение игроку..."
                                         autoFocus
                                         value={organizerComment}
                                         onChange={(e) => setOrganizerComment(e.target.value)}
                                      />
                                      <button 
                                         onClick={() => pendingAction.type === 'APPROVE' ? handleApprove.mutate(req.id) : handleReject.mutate(req.id)}
                                         disabled={handleApprove.isPending || handleReject.isPending}
                                         className={`shrink-0 px-4 rounded-xl flex items-center justify-center text-white transition-all shadow-lg ${
                                            pendingAction.type === 'APPROVE' ? 'bg-green-600 hover:bg-green-700 shadow-green-100' : 'bg-red-500 hover:bg-red-600 shadow-red-100'
                                         }`}
                                      >
                                         {handleApprove.isPending || handleReject.isPending ? (
                                            <Loader2 className="w-5 h-5 animate-spin" />
                                         ) : (
                                            <Send className="w-5 h-5" />
                                         )}
                                      </button>
                                   </div>
                                </div>
                             </div>
                          )}

                          {req.organizer_comment && !pendingAction && (
                             <div className="px-6 pb-4 pt-2 bg-slate-100/50 border-t border-slate-100">
                                <p className="text-[10px] text-slate-400 font-black uppercase tracking-widest mb-1">Ваш ответ:</p>
                                <p className="text-xs text-slate-600 font-medium italic">{req.organizer_comment}</p>
                             </div>
                          )}
                        </div>
                      ))}
                    </div>

                    {hasNextApps && (
                      <div className="flex justify-center pt-4">
                        <button
                          onClick={() => fetchNextApps()}
                          disabled={isFetchingNextApps}
                          className="px-8 py-3 bg-white border border-slate-200 text-slate-600 rounded-2xl font-black text-xs uppercase tracking-widest hover:border-blue-500 hover:text-blue-600 transition-all shadow-xl shadow-slate-100/50 disabled:opacity-50"
                        >
                          {isFetchingNextApps ? 'Загрузка...' : 'Загрузить ещё заявки'}
                        </button>
                      </div>
                    )}
                  </div>
                )}
              </div>
            ) : myApplication ? (
              <div className={`p-10 rounded-[2.5rem] border-2 flex flex-col items-center text-center gap-6 ${
                myApplication.status === 'APPROVED' ? 'bg-green-50 border-green-200' :
                myApplication.status === 'REJECTED' ? 'bg-red-50 border-red-200' :
                'bg-slate-50 border-slate-200'
              }`}>
                {myApplication.status === 'APPROVED' ? (
                  <>
                    <div className="w-20 h-20 bg-green-500 rounded-full flex items-center justify-center text-white shadow-xl shadow-green-200">
                      <CheckCircle className="w-12 h-12" />
                    </div>
                    <div>
                      <h3 className="text-3xl font-black text-green-900 tracking-tight mb-2">Вас приняли!</h3>
                      <p className="text-green-700 font-medium mb-4">Готовьтесь к игре, организатор ждет вас.</p>
                      {myApplication.organizer_comment && (
                         <div className="bg-white/50 p-4 rounded-2xl border border-green-100 mb-6 text-left">
                            <p className="text-[10px] font-black text-green-600 uppercase tracking-widest mb-1">Комментарий организатора:</p>
                            <p className="text-sm text-green-800 font-medium italic">"{myApplication.organizer_comment}"</p>
                         </div>
                      )}
                      <button 
                        onClick={() => setIsTicketOpen(true)}
                        className="flex items-center justify-center gap-2 w-full max-w-xs mx-auto py-4 bg-white text-green-600 rounded-2xl font-black text-sm uppercase tracking-widest shadow-lg shadow-green-100 hover:shadow-green-200 transition-all active:scale-[0.98] border border-green-200"
                      >
                        <QrCode className="w-5 h-5" /> Показать билет
                      </button>
                    </div>
                  </>
                ) : myApplication.status === 'REJECTED' ? (
                  <>
                    <div className="w-20 h-20 bg-red-500 rounded-full flex items-center justify-center text-white shadow-xl shadow-red-200">
                      <XCircle className="w-12 h-12" />
                    </div>
                    <div>
                      <h3 className="text-3xl font-black text-red-900 tracking-tight mb-2">Заявка отклонена</h3>
                      <p className="text-red-700 font-medium">К сожалению, на этот раз не получилось.</p>
                      {myApplication.organizer_comment && (
                         <div className="mt-4 bg-white/50 p-4 rounded-2xl border border-red-100 text-left">
                            <p className="text-[10px] font-black text-red-600 uppercase tracking-widest mb-1">Комментарий организатора:</p>
                            <p className="text-sm text-red-800 font-medium italic">"{myApplication.organizer_comment}"</p>
                         </div>
                      )}
                    </div>
                  </>
                ) : (
                  <>
                    <div className="w-20 h-20 bg-slate-400 rounded-full flex items-center justify-center text-white shadow-xl shadow-slate-200">
                      <Clock className="w-12 h-12" />
                    </div>
                    <div>
                      <h3 className="text-3xl font-black text-slate-700 tracking-tight mb-2">Заявка на рассмотрении</h3>
                      <p className="text-slate-500 font-medium">Организатор скоро примет решение.</p>
                      {myApplication.applicant_comment && (
                         <div className="mt-4 bg-white/50 p-4 rounded-2xl border border-slate-100 text-left">
                            <p className="text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1">Ваш комментарий:</p>
                            <p className="text-sm text-slate-600 font-medium italic">"{myApplication.applicant_comment}"</p>
                         </div>
                      )}
                    </div>
                  </>
                )}
              </div>
            ) : (
              <div className="space-y-6 flex flex-col items-center py-4 text-center w-full">
                <h3 className="text-3xl font-black text-slate-900 tracking-tight">Присоединиться к игре</h3>
                {submitError && (
                  <div className="w-full p-4 bg-red-50 border-l-4 border-red-500 text-red-700 text-sm font-bold rounded-r-2xl flex items-center gap-3">
                    <AlertCircle className="w-5 h-5 shrink-0" />
                    <span>{submitError}</span>
                  </div>
                )}
                
                <div className="w-full max-w-md space-y-2">
                  <label className="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1 text-left block">Ваш комментарий к заявке... (необязательно)</label>
                  <textarea 
                    className="w-full p-4 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-blue-500 font-medium min-h-[100px] resize-none text-sm"
                    placeholder="Ваш комментарий к заявке..."
                    value={applicantComment}
                    onChange={(e) => setApplicantComment(e.target.value)}
                  />
                </div>

                <p className="text-slate-500 font-medium max-w-sm">Отправьте заявку, и организатор рассмотрит вашу кандидатуру.</p>
                <button 
                  onClick={() => joinMutation.mutate()}
                  disabled={joinMutation.isPending || event.status !== 'OPEN'}
                  className="w-full max-w-md bg-blue-600 hover:bg-blue-700 text-white py-6 rounded-3xl font-black text-xl shadow-xl shadow-blue-200 transition-all active:scale-[0.98] disabled:opacity-50"
                >
                  {joinMutation.isPending ? 'Отправка...' : event.status !== 'OPEN' ? 'Приём заявок закрыт' : 'Отправить заявку'}
                </button>
              </div>
            )}
          </div>
        </div>

        {/* Правая колонка с информацией об организаторе */}
        <div className="space-y-6">
           <div className="bg-slate-900 p-8 rounded-[2.5rem] text-white shadow-xl shadow-slate-200">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] opacity-50 mb-6 flex items-center gap-2">
                <UserIcon className="w-3 h-3" /> Организатор
              </h3>
              <div className="flex items-center gap-4">
                 <Link to={isCreator ? "/profile" : `/profile/${event.owner_id}`} className="hover:scale-105 transition-transform shrink-0">
                    <Avatar 
                      userId={event.owner_id} 
                      nickname={isCreator ? currentUser?.nickname : owner?.nickname} 
                      size="lg" 
                      className="shadow-lg shadow-blue-500/20"
                    />
                 </Link>
                 <div className="min-w-0 flex-1">
                    <Link to={isCreator ? "/profile" : `/profile/${event.owner_id}`} className="font-black text-lg leading-tight tracking-tight hover:text-blue-400 transition-colors">
                      {isCreator ? 'Это ваше мероприятие' : <UserNickname userId={event.owner_id} />}
                    </Link>
                 </div>
              </div>
           </div>
        </div>
      </div>

      {isScannerOpen && event && (
        <ScannerModal 
          eventId={Number(event.id)} 
          eventTitle={event.title}
          onClose={() => setIsScannerOpen(false)} 
        />
      )}

      {isTicketOpen && myApplication && (
        <TicketModal 
          applicationId={Number(myApplication.id)} 
          onClose={() => setIsTicketOpen(false)} 
        />
      )}
    </Layout>
  );
};

const Loader2 = ({ className }: { className?: string }) => (
  <svg 
    className={`animate-spin ${className}`} 
    xmlns="http://www.w3.org/2000/svg" 
    fill="none" 
    viewBox="0 0 24 24"
  >
    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
  </svg>
);
