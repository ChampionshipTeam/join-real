import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Layout } from '../components/Layout';
import api from '../api/client';
import { Calendar, MapPin, Users, Tag, AlignLeft, Type, Clock } from 'lucide-react';

export const CreateEventPage = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    event_date: '',
    start_time: '',
    city: '',
    required_participants: 5,
    tags: ''
  });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const payload = {
        title: formData.title,
        description: formData.description,
        event_date: formData.event_date,
        start_time: formData.start_time,
        city: formData.city,
        required_participants: Number(formData.required_participants),
        tags: formData.tags.split(',').map(t => t.trim()).filter(t => t !== '')
      };
      
      await api.post('/event', payload);
      navigate('/');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Ошибка при создании события');
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  return (
    <Layout>
      <div className="max-w-2xl mx-auto">
        <h1 className="text-3xl font-black text-slate-900 mb-8 tracking-tight">Создать событие</h1>
        
        <form onSubmit={handleSubmit} className="space-y-6 bg-white p-8 rounded-3xl shadow-xl shadow-slate-100 border border-slate-100">
          {error && (
            <div className="p-4 bg-red-50 border-l-4 border-red-500 text-red-700 text-sm font-bold rounded-r-xl flex items-center gap-3">
              <span className="flex-1">{error}</span>
            </div>
          )}
          
          <input
            type="text"
            name="title"
            placeholder="Название"
            required
            className="w-full px-4 py-2 border border-slate-200 rounded-lg outline-none focus:ring-2 focus:ring-blue-500"
            onChange={handleChange}
          />
          <textarea
            name="description"
            placeholder="Описание"
            required
            rows={4}
            className="w-full px-4 py-2 border border-slate-200 rounded-lg outline-none focus:ring-2 focus:ring-blue-500 resize-none"
            onChange={handleChange}
          />
          <div className="grid grid-cols-2 gap-4">
            <input
              type="date"
              name="event_date"
              required
              className="w-full px-4 py-2 border border-slate-200 rounded-lg outline-none focus:ring-2 focus:ring-blue-500"
              onChange={handleChange}
            />
            <input
              type="time"
              name="start_time"
              required
              className="w-full px-4 py-2 border border-slate-200 rounded-lg outline-none focus:ring-2 focus:ring-blue-500"
              onChange={handleChange}
            />
          </div>
          <input
            type="text"
            name="city"
            placeholder="Город"
            required
            className="w-full px-4 py-2 border border-slate-200 rounded-lg outline-none focus:ring-2 focus:ring-blue-500"
            onChange={handleChange}
          />
          <input
            type="number"
            name="required_participants"
            placeholder="Кол-во участников"
            required
            className="w-full px-4 py-2 border border-slate-200 rounded-lg outline-none focus:ring-2 focus:ring-blue-500"
            onChange={handleChange}
          />
          <input
            type="text"
            name="tags"
            placeholder="Теги (через запятую)"
            className="w-full px-4 py-2 border border-slate-200 rounded-lg outline-none focus:ring-2 focus:ring-blue-500"
            onChange={handleChange}
          />
          <button
            type="submit"
            disabled={loading}
            className="w-full btn-primary py-3 font-semibold"
          >
            {loading ? 'Создание...' : 'Опубликовать'}
          </button>
        </form>
      </div>
    </Layout>
  );
};
