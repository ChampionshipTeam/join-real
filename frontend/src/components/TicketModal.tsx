import React, { useState, useEffect } from 'react';
import { QRCodeSVG } from 'qrcode.react';
import api from '../api/client';
import { X, Loader2, AlertCircle, Clock } from 'lucide-react';

interface TicketModalProps {
  applicationId: number;
  onClose: () => void;
}

export const TicketModal: React.FC<TicketModalProps> = ({ applicationId, onClose }) => {
  const [token, setToken] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchTicket = async () => {
      try {
        setLoading(true);
        const response = await api.post(`/application/${applicationId}/ticket`);
        setToken(response.data.token);
        setError(null);
      } catch (err: any) {
        setError(err.response?.data?.message || 'Не удалось получить билет');
      } finally {
        setLoading(false);
      }
    };

    fetchTicket();
  }, [applicationId]);

  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-2xl p-6 max-w-sm w-full relative shadow-xl">
        <button 
          onClick={onClose}
          className="absolute right-4 top-4 p-1 rounded-full hover:bg-gray-100 transition-colors"
        >
          <X className="w-6 h-6 text-gray-500" />
        </button>

        <h3 className="text-xl font-bold text-gray-900 mb-2">Ваш билет</h3>
        <p className="text-sm text-gray-500 mb-6 flex items-center gap-1">
          <Clock className="w-4 h-4" /> Билет действителен в течение 15 минут
        </p>

        <div className="flex flex-col items-center justify-center bg-gray-50 rounded-xl p-8 min-h-[250px]">
          {loading ? (
            <Loader2 className="w-10 h-10 text-indigo-600 animate-spin" />
          ) : error ? (
            <div className="text-center">
              <AlertCircle className="w-10 h-10 text-red-500 mx-auto mb-2" />
              <p className="text-red-600 text-sm font-medium">{error}</p>
              <button 
                onClick={onClose}
                className="mt-4 text-indigo-600 font-semibold hover:underline"
              >
                Закрыть
              </button>
            </div>
          ) : token ? (
            <div className="bg-white p-4 rounded-[2rem] shadow-inner border border-gray-100">
              <QRCodeSVG 
                value={token} 
                size={256}
                level="L"
                includeMargin={false}
              />
            </div>
          ) : null}
        </div>

        {!loading && !error && (
          <p className="mt-6 text-center text-xs text-gray-400">
            Предъявите этот QR-код организатору на входе
          </p>
        )}
      </div>
    </div>
  );
};
