import React, { useState } from 'react';
import { useQuery, useQueries, useInfiniteQuery } from '@tanstack/react-query';
import api from '../api/client';
import { Layout } from '../components/Layout';
import { Avatar } from '../components/Avatar';
import { 
  Calendar, 
  Clock, 
  CheckCircle, 
  XCircle, 
  Slash, 
  Loader2, 
  AlertCircle,
  ChevronRight,
  QrCode
} from 'lucide-react';
import { Link } from 'react-router-dom';
import { TicketModal } from '../components/TicketModal';

interface Application {
  id: number;
  event_id: number;
  user_id: number;
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED';
  created_at: string;
}

interface Event {
  id: number;
  title: string;
  event_date: string;
  start_time: string;
  owner_id: number;
  status: 'DRAFT' | 'OPEN' | 'CLOSED' | 'COMPLETED' | 'CANCELLED';
}

export const ApplicationsPage = () => {
  const [selectedAppId, setSelectedAppId] = useState<number | null>(null);
  const PAGE_SIZE = 10;

  // 1. Получаем список моих заявок с пагинацией
  const { 
    data: appsPages, 
    isLoading: appsLoading, 
    error: appsError,
    fetchNextPage,
    hasNextPage,
    isFetchingNextPage
  } = useInfiniteQuery({
    queryKey: ['my-applications'],
    initialPageParam: 0 as number,
    queryFn: async ({ pageParam }) => {
      const response = await api.get('/application/my', {
        params: {
          start: pageParam,
          count: PAGE_SIZE
        }
      });
      return response.data as { applications: Application[] };
    },
    getNextPageParam: (lastPage, allPages) => {
      if (lastPage.applications.length < PAGE_SIZE) return undefined;
      // Используем количество уже загруженных элементов как смещение (start)
      return allPages.reduce((acc, page) => acc + page.applications.length, 0);
    }
  });

  const applications = appsPages?.pages.flatMap(page => page.applications) || [];

  // 2. Получаем данные о каждом событии параллельно
  const eventQueries = useQueries({
    queries: applications.map(app => ({
      queryKey: ['event', app.event_id],
      queryFn: async () => {
        const response = await api.get(`/event/${app.event_id}`);
        return response.data as Event;
      },
      enabled: !!app.event_id,
      staleTime: 5 * 60 * 1000
    }))
  });

  const isLoadingInitial = appsLoading || (applications.length > 0 && eventQueries.some(q => q.isLoading && !q.data));

  // Функция для маппинга статуса события
  const getEventStatusInfo = (status: Event['status']) => {
    switch (status) {
      case 'OPEN': return { text: 'Идёт сбор', color: 'text-green-600' };
      case 'CLOSED': return { text: 'Сбор закрыт', color: 'text-orange-600' };
      case 'CANCELLED': return { text: 'Отменено', color: 'text-red-600' };
      case 'COMPLETED': return { text: 'Завершено', color: 'text-slate-500' };
      default: return { text: status, color: 'text-slate-400' };
    }
  };

  // Функция для маппинга статуса заявки (правое поле)
  const getAppStatusInfo = (status: Application['status']) => {
    switch (status) {
      case 'PENDING': return { 
        text: 'В ожидании', 
        bg: 'bg-amber-100', 
        iconColor: 'text-amber-600', 
        textColor: 'text-amber-700',
        icon: Clock 
      };
      case 'APPROVED': return { 
        text: 'Одобрена', 
        bg: 'bg-green-100', 
        iconColor: 'text-green-600', 
        textColor: 'text-green-700',
        icon: CheckCircle 
      };
      case 'REJECTED': return { 
        text: 'Отклонена', 
        bg: 'bg-red-100', 
        iconColor: 'text-red-600', 
        textColor: 'text-red-700',
        icon: XCircle 
      };
      case 'CANCELLED': return { 
        text: 'Отменена', 
        bg: 'bg-slate-100', 
        iconColor: 'text-slate-500', 
        textColor: 'text-slate-600',
        icon: Slash 
      };
    }
  };

  return (
    <Layout>
      <div className="max-w-3xl mx-auto space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-3xl font-black text-slate-900 tracking-tight">Мои заявки</h1>
          <span className="bg-white px-4 py-1.5 rounded-2xl border border-slate-100 text-xs font-black uppercase text-slate-400 shadow-sm">
            Всего загружено: {applications.length}
          </span>
        </div>

        {isLoadingInitial ? (
          <div className="flex flex-col items-center justify-center py-20 text-slate-400">
            <Loader2 className="w-10 h-10 animate-spin mb-4" />
            <p className="font-bold">Загружаем ваши заявки...</p>
          </div>
        ) : appsError ? (
          <div className="p-8 text-center bg-red-50 rounded-3xl border border-red-100">
            <AlertCircle className="w-12 h-12 text-red-400 mx-auto mb-3" />
            <h3 className="text-lg font-bold text-red-900">Ошибка загрузки</h3>
            <p className="text-red-600 text-sm">Не удалось получить список заявок. Попробуйте обновить страницу.</p>
          </div>
        ) : applications.length === 0 ? (
          <div className="p-16 text-center bg-white rounded-[2.5rem] border-2 border-dashed border-slate-100">
            <div className="w-20 h-20 bg-slate-50 rounded-full flex items-center justify-center mx-auto mb-6">
               <Calendar className="w-10 h-10 text-slate-200" />
            </div>
            <h3 className="text-2xl font-black text-slate-900 mb-2">Заявок пока нет</h3>
            <p className="text-slate-500 font-medium mb-8">Вы еще не подавали заявки на участие в мероприятиях.</p>
            <Link to="/" className="inline-flex items-center gap-2 px-8 py-4 bg-yellow-400 text-slate-900 rounded-2xl font-black hover:bg-yellow-500 transition-all shadow-xl shadow-yellow-100">
              Найти мероприятие <ChevronRight className="w-5 h-5" />
            </Link>
          </div>
        ) : (
          <div className="space-y-4">
            <div className="grid gap-4">
              {applications.map((app, index) => {
                const eventQuery = eventQueries[index];
                const event = eventQuery?.data;
                const appInfo = getAppStatusInfo(app.status);
                const eventInfo = event ? getEventStatusInfo(event.status) : null;

                return (
                  <div 
                    key={app.id}
                    className="bg-white rounded-[2rem] border border-slate-100 shadow-xl shadow-slate-200/50 overflow-hidden flex items-stretch group hover:border-blue-200 transition-all"
                  >
                    {/* Основная часть (слева) */}
                    <Link 
                      to={event ? `/events/${event.id}` : '#'} 
                      className="flex-1 p-6 flex items-center gap-6 min-w-0"
                    >
                      <Avatar 
                        userId={event?.owner_id} 
                        size="md" 
                        className="shadow-lg shadow-blue-50 group-hover:scale-105 transition-transform"
                      />
                      
                      <div className="flex-1 min-w-0">
                        {eventQuery.isLoading ? (
                          <div className="animate-pulse space-y-2">
                            <div className="h-6 bg-slate-100 rounded w-3/4"></div>
                            <div className="h-4 bg-slate-50 rounded w-1/2"></div>
                          </div>
                        ) : event ? (
                          <>
                            <h3 className="text-xl font-black text-slate-900 mb-2 truncate group-hover:text-amber-600 transition-colors">
                              {event.title}
                            </h3>
                            <div className="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm font-bold uppercase tracking-wider">
                              <span className="text-slate-400 flex items-center gap-1.5">
                                <Calendar className="w-4 h-4 text-amber-600" /> {event.event_date}
                              </span>
                              <span className="text-slate-400 flex items-center gap-1.5">
                                <Clock className="w-4 h-4 text-amber-600" /> {event.start_time}
                              </span>
                              <span className={`${eventInfo?.color} ml-1`}>
                                {eventInfo?.text}
                              </span>
                            </div>
                          </>
                        ) : (
                          <span className="text-slate-400 font-bold italic">Информация о событии недоступна</span>
                        )}
                      </div>
                    </Link>

                    {/* Краткое поле (справа) */}
                    <div className={`w-32 sm:w-48 ${appInfo.bg} flex flex-col items-center justify-center p-4 border-l border-white/50 relative`}>
                      <appInfo.icon className={`w-8 h-8 ${appInfo.iconColor} mb-2`} />
                      <span className={`text-[10px] font-black uppercase tracking-tighter text-center ${appInfo.textColor} mb-2`}>
                        {appInfo.text}
                      </span>
                      
                      {app.status === 'APPROVED' && (
                        <button 
                          onClick={(e) => {
                            e.preventDefault();
                            e.stopPropagation();
                            setSelectedAppId(app.id);
                          }}
                          className="flex items-center gap-1.5 px-3 py-1.5 bg-white/80 hover:bg-white rounded-xl text-[10px] font-black uppercase text-green-700 shadow-sm transition-all border border-green-200"
                        >
                          <QrCode className="w-3.5 h-3.5" /> Билет
                        </button>
                      )}

                      <div className="absolute top-2 right-2 opacity-20">
                         <ChevronRight className={`w-4 h-4 ${appInfo.textColor}`} />
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>

            {hasNextPage && (
              <div className="flex justify-center pt-8 pb-12">
                <button
                  onClick={() => fetchNextPage()}
                  disabled={isFetchingNextPage}
                  className="px-8 py-4 bg-white border border-slate-200 text-slate-600 rounded-2xl font-black text-xs uppercase tracking-widest hover:border-blue-500 hover:text-amber-600 transition-all shadow-xl shadow-slate-100/50 disabled:opacity-50"
                >
                  {isFetchingNextPage ? 'Загрузка...' : 'Загрузить ещё'}
                </button>
              </div>
            )}
          </div>
        )}
        
        {selectedAppId && (
          <TicketModal 
            applicationId={selectedAppId} 
            onClose={() => setSelectedAppId(null)} 
          />
        )}
      </div>
    </Layout>
  );
};
