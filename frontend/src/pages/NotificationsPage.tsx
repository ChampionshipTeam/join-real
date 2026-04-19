import { useState } from 'react';
import { Layout } from '../components/Layout';
import { useQuery, useMutation, useQueryClient, useInfiniteQuery } from '@tanstack/react-query';
import api from '../api/client';
import { Bell, Check, Inbox, Loader2, Filter, ChevronRight, UserPlus, Calendar, Clock, AlertTriangle, CheckCircle2, XCircle, MapPin } from 'lucide-react';
import { Link } from 'react-router-dom';

interface NotificationData {
  event_id?: string;
  event_name?: string;
  city?: string;
  comment?: string;
  related_user_id?: string;
}

interface Notification {
  id: number;
  notification_type: string;
  is_read: boolean;
  created_at: string;
  data: NotificationData;
}

const NOTIFICATION_CONFIG: Record<string, { message: (data: NotificationData) => string; icon: any; color: string }> = {
  APPROVED_APPLICATION: {
    message: (data) => `Ваша заявка на мероприятие '${data.event_name}' одобрена!`,
    icon: CheckCircle2,
    color: 'text-green-600'
  },
  REJECTED_APPLICATION: {
    message: (data) => `Ваша заявка на мероприятие '${data.event_name}' отклонена.`,
    icon: XCircle,
    color: 'text-red-600'
  },
  PENDING_APPLICATION: {
    message: (data) => `Новая заявка на ваше мероприятие '${data.event_name}' ожидает рассмотрения.`,
    icon: Clock,
    color: 'text-amber-600'
  },
  OPEN_EVENT: {
    message: (data) => `Мероприятие '${data.event_name}' теперь открыто для регистрации!`,
    icon: Calendar,
    color: 'text-amber-600'
  },
  CLOSED_EVENT: {
    message: (data) => `Регистрация на мероприятие '${data.event_name}' закрыта.`,
    icon: Clock,
    color: 'text-slate-600'
  },
  CANCELLED_EVENT: {
    message: (data) => `Мероприятие '${data.event_name}' было отменено.`,
    icon: AlertTriangle,
    color: 'text-red-600'
  },
  SUSPENDED_EVENT: {
    message: (data) => `Мероприятие '${data.event_name}' временно приостановлено.`,
    icon: AlertTriangle,
    color: 'text-amber-600'
  },
  SUBSCRIBED_USER: {
    message: () => `У вас новый подписчик!`,
    icon: UserPlus,
    color: 'text-indigo-600'
  }
};

export const NotificationsPage = () => {
  const queryClient = useQueryClient();
  const [showOnlyUnread, setShowOnlyUnread] = useState(false);
  
  const PAGE_SIZE = 20;

  const { 
    data: notificationsData, 
    isLoading, 
    fetchNextPage, 
    hasNextPage, 
    isFetchingNextPage 
  } = useInfiniteQuery({
    queryKey: ['notifications', showOnlyUnread],
    initialPageParam: undefined as number | undefined,
    queryFn: async ({ pageParam }) => {
      const response = await api.get('/notifications', {
        params: {
          unread: showOnlyUnread,
          count: PAGE_SIZE,
          lastId: pageParam
        }
      });
      return response.data as { notifications: Notification[], hasNext: boolean };
    },
    getNextPageParam: (lastPage) => {
      if (!lastPage.hasNext || lastPage.notifications.length === 0) return undefined;
      return lastPage.notifications[lastPage.notifications.length - 1].id;
    }
  });

  const readMutation = useMutation({
    mutationFn: (id: number) => api.post(`/notifications/${id}/read`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['notifications'] });
    }
  });

  const notifications = notificationsData?.pages.flatMap(page => page.notifications) || [];

  const visibleNotifications = notifications.filter(n => {
    const isKnown = n.notification_type in NOTIFICATION_CONFIG;
    if (!isKnown) {
      console.warn(`Unknown notification type received: ${n.notification_type}`, n);
    }
    return isKnown;
  });

  const getNotificationLink = (n: Notification) => {
    if (n.notification_type === 'SUBSCRIBED_USER' && n.data.related_user_id) {
      return `/profile/${n.data.related_user_id}`;
    }
    if (n.data.event_id) {
      return `/events/${n.data.event_id}`;
    }
    return null;
  };

  return (
    <Layout>
      <div className="max-w-2xl mx-auto">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between mb-8 gap-4">
          <h1 className="text-2xl font-black text-slate-900 tracking-tight flex items-center gap-3">
            <Bell className="w-6 h-6 text-amber-600" /> Уведомления
          </h1>
          
          <div className="flex items-center gap-2">
            <button
              onClick={() => setShowOnlyUnread(!showOnlyUnread)}
              className={`flex items-center gap-2 px-4 py-2 rounded-2xl text-xs font-bold uppercase tracking-widest transition-all ${
                showOnlyUnread 
                  ? 'bg-yellow-400 text-slate-900 shadow-lg shadow-yellow-100' 
                  : 'bg-white text-slate-500 border border-slate-200 hover:border-yellow-200'
              }`}
            >
              <Filter className="w-3.5 h-3.5" />
              {showOnlyUnread ? 'Только новые' : 'Все'}
            </button>

            <span className="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] bg-slate-100 px-3 py-2 rounded-xl">
              Найдено: {visibleNotifications.length}
            </span>
          </div>
        </div>

        {(isLoading && visibleNotifications.length === 0) ? (
          <div className="animate-pulse space-y-4">
            <div className="h-24 bg-white rounded-3xl border border-slate-100 shadow-xl shadow-slate-100/50"></div>
            <div className="h-24 bg-white rounded-3xl border border-slate-100 shadow-xl shadow-slate-100/50"></div>
          </div>
        ) : visibleNotifications.length === 0 ? (
          <div className="p-12 text-center bg-white rounded-[2rem] border-2 border-dashed border-slate-200">
            <div className="w-16 h-16 bg-slate-50 rounded-full flex items-center justify-center mx-auto mb-4">
              <Inbox className="w-8 h-8 text-slate-300" />
            </div>
            <h3 className="text-xl font-bold text-slate-900">
              {showOnlyUnread ? 'Новых уведомлений нет' : 'Уведомлений нет'}
            </h3>
            <p className="text-slate-500 text-sm mt-1 font-medium">
              {showOnlyUnread 
                ? 'Вы прочитали все уведомления. Отлично!' 
                : 'Мы сообщим, когда произойдет что-то важное'}
            </p>
            {showOnlyUnread && (
              <button 
                onClick={() => setShowOnlyUnread(false)}
                className="mt-6 text-amber-600 font-bold text-sm hover:underline"
              >
                Показать все уведомления
              </button>
            )}
          </div>
        ) : (
          <div className="space-y-4">
            {visibleNotifications.map((n) => {
              const config = NOTIFICATION_CONFIG[n.notification_type];
              const Icon = config.icon;
              const link = getNotificationLink(n);

              return (
                <div 
                  key={n.id} 
                  className={`bg-white rounded-3xl shadow-xl shadow-slate-100/50 border transition-all flex flex-col relative overflow-hidden ${
                    n.is_read 
                      ? 'border-slate-100 opacity-75' 
                      : 'border-yellow-100 bg-gradient-to-r from-white to-yellow-50/30'
                  }`}
                >
                  <div className="p-6 flex items-start gap-4">
                    <div className={`p-3 rounded-2xl bg-white border border-slate-100 shadow-sm ${config.color} shrink-0`}>
                      <Icon className="w-6 h-6" />
                    </div>
                    
                    <div className="flex-1 space-y-1 min-w-0">
                      <div className="flex justify-between items-start">
                        <p className={`text-base leading-tight pr-4 ${n.is_read ? 'text-slate-600 font-medium' : 'text-slate-900 font-bold'}`}>
                          {config.message(n.data)}
                        </p>
                        {!n.is_read && (
                          <div className="w-2.5 h-2.5 bg-yellow-400 rounded-full mt-1.5 shrink-0 shadow-lg shadow-yellow-100"></div>
                        )}
                      </div>

                      <div className="flex flex-wrap gap-x-4 gap-y-1 mt-2">
                        {n.data?.city && (
                          <span className="text-[10px] font-black text-slate-400 uppercase tracking-widest flex items-center gap-1">
                             <MapPin className="w-3 h-3 text-red-400" /> {n.data.city}
                          </span>
                        )}
                        <span className="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] flex items-center gap-1">
                           <Clock className="w-3 h-3" /> {new Date(n.created_at).toLocaleString()}
                        </span>
                      </div>
                      
                      {n.data?.comment && (
                        <p className="text-sm text-slate-500 italic bg-slate-50/50 p-3 rounded-xl mt-3 border border-slate-100 line-clamp-2">
                          "{n.data.comment}"
                        </p>
                      )}

                      <div className="mt-4 flex flex-wrap items-center justify-end gap-4 pt-4 border-t border-slate-50">
                        <div className="flex items-center gap-3">
                          {!n.is_read && (
                            <button 
                              onClick={() => readMutation.mutate(n.id)}
                              disabled={readMutation.isPending}
                              className="flex items-center gap-1.5 text-[10px] font-black text-amber-600 hover:text-amber-700 transition-colors uppercase tracking-widest disabled:opacity-50"
                            >
                              {readMutation.isPending && readMutation.variables === n.id ? (
                                <Loader2 className="w-3.5 h-3.5 animate-spin" />
                              ) : (
                                <Check className="w-3.5 h-3.5" />
                              )}
                              Прочитать
                            </button>
                          )}
                          
                          {link && (
                            <Link 
                              to={link}
                              onClick={() => !n.is_read && readMutation.mutate(n.id)}
                              className="flex items-center gap-1 px-3 py-1.5 bg-slate-900 text-white rounded-xl text-[10px] font-black uppercase tracking-widest hover:bg-yellow-400 transition-all shadow-sm"
                            >
                              Подробнее <ChevronRight className="w-3.5 h-3.5" />
                            </Link>
                          )}
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              );
            })}

            {hasNextPage && (
              <div className="flex justify-center pt-6">
                <button
                  onClick={() => fetchNextPage()}
                  disabled={isFetchingNextPage}
                  className="px-8 py-3 bg-white border border-slate-200 text-slate-600 rounded-2xl font-black text-xs uppercase tracking-widest hover:border-yellow-400 hover:text-amber-600 transition-all shadow-xl shadow-slate-100/50 disabled:opacity-50"
                >
                  {isFetchingNextPage ? 'Загрузка...' : 'Показать ещё'}
                </button>
              </div>
            )}
          </div>
        )}
      </div>
    </Layout>
  );
};
