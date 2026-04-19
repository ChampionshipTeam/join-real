import React, { useState, useEffect, useRef } from 'react';
import { Html5QrcodeScanner } from 'html5-qrcode';
import api from '../api/client';
import { X, CheckCircle, AlertCircle, ShieldAlert, User, Loader2, Camera } from 'lucide-react';

interface ScannerModalProps {
  eventId: number;
  eventTitle: string;
  onClose: () => void;
}

interface VerificationResult {
  status: 'SUCCESS' | 'EXPIRED' | 'FORGED' | 'INVALID' | 'EVENT_MISMATCH';
  application_id?: number;
}

export const ScannerModal: React.FC<ScannerModalProps> = ({ eventId, eventTitle, onClose }) => {
  const [scanResult, setScanResult] = useState<VerificationResult | null>(null);
  const [nickname, setNickname] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [isCameraReady, setIsCameraReady] = useState(false);
  const [readerError, setReaderError] = useState<string | null>(null);
  const [scanning, setScanning] = useState(true);
  const scannerRef = useRef<Html5QrcodeScanner | null>(null);

  useEffect(() => {
    const timeoutId = setTimeout(() => {
      startScanner();
    }, 300);

    return () => {
      clearTimeout(timeoutId);
      if (scannerRef.current) {
        scannerRef.current.clear().catch(console.error);
      }
    };
  }, []);

  const startScanner = () => {
    try {
      scannerRef.current = new Html5QrcodeScanner(
        'reader',
        { 
          fps: 15, 
          qrbox: { width: 250, height: 250 },
          aspectRatio: 1.0
        },
        false
      );

      scannerRef.current.render(onScanSuccess, onScanFailure);
      setTimeout(() => setIsCameraReady(true), 1500);
    } catch (err) {
      setReaderError("Не удалось инициализировать сканер");
    }
  };

  const onScanSuccess = async (decodedText: string) => {
    if (!scanning) return;
    setScanning(false);
    if (scannerRef.current) {
      try { scannerRef.current.pause(); } catch (e) {}
    }

    setLoading(true);
    setReaderError(null);
    try {
      const response = await api.post(`/event/${eventId}/verify-ticket`, {
        token: decodedText
      });
      
      const result = response.data as VerificationResult;
      setScanResult(result);

      if (result.application_id) {
        // 1. Получаем заявку, чтобы узнать ID пользователя
        const appResponse = await api.get(`/application/${result.application_id}`);
        const userId = appResponse.data.user_id;
        
        // 2. Получаем никнейм пользователя
        if (userId) {
          const userResponse = await api.get(`/user/${userId}`);
          setNickname(userResponse.data.nickname);
        }
      }
    } catch (err: any) {
      setReaderError(err.response?.data?.message || 'Ошибка верификации');
      setScanResult({ status: 'INVALID' });
    } finally {
      setLoading(false);
    }
  };

  const onScanFailure = (error: any) => {
    if (typeof error === 'string') {
      if (error.includes('NotAllowedError')) setReaderError("Доступ к камере запрещен");
      if (error.includes('NotFoundError')) setReaderError("Камера не найдена");
    }
  };

  const resetScanner = () => {
    setScanResult(null);
    setNickname(null);
    setReaderError(null);
    setScanning(true);
    if (scannerRef.current) {
      try { scannerRef.current.resume(); } catch (e) {}
    }
  };

  return (
    <div className="fixed inset-0 bg-slate-900/90 flex items-center justify-center z-50 p-4 backdrop-blur-sm">
      <div className="bg-white rounded-[2.5rem] w-full max-w-lg relative shadow-2xl overflow-hidden border border-white/20">
        <button 
          onClick={onClose}
          className="absolute right-6 top-6 p-2 rounded-2xl bg-slate-100 text-slate-500 hover:bg-red-50 hover:text-red-500 transition-all z-20"
        >
          <X className="w-6 h-6" />
        </button>

        <div className="p-8 pb-4">
          <h3 className="text-3xl font-black text-slate-900 tracking-tight">Проверка билетов</h3>
          <p className="text-amber-600 font-bold text-sm uppercase tracking-wider mt-1 truncate pr-8">{eventTitle}</p>
        </div>

        {/* Сканер ВСЕГДА в DOM, но скрыт, когда есть результат */}
        <div className={`p-8 pt-4 ${scanResult ? 'hidden' : 'block'}`}>
          <div className="relative aspect-square overflow-hidden rounded-[2rem] bg-slate-950 shadow-inner group">
            <div id="reader" className="w-full h-full scale-110"></div>
            
            {!isCameraReady && !readerError && (
              <div className="absolute inset-0 flex flex-col items-center justify-center bg-slate-900 z-10">
                <div className="w-20 h-20 bg-yellow-500/10 rounded-full flex items-center justify-center mb-4 animate-pulse">
                  <Camera className="w-10 h-10 text-amber-600" />
                </div>
                <Loader2 className="w-8 h-8 text-white animate-spin mb-4" />
                <p className="text-white font-black text-sm uppercase tracking-tighter">Запуск камеры...</p>
              </div>
            )}

            {readerError && (
              <div className="absolute inset-0 flex flex-col items-center justify-center bg-red-900/95 z-10 p-8 text-center">
                <AlertCircle className="w-16 h-16 text-white mb-4" />
                <p className="text-white font-black text-lg mb-2">Ошибка</p>
                <p className="text-red-200 text-sm font-medium mb-6">{readerError}</p>
                <button onClick={() => window.location.reload()} className="px-6 py-3 bg-white text-red-600 rounded-2xl font-black uppercase text-xs">Перезагрузить</button>
              </div>
            )}

            <div className="absolute inset-0 border-[3px] border-white/20 rounded-[2rem] pointer-events-none"></div>
            <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-48 h-48 border-2 border-yellow-400/50 rounded-3xl pointer-events-none animate-pulse"></div>
          </div>
          
          <div className="mt-6 text-center">
            <p className="text-slate-500 font-bold text-sm uppercase tracking-tighter">
              {loading ? 'Проверяем данные...' : 'Наведите на QR-код участника'}
            </p>
          </div>
        </div>

        {/* Экран результата */}
        {scanResult && (
          <div className="p-8 pt-4 space-y-6 animate-in fade-in slide-in-from-bottom-4 duration-500">
            <div className={`p-6 rounded-[2rem] flex items-center gap-5 border-2 ${
              scanResult.status === 'SUCCESS' ? 'bg-green-50 border-green-100' : 'bg-red-50 border-red-100'
            }`}>
              <div className={`w-16 h-16 rounded-2xl flex items-center justify-center shrink-0 shadow-lg ${
                scanResult.status === 'SUCCESS' ? 'bg-green-500 text-white' : 'bg-red-500 text-white'
              }`}>
                {scanResult.status === 'SUCCESS' ? <CheckCircle className="w-10 h-10" /> : <ShieldAlert className="w-10 h-10" />}
              </div>
              
              <div>
                <h4 className={`font-black text-2xl tracking-tight ${
                  scanResult.status === 'SUCCESS' ? 'text-green-900' : 'text-red-900'
                }`}>
                  {scanResult.status === 'SUCCESS' && 'Билет действителен'}
                  {scanResult.status === 'EXPIRED' && 'Билет истёк'}
                  {scanResult.status === 'FORGED' && 'Билет подделан!'}
                  {scanResult.status === 'EVENT_MISMATCH' && 'Билет от другого события'}
                  {scanResult.status === 'INVALID' && 'Ошибка данных'}
                </h4>
                <p className={`text-sm font-bold uppercase tracking-widest mt-1 opacity-70 ${
                  scanResult.status === 'SUCCESS' ? 'text-green-700' : 'text-red-700'
                }`}>
                  {scanResult.status === 'SUCCESS' ? 'Проверка пройдена' : 'Проверка не пройдена'}
                </p>
              </div>
            </div>

            {nickname && (
              <div className="bg-slate-50 rounded-[2rem] p-6 border border-slate-100 relative overflow-hidden text-center">
                <p className="text-slate-400 text-[10px] font-black uppercase tracking-[0.2em] mb-2">Участник</p>
                <p className="font-black text-3xl text-slate-900 tracking-tight">{nickname}</p>
                <div className="absolute left-6 top-1/2 -translate-y-1/2 opacity-5">
                   <User className="w-12 h-12" />
                </div>
              </div>
            )}

            <div className="flex gap-4 pt-2">
              <button 
                onClick={resetScanner}
                className="flex-1 bg-yellow-400 text-slate-900 py-5 rounded-[1.5rem] font-black uppercase tracking-widest text-sm hover:bg-yellow-500 transition-all shadow-xl shadow-yellow-100 active:scale-95 flex items-center justify-center gap-2"
              >
                Сканировать еще
              </button>
              <button 
                onClick={onClose}
                className="px-8 bg-slate-100 text-slate-500 py-5 rounded-[1.5rem] font-black uppercase tracking-widest text-sm hover:bg-slate-200 transition-all active:scale-95"
              >
                Готово
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
