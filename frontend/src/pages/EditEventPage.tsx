import React, { useState, useEffect } from 'react';
import { useNavigate, useParams, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { Layout } from '../components/Layout';
import api from '../api/client';
import { Calendar, MapPin, Users, Tag, Clock, Type, AlignLeft, ChevronLeft } from 'lucide-react';

export const EditEventPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    event_date: '',
    start_time: '',
    end_time_approx: '',
    city: '',
    required_participants: 5,
    tags: ''
  });

  const { data: event, isLoading: eventLoading } = useQuery({
    queryKey: ['event', id],
    queryFn: async () => {
      const response = await api.get(`/event/${id}`);
      return response.data;
    }
  });

  useEffect(() => {
    if (event) {
      setFormData({
        title: event.title || '',
        description: event.description || '',
        event_date: event.event_date || '',
        start_time: event.start_time ? event.start_time.substring(0, 5) : '',
        end_time_approx: event.end_time_approx ? event.end_time_approx.substring(0, 5) : '',
        city: event.city || '',
        required_participants: event.required_participants || 5,
        tags: event.tags ? event.tags.join(', ') : '',
        visibility: event.visibility || 'PUBLIC'
      });
    }
  }, [event]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const payload = {
        title: formData.title,
        description: formData.description,
        city: formData.city,
        event_date: formData.event_date,
        start_time: formData.start_time,
        end_time_approx: formData.end_time_approx || null,
        required_participants: Number(formData.required_participants),
        visibility: 'PUBLIC',
        tags: formData.tags ? formData.tags.split(',').map(t => t.trim()).filter(t => t !== '') : []
      };
      
      await api.patch(`/event/${id}`, payload);
      navigate(`/events/${id}`);
    } catch (err: any) {
      const errorMsg = err.response?.data?.errors 
        ? Object.entries(err.response.data.errors).map(([k, v]) => `${k}: ${v}`).join('; ')
        : err.response?.data?.message || 'Ошибка при обновлении события';
      setError(errorMsg);
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  if (eventLoading) return <Layout><div className="animate-pulse h-96 bg-white rounded-[2.5rem]"></div></Layout>;
  if (!event) return <Layout><div className="text-center p-12">Событие не найдено</div></Layout>;

  return (
    <Layout>
      <div className="max-w-2xl mx-auto">
        <Link to={`/events/${id}`} className="flex items-center gap-1.5 text-slate-400 hover:text-blue-600 mb-6 font-bold transition-all group">
          <ChevronLeft className="w-5 h-5 transition-transform group-hover:-translate-x-1" /> Назад к событию
        </Link>

        <h1 className="text-3xl font-black text-slate-900 mb-8 tracking-tight">Редактировать событие</h1>
        
        <form onSubmit={handleSubmit} className="space-y-6 bg-white p-8 rounded-[2.5rem] shadow-xl shadow-slate-100 border border-slate-100">
          {error && (
            <div className="p-4 bg-red-50 border-l-4 border-red-500 text-red-700 text-sm font-bold rounded-r-xl">
              {error}
            </div>
          )}
          
          <div className="space-y-4">
            <div className="relative">
              <Type className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
              <input
                type="text"
                name="title"
                value={formData.title}
                placeholder="Название мероприятия"
                required
                className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-blue-500 font-bold"
                onChange={handleChange}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="relative">
                <Calendar className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
                <input
                  type="date"
                  name="event_date"
                  value={formData.event_date}
                  required
                  className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-blue-500 font-bold"
                  onChange={handleChange}
                />
              </div>
              <div className="relative">
                <MapPin className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
                <input
                  type="text"
                  name="city"
                  value={formData.city}
                  placeholder="Город"
                  required
                  className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-blue-500 font-bold"
                  onChange={handleChange}
                />
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="relative">
                <Clock className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
                <div className="flex items-center">
                   <span className="absolute left-12 text-[10px] uppercase font-black text-slate-400 mt-[-18px]">Начало</span>
                   <input
                    type="time"
                    name="start_time"
                    value={formData.start_time}
                    required
                    className="w-full pl-12 pr-4 pt-6 pb-2 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-blue-500 font-bold"
                    onChange={handleChange}
                  />
                </div>
              </div>
              <div className="relative">
                <Clock className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
                <div className="flex items-center">
                   <span className="absolute left-12 text-[10px] uppercase font-black text-slate-400 mt-[-18px]">Конец (примерно)</span>
                   <input
                    type="time"
                    name="end_time_approx"
                    value={formData.end_time_approx}
                    required
                    className="w-full pl-12 pr-4 pt-6 pb-2 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-blue-500 font-bold"
                    onChange={handleChange}
                  />
                </div>
              </div>
            </div>

            <div className="relative">
              <AlignLeft className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
              <textarea
                name="description"
                value={formData.description}
                placeholder="Описание мероприятия"
                className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-blue-500 font-medium min-h-[120px] resize-none"
                onChange={handleChange}
              />
            </div>

            <div className="bg-slate-50 p-4 rounded-2xl border border-slate-100 space-y-3">
               <label className="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-1 block">Режим приёма заявок</label>
               <div className="flex gap-2">
                  <button 
                     type="button"
                     onClick={() => setFormData({...formData, visibility: 'PUBLIC'})}
                     className={`flex-1 py-3 rounded-xl text-xs font-black uppercase tracking-wider transition-all border ${
                        formData.visibility === 'PUBLIC' ? 'bg-blue-600 text-white border-blue-600 shadow-lg shadow-blue-200' : 'bg-white text-slate-500 border-slate-200 hover:border-blue-300 hover:bg-blue-50'
                     }`}
                  >
                     Открытое
                  </button>
                  <button 
                     type="button"
                     onClick={() => setFormData({...formData, visibility: 'LINK_ONLY'})}
                     className={`flex-1 py-3 rounded-xl text-xs font-black uppercase tracking-wider transition-all border ${
                        formData.visibility === 'LINK_ONLY' ? 'bg-indigo-600 text-white border-indigo-600 shadow-lg shadow-indigo-200' : 'bg-white text-slate-500 border-slate-200 hover:border-indigo-300 hover:bg-indigo-50'
                     }`}
                  >
                     По ссылке
                  </button>
               </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="relative">
                <Users className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
                <div className="flex items-center">
                   <span className="absolute left-12 text-[10px] uppercase font-black text-slate-400 mt-[-18px]">Участников</span>
                   <input
                    type="number"
                    name="required_participants"
                    value={formData.required_participants}
                    required
                    min="1"
                    className="w-full pl-12 pr-4 pt-6 pb-2 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-blue-500 font-bold"
                    onChange={handleChange}
                  />
                </div>
              </div>
              <div className="relative">
                <Tag className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
                <div className="flex items-center">
                   <span className="absolute left-12 text-[10px] uppercase font-black text-slate-400 mt-[-18px]">теги, через запятую</span>
                   <input
                    type="text"
                    name="tags"
                    value={formData.tags}
                    placeholder="футбол, весело"
                    className="w-full pl-12 pr-4 pt-6 pb-2 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-blue-500 font-bold"
                    onChange={handleChange}
                  />
                </div>
              </div>
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full py-4 bg-blue-600 text-white rounded-2xl font-black text-lg hover:bg-blue-700 transition-all shadow-xl shadow-blue-100 disabled:opacity-50 disabled:shadow-none"
          >
            {loading ? 'Сохраняем...' : 'Сохранить изменения'}
          </button>
        </form>
      </div>
    </Layout>
  );
};
