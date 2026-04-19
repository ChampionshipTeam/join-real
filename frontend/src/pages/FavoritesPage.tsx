import React from 'react';
import { useInfiniteQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../api/client';
import { Layout } from '../components/Layout';
import { Avatar } from '../components/Avatar';
import { Calendar, MapPin, Search, Users, Clock, Star, ChevronLeft } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';

interface Event {
  id: string;
  title: string;
  city: string;
  event_date: string;
  start_time: string;
  required_participants: number;
  owner_id: string;
  is_subscribed_to_owner: boolean;
  is_favourite: boolean;
  status: string;
}

const UserNickname = ({ userId, className }: { userId: string | number, className?: string }) => {
  const { data: user, isLoading } = useQuery({
    queryKey: ['user', userId],
    queryFn: async () => {
      const response = await api.get(`/user/${userId}`);
      return response.data;
    },
    staleTime: 5 * 60 * 1000,
  });

  if (isLoading) return <span className="animate-pulse bg-slate-200 h-3 w-20 rounded inline-block"></span>;
  return <span className={className}>{user?.nickname || `Организатор #${userId}`}</span>;
};

export const FavoritesPage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const PAGE_SIZE = 10;

  const { data: me } = useQuery({
    queryKey: ['me'],
    queryFn: async () => {
      const response = await api.get('/user/me');
      return response.data;
    }
  });

  const { 
    data, 
    isLoading, 
    error, 
    fetchNextPage, 
    hasNextPage, 
    isFetchingNextPage 
  } = useInfiniteQuery({
    queryKey: ['favorite-events'],
    initialPageParam: undefined as string | undefined,
    queryFn: async ({ pageParam }) => {
      const params = new URLSearchParams();
      if (pageParam) params.append('start', pageParam);
      params.append('count', PAGE_SIZE.toString());
      
      const response = await api.get(`/favorites`, { params });
      return response.data as { events: Event[] };
    },
    getNextPageParam: (lastPage) => {
      if (lastPage.events.length < PAGE_SIZE) return undefined;
      return lastPage.events[lastPage.events.length - 1].id;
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
      queryClient.invalidateQueries({ queryKey: ['favorite-events'] });
      queryClient.invalidateQueries({ queryKey: ['events'] });
    }
  });

  const events = data?.pages.flatMap(page => page.events) || [];

  const isEventPast = (dateStr: string, timeStr: string) => {
    if (!dateStr || !timeStr) return false;
    const eventDateTime = new Date(`${dateStr}T${timeStr}`);
    return eventDateTime < new Date();
  };

  return (
    <Layout>
      <div className="space-y-6">
        <button onClick={() => navigate(-1)} className="flex items-center gap-1.5 text-slate-400 hover:text-blue-600 mb-2 font-bold transition-all group">
          <ChevronLeft className="w-5 h-5 transition-transform group-hover:-translate-x-1" /> Назад
        </button>

        <div className="flex items-center justify-between">
          <h1 className="text-3xl font-black text-slate-900 tracking-tight flex items-center gap-3">
            <Star className="w-8 h-8 text-amber-500 fill-current" /> Избранное
          </h1>
          <span className="text-xs font-bold text-slate-400 uppercase tracking-widest bg-slate-100 px-3 py-1 rounded-full">
            Сохранено: {events.length}
          </span>
        </div>

        {isLoading ? (
          <div className="animate-pulse space-y-4">
            <div className="h-32 bg-white rounded-3xl border border-slate-100"></div>
            <div className="h-32 bg-white rounded-3xl border border-slate-100"></div>
          </div>
        ) : error ? (
          <div className="p-12 text-center bg-red-50 rounded-[2rem] border border-red-100">
             <h3 className="text-lg font-bold text-red-600">Ошибка загрузки</h3>
             <p className="text-red-500 text-sm mt-1 font-medium">Не удалось получить список избранного</p>
          </div>
        ) : events.length === 0 ? (
          <div className="p-12 text-center bg-white rounded-[2rem] border-2 border-dashed border-slate-200">
             <div className="w-16 h-16 bg-amber-50 rounded-full flex items-center justify-center mx-auto mb-4">
                <Star className="w-8 h-8 text-amber-300" />
             </div>
             <h3 className="text-xl font-bold text-slate-900">В избранном пока пусто</h3>
             <p className="text-slate-500 text-sm mt-1 font-medium">Добавляйте интересные мероприятия, чтобы не потерять их</p>
             <Link to="/" className="inline-block mt-6 px-6 py-3 bg-blue-600 text-white rounded-2xl font-bold hover:bg-blue-700 transition-all">
                Перейти в ленту
             </Link>
          </div>
        ) : (
          <>
            <div className="grid gap-4">
              {events.map((event) => {
                const isPast = isEventPast(event.event_date, event.start_time);
                const isOwnEvent = me && String(event.owner_id) === String(me.id);
                const isSubscribed = event.is_subscribed_to_owner;

                return (
                  <Link 
                    key={event.id} 
                    to={`/events/${event.id}`}
                    className={`p-6 rounded-3xl shadow-xl transition-all group flex flex-col gap-4 border ${
                      isPast 
                        ? 'bg-slate-50 border-slate-200 opacity-60 grayscale-[0.5] shadow-slate-100/30' 
                        : 'bg-white border-slate-100 hover:border-blue-300 hover:shadow-blue-100 shadow-slate-100/50'
                    }`}
                  >
                    <div className="flex justify-between items-start">
                      <div className="flex items-center gap-4">
                        <Avatar 
                          userId={event.owner_id} 
                          size="md" 
                          className="shadow-md shadow-blue-50 group-hover:scale-110 transition-transform" 
                        />
                        
                        <div className="flex flex-col">
                          <h3 className="text-lg font-black text-slate-900 group-hover:text-blue-600 transition-colors tracking-tight leading-none mb-2">
                            {event.title}
                          </h3>
                          <div className="flex flex-wrap items-center gap-2 text-[10px] font-black uppercase tracking-[0.1em]">
                            {event.status === 'OPEN' && <span className="px-2 py-0.5 bg-green-100 text-green-700 rounded-md">Открыто</span>}
                            {event.status === 'CLOSED' && <span className="px-2 py-0.5 bg-slate-200 text-slate-700 rounded-md">Закрыто</span>}
                            {event.status === 'CANCELLED' && <span className="px-2 py-0.5 bg-red-100 text-red-700 rounded-md">Отменено</span>}
                            {event.status === 'SUSPENDED' && <span className="px-2 py-0.5 bg-amber-100 text-amber-700 rounded-md">Приостановлено</span>}
                            
                            <span className="text-slate-400">
                              <UserNickname userId={event.owner_id} />
                            </span>
                            {isOwnEvent ? (
                              <span className="text-blue-600">
                                (Ваше мероприятие)
                              </span>
                            ) : isSubscribed && (
                              <span className="text-blue-600">
                                (Вы подписаны)
                              </span>
                            )}
                          </div>
                        </div>
                      </div>
                      <div className="flex items-center gap-1.5 px-3 py-1 bg-blue-50 text-blue-600 rounded-full text-[10px] font-black uppercase tracking-wider shrink-0">
                        <Users className="w-3 h-3" /> {event.required_participants}
                      </div>
                    </div>
                    
                    <div className="flex justify-between items-end pt-3 border-t border-slate-50">
                      <div className="flex flex-wrap gap-x-6 gap-y-2 text-xs font-bold text-slate-400 uppercase tracking-widest">
                        <div className="flex items-center gap-1.5">
                          <Calendar className="w-4 h-4 text-blue-500" /> {event.event_date}
                        </div>
                        <div className="flex items-center gap-1.5">
                          <Clock className="w-4 h-4 text-blue-500" /> {event.start_time}
                        </div>
                        <div className="flex items-center gap-1.5">
                          <MapPin className="w-4 h-4 text-red-500" /> {event.city}
                        </div>
                      </div>

                      {!isOwnEvent && (
                        <button
                          onClick={(e) => {
                            e.preventDefault();
                            e.stopPropagation();
                            favoriteMutation.mutate({ eventId: event.id, isFavourite: event.is_favourite });
                          }}
                          disabled={favoriteMutation.isPending}
                          className={`w-10 h-10 flex items-center justify-center rounded-2xl transition-all shadow-lg ${
                            event.is_favourite 
                              ? 'bg-amber-50 text-amber-500 shadow-amber-100' 
                              : 'bg-slate-50 text-slate-300 hover:text-amber-400 hover:bg-amber-50 shadow-slate-100'
                          }`}
                        >
                          <Star className={`w-5 h-5 ${event.is_favourite ? 'fill-current' : ''}`} />
                        </button>
                      )}
                    </div>
                  </Link>
                );
              })}
            </div>

            {hasNextPage && (
              <div className="flex justify-center pt-8 pb-12">
                <button
                  onClick={() => fetchNextPage()}
                  disabled={isFetchingNextPage}
                  className="px-8 py-4 bg-white border border-slate-200 text-slate-600 rounded-2xl font-black text-xs uppercase tracking-widest hover:border-blue-500 hover:text-blue-600 transition-all shadow-xl shadow-slate-100/50 disabled:opacity-50"
                >
                  {isFetchingNextPage ? 'Загрузка...' : 'Загрузить ещё'}
                </button>
              </div>
            )}
          </>
        )}
      </div>
    </Layout>
  );
};
