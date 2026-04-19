import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Layout } from '../components/Layout';
import { AccountSettings } from '../components/AccountSettings';
import { ChevronLeft } from 'lucide-react';

export const SettingsPage = () => {
  const navigate = useNavigate();

  return (
    <Layout>
      <div className="space-y-6">
        <button onClick={() => navigate(-1)} className="flex items-center gap-1.5 text-slate-400 hover:text-amber-600 mb-2 font-bold transition-all group">
          <ChevronLeft className="w-5 h-5 transition-transform group-hover:-translate-x-1" /> Назад к профилю
        </button>
        <AccountSettings />
      </div>
    </Layout>
  );
};
