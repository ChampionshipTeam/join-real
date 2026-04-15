import { Layout } from '../components/Layout';
import { useQuery } from '@tanstack/react-query';
import api from '../api/client';
import { Bell, Check } from 'lucide-react';

export const NotificationsPage = () => {
  const { data: notificationsData, isLoading } = useQuery({
    queryKey: ['notifications'],
    queryFn: async () => {
      const response = await api.get('/notifications');
      return response.data;
    }
  });

  const notifications = notificationsData?.notifications || [];

  const getNotificationMessage = (n: any) => {
    const eventName = n.data?.event_name || 'неизвестное мероприятие';
    
    switch (n.notification_type) {
      case 'APPROVED_APPLICATION':
        return `Ваша заявка на мероприятие '${eventName}' одобрена!`;
      case 'REJECTED_APPLICATION':
        return `Ваша заявка на мероприятие '${eventName}' отклонена.`;
      case 'PENDING_APPLICATION':
        return `Ваша заявка на мероприятие '${eventName}' ожидает рассмотрения.`;
      case 'OPEN_EVENT':
        return `Мероприятие '${eventName}' теперь открыто для регистрации!`;
      case 'CLOSED_EVENT':
        return `Регистрация на мероприятие '${eventName}' закрыта.`;
      case 'CANCELLED_EVENT':
        return `Мероприятие '${eventName}' было отменено.`;
      case 'SUSPENDED_EVENT':
        return `Мероприятие '${eventName}' временно приостановлено.`;
      default:
        return 'Новое уведомление';
    }
  };

  return (
    <Layout>
      <div className="max-w-2xl mx-auto">
        <h1 className="text-3xl font-black text-slate-900 mb-8 flex items-center gap-3">
          <Bell className="w-8 h-8 text-blue-600" /> Уведомления
        </h1>

        {isLoading ? (
          <div className="animate-pulse space-y-4">
            <div className="h-20 bg-white rounded-2xl"></div>
            <div className="h-20 bg-white rounded-2xl"></div>
          </div>
        ) : notifications.length === 0 ? (
          <div className="bg-white p-12 rounded-3xl border border-dashed border-slate-200 text-center">
            <p className="text-slate-400 font-medium">У вас пока нет новых уведомлений</p>
          </div>
        ) : (
          <div className="space-y-4">
            {notifications.map((n: any) => (
              <div key={n.id} className={`p-5 rounded-2xl border transition-all ${n.is_read ? 'bg-white border-slate-100' : 'bg-blue-50 border-blue-100 shadow-sm'}`}>
                <div className="flex justify-between items-start gap-4">
                  <p className={`text-sm ${n.is_read ? 'text-slate-600' : 'text-slate-900 font-bold'}`}>{getNotificationMessage(n)}</p>
                  {!n.is_read && <div className="w-2 h-2 bg-blue-600 rounded-full mt-1.5 shrink-0"></div>}
                </div>
                <div className="mt-3 flex justify-between items-center text-[10px] text-slate-400 font-bold uppercase tracking-widest">
                  <span>{new Date(n.created_at).toLocaleString()}</span>
                  {!n.is_read && (
                    <button className="flex items-center gap-1 text-blue-600 hover:text-blue-700 transition-colors">
                      <Check className="w-3 h-3" /> Прочитать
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
