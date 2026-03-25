import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import api from '../api/client';
import { Layout } from '../components/Layout';
import { Filter, Calendar, MapPin, Tag, Search, Users } from 'lucide-react';
import { Link } from 'react-router-dom';

interface Event {
  id: string;
  title: string;
  city: string;
  event_date: string;
  start_time: string;
  required_participants: number;
  current_participants?: number; // Might not be in feed according to some docs, but we'll see
  owner_id: string;
}

export const FeedPage = () => {
  const [filters, setFilters] = useState({
    city: '',
    tags: '',
    start_after: '',
    starts_before: ''
  });

  const { data, isLoading, error } = useQuery<{events: Event[]}>({
    queryKey: ['events', filters],
    queryFn: async () => {
      const params = new URLSearchParams();
      if (filters.city) params.append('city', filters.city);
      if (filters.tags) params.append('tags', filters.tags);
      if (filters.start_after) params.append('start_after', filters.start_after);
      if (filters.starts_before) params.append('starts_before', filters.starts_before);
      
      const response = await api.get(`/event/`, { params });
      return response.data;
    }
  });

  const events = data?.events || [];

  return (
    <Layout>
      <div className="flex flex-col md:flex-row gap-6">
        <aside className="w-full md:w-64 space-y-6">
          <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-100">
            <h2 className="text-lg font-bold text-slate-900 flex items-center gap-2 mb-4">
              <Filter className="w-5 h-5 text-blue-600" /> Фильтры
            </h2>
            <div className="space-y-4">
              <input
                type="text"
                className="w-full px-4 py-2 border border-slate-200 rounded-lg text-sm"
                placeholder="Город"
                value={filters.city}
                onChange={(e) => setFilters({...filters, city: e.target.value})}
              />
              <input
                type="text"
                className="w-full px-4 py-2 border border-slate-200 rounded-lg text-sm"
                placeholder="Теги (через запятую)"
                value={filters.tags}
                onChange={(e) => setFilters({...filters, tags: e.target.value})}
              />
              <div>
                <label className="text-xs text-slate-500">После даты</label>
                <input
                  type="date"
                  className="w-full px-4 py-2 border border-slate-200 rounded-lg text-sm"
                  value={filters.start_after}
                  onChange={(e) => setFilters({...filters, start_after: e.target.value})}
                />
              </div>
            </div>
          </div>
        </aside>

        <div className="flex-1 space-y-4">
          <h1 className="text-2xl font-bold text-slate-900">Лента мероприятий</h1>

          {isLoading ? (
            <div className="animate-pulse space-y-4">
              <div className="h-32 bg-white rounded-xl"></div>
              <div className="h-32 bg-white rounded-xl"></div>
            </div>
          ) : events.length === 0 ? (
            <div className="p-12 text-center bg-white rounded-2xl border border-dashed border-slate-300">
               <h3 className="text-lg font-semibold text-slate-900">Мероприятий пока нет</h3>
            </div>
          ) : (
            <div className="grid gap-4">
              {events.map((event) => (
                <Link 
                  key={event.id} 
                  to={`/events/${event.id}`}
                  className="bg-white p-6 rounded-2xl shadow-sm border border-slate-100 hover:border-blue-300 transition-all"
                >
                  <div className="flex justify-between items-start mb-2">
                    <h3 className="text-xl font-bold text-slate-900">{event.title}</h3>
                    <div className="flex items-center gap-1 text-sm text-slate-600">
                      <Users className="w-4 h-4" /> Нужна компания: {event.required_participants}
                    </div>
                  </div>
                  <div className="flex flex-wrap gap-4 text-sm text-slate-500">
                    <div className="flex items-center gap-1">
                      <Calendar className="w-4 h-4 text-blue-500" /> {event.event_date} в {event.start_time}
                    </div>
                    <div className="flex items-center gap-1">
                      <MapPin className="w-4 h-4 text-red-500" /> {event.city}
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
