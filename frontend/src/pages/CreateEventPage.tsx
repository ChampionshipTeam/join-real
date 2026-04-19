import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Layout } from '../components/Layout';
import api from '../api/client';
import { Calendar, MapPin, Users, Tag, Clock, Eye, Type, AlignLeft } from 'lucide-react';

export const CreateEventPage = () => {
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

  const today = new Date().toISOString().split('T')[0];
  const twoYearsLater = new Date();
  twoYearsLater.setFullYear(twoYearsLater.getFullYear() + 2);
  const maxDate = twoYearsLater.toISOString().split('T')[0];

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    // Валидация времени
    if (formData.end_time_approx && formData.start_time) {
      if (formData.end_time_approx <= formData.start_time) {
        setError('Время окончания должно быть позже времени начала');
        setLoading(false);
        return;
      }
    }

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
        tags: formData.tags.split(',').map(t => t.trim()).filter(t => t !== '')
      };

      // Проверка длины тегов (бэкенд лимит 80)
      if (payload.tags.some(t => t.length > 80)) {
        setError('Один из тегов слишком длинный (максимум 80 символов)');
        setLoading(false);
        return;
      }
      
      await api.post('/event', payload);
      navigate('/');
    } catch (err: any) {
      const errorMsg = err.response?.data?.errors 
        ? Object.entries(err.response.data.errors).map(([k, v]) => `${k}: ${v}`).join('; ')
        : err.response?.data?.message || 'Ошибка при создании события';
      setError(errorMsg);
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    let value = e.target.value;
    
    // Фильтрация опасных символов для всех текстовых полей
    if (e.target.type === 'text' || e.target.tagName === 'TEXTAREA') {
      value = value.replace(/[<>{}\\\\|]/g, '');
    }
    
    setFormData({ ...formData, [e.target.name]: value });
  };

  return (
    <Layout>
      <div className="max-w-2xl mx-auto">
        <h1 className="text-3xl font-black text-slate-900 mb-8 tracking-tight">Создать событие</h1>
        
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
                placeholder="Название мероприятия"
                required
                maxLength={255}
                className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-yellow-400 font-bold"
                value={formData.title}
                onChange={handleChange}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="relative">
                <Calendar className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
                <input
                  type="date"
                  name="event_date"
                  required
                  min={today}
                  max={maxDate}
                  className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-yellow-400 font-bold"
                  value={formData.event_date}
                  onChange={handleChange}
                />
              </div>
              <div className="relative">
                <MapPin className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
                <input
                  type="text"
                  name="city"
                  placeholder="Город"
                  required
                  maxLength={120}
                  className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-yellow-400 font-bold"
                  value={formData.city}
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
                    required
                    className="w-full pl-12 pr-4 pt-6 pb-2 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-yellow-400 font-bold"
                    value={formData.start_time}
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
                    className="w-full pl-12 pr-4 pt-6 pb-2 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-yellow-400 font-bold"
                    value={formData.end_time_approx}
                    onChange={handleChange}
                  />
                </div>
              </div>
            </div>

            <div className="relative">
              <AlignLeft className="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
              <textarea
                name="description"
                placeholder="Описание мероприятия"
                maxLength={2000}
                className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-yellow-400 font-medium min-h-[120px] resize-none"
                value={formData.description}
                onChange={handleChange}
              />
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
                    max="1000000"
                    className="w-full pl-12 pr-4 pt-6 pb-2 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-yellow-400 font-bold"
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
                    placeholder="футбол, весело"
                    maxLength={500}
                    className="w-full pl-12 pr-4 pt-6 pb-2 bg-slate-50 border border-slate-100 rounded-2xl outline-none focus:ring-2 focus:ring-yellow-400 font-bold"
                    value={formData.tags}
                    onChange={handleChange}
                  />
                </div>
              </div>
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full py-4 bg-yellow-400 text-slate-900 rounded-2xl font-black text-lg hover:bg-yellow-500 transition-all shadow-xl shadow-yellow-100 disabled:opacity-50 disabled:shadow-none"
          >
            {loading ? 'Публикуем...' : 'Опубликовать событие'}
          </button>
        </form>
      </div>
    </Layout>
  );
};
