import React, { useEffect, useState, useMemo } from 'react';
import { useQuery } from '@tanstack/react-query';
import api from '../api/client';
import { User, Camera, Loader2, Trash2 } from 'lucide-react';

interface AvatarProps {
  userId: number | string | undefined;
  nickname?: string;
  size?: 'sm' | 'md' | 'lg' | 'xl';
  className?: string;
  editable?: boolean;
  onUpload?: (file: File) => void;
  onDelete?: () => void;
  isUploading?: boolean;
}

export const Avatar: React.FC<AvatarProps> = ({ 
  userId, 
  nickname: initialNickname, 
  size = 'md', 
  className = '', 
  editable = false,
  onUpload,
  onDelete,
  isUploading = false
}) => {
  const [avatarUrl, setAvatarUrl] = useState<string | null>(null);

  // Подгружаем данные пользователя, если никнейм не передан (для фоллбэка на букву)
  const { data: user } = useQuery({
    queryKey: ['user', userId],
    queryFn: async () => {
      if (!userId || userId === 'me') return null;
      const response = await api.get(`/user/${userId}`);
      return response.data;
    },
    enabled: !!userId && !initialNickname && userId !== 'me',
    staleTime: 5 * 60 * 1000,
  });

  const nickname = initialNickname || user?.nickname;

  // Используем useQuery для глобального кеширования блоба аватара
  const { data: blob, isLoading: isBlobLoading, isError } = useQuery({
    queryKey: ['avatar-blob', userId],
    queryFn: async () => {
      if (!userId || userId === 'me') return null;
      const response = await api.get(`/profile/avatar/${userId}`, {
        responseType: 'blob'
      });
      return response.data as Blob;
    },
    enabled: !!userId && userId !== 'me',
    staleTime: 10 * 60 * 1000, // Кешируем на 10 минут
    gcTime: 15 * 60 * 1000,    // Храним в памяти 15 минут
    retry: false,              // Если 404, не нужно переспрашивать
  });

  // Создаем и очищаем URL для блоба
  useEffect(() => {
    if (!blob) {
      setAvatarUrl(null);
      return;
    }

    const url = URL.createObjectURL(blob);
    setAvatarUrl(url);

    return () => {
      URL.revokeObjectURL(url);
    };
  }, [blob]);

  const sizeClasses = {
    sm: 'w-8 h-8 text-[10px] rounded-xl',
    md: 'w-10 h-10 text-xs rounded-xl',
    lg: 'w-20 h-20 text-2xl rounded-2xl',
    xl: 'w-32 h-32 text-5xl rounded-3xl shadow-lg shadow-yellow-100',
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file && onUpload) {
      onUpload(file);
    }
  };

  const content = avatarUrl ? (
    <img src={avatarUrl} alt={nickname} className="w-full h-full object-cover rounded-[inherit]" />
  ) : (
    <div className="w-full h-full bg-gradient-to-br from-yellow-400 to-yellow-500 flex items-center justify-center text-white font-black uppercase">
      {nickname ? nickname[0] : 'U'}
    </div>
  );

  return (
    <div className={`relative overflow-hidden shrink-0 flex-none ${sizeClasses[size]} ${className}`}>
      {isBlobLoading && !avatarUrl && userId && userId !== 'me' ? (
        <div className="w-full h-full bg-slate-100 flex items-center justify-center">
          <Loader2 className="w-1/2 h-1/2 text-slate-300 animate-spin" />
        </div>
      ) : content}

      {editable && (
        <div className="absolute inset-0 bg-black/40 opacity-0 hover:opacity-100 transition-opacity flex items-center justify-center group">
          <label className="flex flex-col items-center gap-1 text-white scale-75 group-hover:scale-100 transition-transform cursor-pointer w-full h-full justify-center">
            <input type="file" className="hidden" accept="image/*" onChange={handleFileChange} disabled={isUploading} />
            {isUploading ? (
              <Loader2 className="w-6 h-6 text-white animate-spin" />
            ) : (
              <>
                <Camera className="w-6 h-6" />
                <span className="text-[8px] font-black uppercase tracking-widest">Изменить</span>
              </>
            )}
          </label>
          {onDelete && avatarUrl && !isUploading && size !== 'sm' && size !== 'md' && (
            <button 
               onClick={(e) => { e.preventDefault(); e.stopPropagation(); onDelete(); }}
               className="absolute top-2 right-2 text-white/70 hover:text-red-400 transition-colors p-1"
               title="Удалить аватар"
            >
               <Trash2 className="w-5 h-5" />
            </button>
          )}
        </div>
      )}
    </div>
  );
};
