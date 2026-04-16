import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import api from '../api/client';
import { Layout } from '../components/Layout';
import { Avatar } from '../components/Avatar';
import { Filter, Calendar, MapPin, Search, Users, Clock } from 'lucide-react';
import { Link } from 'react-router-dom';

interface Event {
  id: string;
  title: string;
  city: string;
  event_date: string;
  start_time: string;
  required_participants: number;
  owner_id: string;
}

export const FeedPage = () => {
  const [filters, setFilters] = useState({
    city: '',
    tags: '',
    eventDateFrom: '',
    eventDateTo: ''
  });

  const { data, isLoading, error } = useQuery<{events: Event[]}>({
    queryKey: ['events', filters],
    queryFn: async () => {
      const params = new URLSearchParams();
      if (filters.city) params.append('city', filters.city);
      if (filters.tags) params.append('tags', filters.tags);
      if (filters.eventDateFrom) params.append('eventDateFrom', filters.eventDateFrom);
      if (filters.eventDateTo) params.append('eventDateTo', filters.eventDateTo);
      
      const response = await api.get(`/event`, { params });
      return response.data;
    }
  });

  const events = data?.events || [];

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
            </div>
          </div>
        </aside>

        <div className="flex-1 space-y-4">
          <div className="flex items-center justify-between">
            <h1 className="text-2xl font-black text-slate-900 tracking-tight">Лента мероприятий</h1>
            <span className="text-xs font-bold text-slate-400 uppercase tracking-widest bg-slate-100 px-3 py-1 rounded-full">
              Найдено: {events.length}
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
               <p className="text-red-500 text-sm mt-1 font-medium">Сервис событий пока недоступен</p>
            </div>
          ) : events.length === 0 ? (
            <div className="p-12 text-center bg-white rounded-[2rem] border-2 border-dashed border-slate-200">
               <div className="w-16 h-16 bg-slate-50 rounded-full flex items-center justify-center mx-auto mb-4">
                  <Search className="w-8 h-8 text-slate-300" />
               </div>
               <h3 className="text-xl font-bold text-slate-900">Мероприятий нет</h3>
               <p className="text-slate-500 text-sm mt-1 font-medium">Попробуйте изменить фильтры или заходите позже</p>
            </div>
          ) : (
            <div className="grid gap-4">
              {events.map((event) => (
                <Link 
                  key={event.id} 
                  to={`/events/${event.id}`}
                  className="bg-white p-6 rounded-3xl shadow-xl shadow-slate-100/50 border border-slate-100 hover:border-blue-300 hover:shadow-blue-100 transition-all group flex items-center gap-6"
                >
                  <Avatar 
                    userId={event.owner_id} 
                    size="md" 
                    className="shadow-lg shadow-blue-100 group-hover:scale-110 transition-transform" 
                  />
                  
                  <div className="flex-1 min-w-0">
                    <div className="flex justify-between items-start mb-2">
                      <h3 className="text-xl font-black text-slate-900 group-hover:text-blue-600 transition-colors tracking-tight truncate pr-4">
                        {event.title}
                      </h3>
                      <div className="flex items-center gap-1.5 px-3 py-1 bg-blue-50 text-blue-600 rounded-full text-[10px] font-black uppercase tracking-wider shrink-0">
                        <Users className="w-3 h-3" /> {event.required_participants}
                      </div>
                    </div>
                    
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
                  </div>
                </Link>
              ))}
            </div>
          )}
        </div>
      </div>
    </Layout>
  );
};
