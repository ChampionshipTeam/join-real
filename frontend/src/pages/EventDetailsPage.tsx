import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Layout } from '../components/Layout';
import api from '../api/client';
import { Calendar, MapPin, Users, ChevronLeft, MessageSquare, CheckCircle, Clock } from 'lucide-react';

interface Application {
  id: string;
  event_id: string;
  applicant_id: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  comment?: string;
  username?: string; // May need to fetch user separately if not in DTO
}

export const EventDetailsPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [comment, setComment] = useState('');

  const { data: currentUser } = useQuery({
    queryKey: ['me'],
    queryFn: async () => {
      const response = await api.get('/user/me');
      return response.data;
    }
  });

  const { data: event, isLoading } = useQuery({
    queryKey: ['event', id],
    queryFn: async () => {
      const response = await api.get(`/event/${id}`);
      return response.data;
    }
  });

  const isCreator = currentUser?.id === event?.owner_id;

  const { data: applicationsData } = useQuery<{applications: Application[]}>({
    queryKey: ['event-applications', id],
    queryFn: async () => {
      const response = await api.get(`/application/event/${id}`);
      return response.data;
    },
    enabled: !!event
  });

  const applications = applicationsData?.applications || [];
  const myApplication = applications.find(a => a.applicant_id === currentUser?.id);
  const [submitError, setSubmitError] = useState('');

  const joinMutation = useMutation({
    mutationFn: (comment: string) => api.post(`/application/submit/${id}`, { comment }),
    onSuccess: () => {
      setSubmitError('');
      queryClient.invalidateQueries({ queryKey: ['event-applications', id] });
    },
    onError: (err: any) => {
      setSubmitError(err.response?.data?.message || 'Не удалось отправить заявку. Возможно, вы уже подавали её.');
    }
  });

  const handleApprove = useMutation({
    mutationFn: (appId: string) => api.post(`/application/${appId}/approve`),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['event-applications', id] })
  });

  const handleReject = useMutation({
    mutationFn: (appId: string) => api.post(`/application/${appId}/reject`),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['event-applications', id] })
  });

  if (isLoading) return <Layout><div className="animate-pulse h-96 bg-white rounded-2xl"></div></Layout>;

  return (
    <Layout>
      <button onClick={() => navigate(-1)} className="flex items-center gap-1 text-slate-500 hover:text-blue-600 mb-6">
        <ChevronLeft className="w-5 h-5" /> Назад к ленте
      </button>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 space-y-6">
          <div className="bg-white p-8 rounded-2xl shadow-sm border border-slate-100">
            <h1 className="text-3xl font-bold text-slate-900 mb-4">{event.title}</h1>
            <div className="flex flex-wrap gap-4 mb-8 text-slate-600">
              <div className="flex items-center gap-2 bg-slate-50 px-4 py-2 rounded-xl">
                <Calendar className="w-5 h-5 text-blue-500" />
                <span>{event.event_date} в {event.start_time}</span>
              </div>
              <div className="flex items-center gap-2 bg-slate-50 px-4 py-2 rounded-xl">
                <MapPin className="w-5 h-5 text-red-500" />
                <span>{event.city}</span>
              </div>
              <div className="flex items-center gap-2 bg-slate-50 px-4 py-2 rounded-xl">
                <Users className="w-5 h-5 text-green-500" />
                <span>Нужно: {event.required_participants}</span>
              </div>
            </div>
            <p className="text-slate-700 leading-relaxed whitespace-pre-wrap">{event.description}</p>
          </div>

          {!isCreator && (
            <div className="bg-white p-8 rounded-2xl shadow-sm border border-slate-100">
              {myApplication ? (
                <div className={`p-6 rounded-xl border flex items-center gap-4 ${
                  myApplication.status === 'APPROVED' ? 'bg-green-50 border-green-200 text-green-800' :
                  myApplication.status === 'REJECTED' ? 'bg-red-50 border-red-200 text-red-800' : 'bg-blue-50 border-blue-200'
                }`}>
                  <Clock className="w-8 h-8" />
                  <div>
                    <h3 className="font-bold">Статус заявки: {myApplication.status}</h3>
                  </div>
                </div>
              ) : (
                <div>
                  <h3 className="text-xl font-bold mb-4">Присоединиться</h3>
                  
                  {submitError && (
                    <div className="mb-4 p-3 bg-red-50 border-l-4 border-red-500 text-red-700 text-sm font-bold rounded-r-lg">
                      {submitError}
                    </div>
                  )}

                  <textarea
                    className="w-full p-4 border border-slate-200 rounded-xl mb-4 outline-none focus:ring-2 focus:ring-blue-500"
                    placeholder="Ваш комментарий..."
                    rows={3}
                    value={comment}
                    onChange={(e) => setComment(e.target.value)}
                  />
                  <button 
                    onClick={() => joinMutation.mutate(comment)}
                    disabled={joinMutation.isPending}
                    className="w-full btn-primary py-4 font-bold"
                  >
                    Подать заявку
                  </button>
                </div>
              )}
            </div>
          )}
        </div>

        <div className="space-y-6">
           {isCreator && (
              <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-100">
                <h3 className="font-bold text-slate-900 mb-4">Управление заявками</h3>
                {applications.length === 0 ? (
                  <p className="text-sm text-slate-500">Заявок пока нет</p>
                ) : (
                  <div className="space-y-4">
                    {applications.map((req) => (
                      <div key={req.id} className="p-4 bg-slate-50 rounded-xl border border-slate-100">
                        <div className="font-bold text-sm mb-1">ID Пользователя: {req.applicant_id}</div>
                        <p className="text-xs text-slate-600 mb-3 italic">"{req.comment || '...'}"</p>
                        {req.status === 'PENDING' ? (
                          <div className="flex gap-2">
                            <button onClick={() => handleApprove.mutate(req.id)} className="flex-1 bg-green-600 text-white py-1.5 rounded-lg text-xs font-bold">Принять</button>
                            <button onClick={() => handleReject.mutate(req.id)} className="flex-1 border border-red-200 text-red-600 py-1.5 rounded-lg text-xs font-bold">Отказать</button>
                          </div>
                        ) : (
                          <div className="text-xs font-bold text-center py-1 rounded-lg bg-slate-200">{req.status}</div>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </div>
           )}
        </div>
      </div>
    </Layout>
  );
};
