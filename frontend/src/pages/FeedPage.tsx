import React, { useState, useEffect } from 'react';
import { useQuery, useInfiniteQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../api/client';
import { Layout } from '../components/Layout';
import { Avatar } from '../components/Avatar';
import { Filter, Calendar, MapPin, Search, Users, Clock, Star } from 'lucide-react';
import { Link } from 'react-router-dom';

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

// Вспомогательный компонент для загрузки никнейма пользователя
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

export const FeedPage = () => {
  const queryClient = useQueryClient();
  const [filters, setFilters] = useState({
    city: '',
    tags: '',
    eventDateFrom: '',
    eventDateTo: ''
  });

  const [viewMode, setViewMode] = useState<'all' | 'exclude-mine' | 'subscriptions'>('all');

  const { data: me } = useQuery({
    queryKey: ['me'],
    queryFn: async () => {
      const response = await api.get('/user/me');
      return response.data;
    }
  });

  const PAGE_SIZE = 10;

  const { 
    data, 
    isLoading, 
    error, 
    fetchNextPage, 
    hasNextPage, 
    isFetchingNextPage 
  } = useInfiniteQuery({
    queryKey: ['events', filters],
    initialPageParam: undefined as string | undefined,
    queryFn: async ({ pageParam }) => {
      const params = new URLSearchParams();
      if (filters.city) params.append('city', filters.city);
      if (filters.tags) params.append('tags', filters.tags);
      if (filters.eventDateFrom) params.append('eventDateFrom', filters.eventDateFrom);
      if (filters.eventDateTo) params.append('eventDateTo', filters.eventDateTo);
      if (pageParam) params.append('start', pageParam);
      params.append('count', PAGE_SIZE.toString());
      
      const response = await api.get(`/event`, { params });
      return response.data as { events: Event[] };
    },
    getNextPageParam: (lastPage) => {
      if (lastPage.events.length < PAGE_SIZE) return undefined;
      return lastPage.events[lastPage.events.length - 1].id;
    }
  });

  const events = data?.pages.flatMap(page => page.events) || [];

  const filteredEvents = events.filter(event => {
    const isOwn = me && String(event.owner_id) === String(me.id);
    const isSubscribed = event.is_subscribed_to_owner;
    
    if (viewMode === 'exclude-mine') return !isOwn;
    if (viewMode === 'subscriptions') return isSubscribed;
    return true;
  });

  const [isSearchingMore, setIsSearchingMore] = useState(false);
  const [targetCount, setTargetCount] = useState(0);

  // Автодогрузка, если список пуст после применения фильтра или при нажатии "Загрузить ещё"
  useEffect(() => {
    const needsMore = viewMode !== 'all' && (filteredEvents.length === 0 || (isSearchingMore && filteredEvents.length < targetCount));
    
    if (needsMore && hasNextPage && !isFetchingNextPage && !isLoading) {
      fetchNextPage();
    } else if (isSearchingMore && (filteredEvents.length >= targetCount || !hasNextPage)) {
      setIsSearchingMore(false);
    }
  }, [filteredEvents.length, hasNextPage, isFetchingNextPage, viewMode, isLoading, isSearchingMore, targetCount, fetchNextPage]);

  const handleLoadMore = () => {
    setTargetCount(filteredEvents.length + 1);
    setIsSearchingMore(true);
    fetchNextPage();
  };

  const favoriteMutation = useMutation({
    mutationFn: async ({ eventId, isFavourite }: { eventId: string, isFavourite: boolean }) => {
      if (isFavourite) {
        return api.delete(`/favorites/${eventId}`);
      } else {
        return api.post(`/favorites/${eventId}`);
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['events'] });
    }
  });

  const isEventPast = (dateStr: string, timeStr: string) => {
    if (!dateStr || !timeStr) return false;
    const eventDateTime = new Date(`${dateStr}T${timeStr}`);
    return eventDateTime < new Date();
  };

  return (
    <Layout>
      <div className="flex flex-col md:flex-row gap-6">
        <aside className="w-full md:w-64 space-y-6">
          <div className="bg-white p-6 rounded-3xl shadow-xl shadow-slate-100 border border-slate-100">
            <h2 className="text-lg font-bold text-slate-900 flex items-center gap-2 mb-4">
              <Filter className="w-5 h-5 text-blue-600" /> Фильтры
            </h2>
            <div className="space-y-4">
              <input
                type="text"
                className="w-full px-4 py-2 bg-slate-50 border border-slate-100 rounded-xl text-sm outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="Город"
                value={filters.city}
                onChange={(e) => setFilters({...filters, city: e.target.value})}
              />
              <input
                type="text"
                className="w-full px-4 py-2 bg-slate-50 border border-slate-100 rounded-xl text-sm outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="Теги (через запятую)"
                value={filters.tags}
                onChange={(e) => setFilters({...filters, tags: e.target.value})}
              />
              <div>
                <label className="text-[10px] font-black text-slate-400 uppercase ml-1">Дата (от)</label>
                <input
                  type="date"
                  className="w-full px-4 py-2 bg-slate-50 border border-slate-100 rounded-xl text-sm outline-none focus:ring-2 focus:ring-blue-500 mb-3"
                  value={filters.eventDateFrom}
                  onChange={(e) => setFilters({...filters, eventDateFrom: e.target.value})}
                />
                <label className="text-[10px] font-black text-slate-400 uppercase ml-1">Дата (до)</label>
                <input
                  type="date"
                  className="w-full px-4 py-2 bg-slate-50 border border-slate-100 rounded-xl text-sm outline-none focus:ring-2 focus:ring-blue-500"
                  value={filters.eventDateTo}
                  onChange={(e) => setFilters({...filters, eventDateTo: e.target.value})}
                />
              </div>

              <div className="pt-2 border-t border-slate-50">
                <label className="text-[10px] font-black text-slate-400 uppercase ml-1 mb-2 block">Показывать</label>
                <div className="space-y-1">
                  <button
                    onClick={() => setViewMode('all')}
                    className={`w-full text-left px-3 py-2 rounded-xl text-xs font-bold transition-all ${viewMode === 'all' ? 'bg-blue-600 text-white shadow-lg shadow-blue-200' : 'text-slate-600 hover:bg-slate-50'}`}
                  >
                    Все мероприятия
                  </button>
                  <button
                    onClick={() => setViewMode('exclude-mine')}
                    className={`w-full text-left px-3 py-2 rounded-xl text-xs font-bold transition-all ${viewMode === 'exclude-mine' ? 'bg-blue-600 text-white shadow-lg shadow-blue-200' : 'text-slate-600 hover:bg-slate-50'}`}
                  >
                    Без моих
                  </button>
                  <button
                    onClick={() => setViewMode('subscriptions')}
                    className={`w-full text-left px-3 py-2 rounded-xl text-xs font-bold transition-all ${viewMode === 'subscriptions' ? 'bg-blue-600 text-white shadow-lg shadow-blue-200' : 'text-slate-600 hover:bg-slate-50'}`}
                  >
                    Только подписки
                  </button>
                </div>
              </div>
            </div>
          </div>
        </aside>

        <div className="flex-1 space-y-4">
          <div className="flex items-center justify-between">
            <h1 className="text-2xl font-black text-slate-900 tracking-tight">Лента мероприятий</h1>
            <span className="text-xs font-bold text-slate-400 uppercase tracking-widest bg-slate-100 px-3 py-1 rounded-full">
              Найдено: {filteredEvents.length}
            </span>
          </div>

          {(isLoading && filteredEvents.length === 0) ? (
            <div className="animate-pulse space-y-4">
              <div className="h-32 bg-white rounded-3xl border border-slate-100"></div>
              <div className="h-32 bg-white rounded-3xl border border-slate-100"></div>
            </div>
          ) : error ? (
            <div className="p-12 text-center bg-red-50 rounded-[2rem] border border-red-100">
               <h3 className="text-lg font-bold text-red-600">Ошибка загрузки</h3>
               <p className="text-red-500 text-sm mt-1 font-medium">Сервис событий пока недоступен</p>
            </div>
          ) : (filteredEvents.length === 0 && !hasNextPage) ? (
            <div className="p-12 text-center bg-white rounded-[2rem] border-2 border-dashed border-slate-200">
               <div className="w-16 h-16 bg-slate-50 rounded-full flex items-center justify-center mx-auto mb-4">
                  <Search className="w-8 h-8 text-slate-300" />
               </div>
               <h3 className="text-xl font-bold text-slate-900">Мероприятий нет</h3>
               <p className="text-slate-500 text-sm mt-1 font-medium">Попробуйте изменить фильтры или заходите позже</p>
            </div>
          ) : (
            <>
              <div className="grid gap-4">
                {filteredEvents.map((event) => {
                  const isOwnEvent = me && String(event.owner_id) === String(me.id);
                  const isSubscribed = event.is_subscribed_to_owner;
                  const isPast = isEventPast(event.event_date, event.start_time);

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

              {(hasNextPage || isFetchingNextPage) && (
                <div className="flex justify-center pt-8 pb-12">
                  <button
                    onClick={handleLoadMore}
                    disabled={isFetchingNextPage}
                    className="px-8 py-4 bg-white border border-slate-200 text-slate-600 rounded-2xl font-black text-xs uppercase tracking-widest hover:border-blue-500 hover:text-blue-600 transition-all shadow-xl shadow-slate-100/50 disabled:opacity-50"
                  >
                    {isFetchingNextPage || isSearchingMore ? 'Загрузка...' : 'Загрузить ещё'}
                  </button>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </Layout>
  );
};
