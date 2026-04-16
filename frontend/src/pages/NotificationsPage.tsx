import { useState } from 'react';
import { Layout } from '../components/Layout';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../api/client';
import { Bell, Check, Inbox, Loader2, Filter } from 'lucide-react';

interface NotificationData {
  event_id?: string;
  event_name?: string;
  comment?: string;
}

interface Notification {
  id: number;
  notification_type: string;
  is_read: boolean;
  created_at: string;
  data: NotificationData;
}

const NOTIFICATION_MESSAGES: Record<string, (eventName: string) => string> = {
  APPROVED_APPLICATION: (name) => `Ваша заявка на мероприятие '${name}' одобрена!`,
  REJECTED_APPLICATION: (name) => `Ваша заявка на мероприятие '${name}' отклонена.`,
  PENDING_APPLICATION: (name) => `Ваша заявка на мероприятие '${name}' ожидает рассмотрения.`,
  OPEN_EVENT: (name) => `Мероприятие '${name}' теперь открыто для регистрации!`,
  CLOSED_EVENT: (name) => `Регистрация на мероприятие '${name}' закрыта.`,
  CANCELLED_EVENT: (name) => `Мероприятие '${name}' было отменено.`,
  SUSPENDED_EVENT: (name) => `Мероприятие '${name}' временно приостановлено.`,
};

export const NotificationsPage = () => {
  const queryClient = useQueryClient();
  const [showOnlyUnread, setShowOnlyUnread] = useState(false);
  
  const { data: notificationsData, isLoading } = useQuery<{notifications: Notification[]}>({
    queryKey: ['notifications', showOnlyUnread],
    queryFn: async () => {
      const response = await api.get('/notifications', {
        params: {
          unread: showOnlyUnread,
          count: 50 // Увеличим лимит до 50 для удобства
        }
      });
      return response.data;
    }
  });

  const readMutation = useMutation({
    mutationFn: (id: number) => api.post(`/notifications/${id}/read`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['notifications'] });
    }
  });

  const notifications = notificationsData?.notifications || [];
  // Фильтрация на фронте больше не нужна, так как бэк присылает уже отфильтрованные данные
  const filteredNotifications = notifications;

  const getNotificationMessage = (n: Notification) => {
    const eventName = n.data?.event_name || 'неизвестное мероприятие';
    const messageFn = NOTIFICATION_MESSAGES[n.notification_type];
    return messageFn ? messageFn(eventName) : 'Новое уведомление';
  };

  return (
    <Layout>
      <div className="max-w-2xl mx-auto">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between mb-8 gap-4">
          <h1 className="text-2xl font-black text-slate-900 tracking-tight flex items-center gap-3">
            <Bell className="w-6 h-6 text-blue-600" /> Уведомления
          </h1>
          
          <div className="flex items-center gap-2">
            <button
              onClick={() => setShowOnlyUnread(!showOnlyUnread)}
              className={`flex items-center gap-2 px-4 py-2 rounded-2xl text-xs font-bold uppercase tracking-widest transition-all ${
                showOnlyUnread 
                  ? 'bg-blue-600 text-white shadow-lg shadow-blue-200' 
                  : 'bg-white text-slate-500 border border-slate-200 hover:border-blue-200'
              }`}
            >
              <Filter className="w-3.5 h-3.5" />
              {showOnlyUnread ? 'Только новые' : 'Все'}
            </button>

            <span className="text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] bg-slate-100 px-3 py-2 rounded-xl">
              Найдено: {filteredNotifications.length}
            </span>
          </div>
        </div>

        {isLoading ? (
          <div className="animate-pulse space-y-4">
            <div className="h-24 bg-white rounded-3xl border border-slate-100 shadow-xl shadow-slate-100/50"></div>
            <div className="h-24 bg-white rounded-3xl border border-slate-100 shadow-xl shadow-slate-100/50"></div>
          </div>
        ) : filteredNotifications.length === 0 ? (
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
                className="mt-6 text-blue-600 font-bold text-sm hover:underline"
              >
                Показать все уведомления
              </button>
            )}
          </div>
        ) : (
          <div className="space-y-4">
            {filteredNotifications.map((n) => (
              <div 
                key={n.id} 
                className={`bg-white p-6 rounded-3xl shadow-xl shadow-slate-100/50 border transition-all ${
                  n.is_read 
                    ? 'border-slate-100 opacity-75' 
                    : 'border-blue-100 bg-gradient-to-r from-white to-blue-50/30'
                }`}
              >
                <div className="flex justify-between items-start gap-4">
                  <div className="space-y-1">
                    <p className={`text-base leading-tight ${n.is_read ? 'text-slate-600 font-medium' : 'text-slate-900 font-bold'}`}>
                      {getNotificationMessage(n)}
                    </p>
                    {n.data?.comment && (
                      <p className="text-sm text-slate-500 italic bg-slate-50 p-2 rounded-xl mt-2 border border-slate-100">
                        "{n.data.comment}"
                      </p>
                    )}
                  </div>
                  {!n.is_read && (
                    <div className="w-2.5 h-2.5 bg-blue-600 rounded-full mt-1.5 shrink-0 shadow-lg shadow-blue-200"></div>
                  )}
                </div>
                
                <div className="mt-4 flex justify-between items-center border-t border-slate-50 pt-4">
                  <div className="text-xs font-bold text-slate-400 uppercase tracking-widest flex items-center gap-2">
                    <span className="w-1 h-1 bg-slate-300 rounded-full"></span>
                    {new Date(n.created_at).toLocaleString()}
                  </div>
                  {!n.is_read && (
                    <button 
                      onClick={() => readMutation.mutate(n.id)}
                      disabled={readMutation.isPending}
                      className="flex items-center gap-1.5 text-xs font-black text-blue-600 hover:text-blue-700 transition-colors uppercase tracking-wider disabled:opacity-50"
                    >
                      {readMutation.isPending && readMutation.variables === n.id ? (
                        <Loader2 className="w-4 h-4 animate-spin" />
                      ) : (
                        <Check className="w-4 h-4" />
                      )}
                      Прочитать
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </Layout>
  );
};
