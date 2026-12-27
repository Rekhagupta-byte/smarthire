import { useEffect, useState } from 'react';
import { Briefcase, Building2, CheckCircle2, FileCheck2, Users } from 'lucide-react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import adminService from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadStats() {
      try {
        const res = await adminService.getDashboardStats();
        if (active) setStats(res);
      } catch (err) {
        if (active) setError(extractErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadStats();
    return () => {
      active = false;
    };
  }, []);

  const cards = stats
    ? [
        { label: 'Total Users (Active)', value: `${stats.totalUsers} (${stats.activeUsers})`, icon: Users, tone: 'bg-indigo-50 text-indigo-600' },
        { label: 'Candidates / Recruiters', value: `${stats.totalCandidates} / ${stats.totalRecruiters}`, icon: Users, tone: 'bg-blue-50 text-blue-600' },
        { label: 'Registered Companies', value: stats.totalCompanies, icon: Building2, tone: 'bg-purple-50 text-purple-600' },
        { label: 'Jobs (Open / Total)', value: `${stats.openJobs} / ${stats.totalJobs}`, icon: Briefcase, tone: 'bg-amber-50 text-amber-600' },
        { label: 'Total Applications', value: stats.totalApplications, icon: FileCheck2, tone: 'bg-slate-100 text-slate-700' },
        { label: 'Candidates Selected', value: stats.selectedApplications, icon: CheckCircle2, tone: 'bg-emerald-50 text-emerald-600' },
      ]
    : [];

  return (
    <DashboardLayout title="Administrator Dashboard" subtitle="Platform-wide metrics and system health">
      {error && <AlertBanner message={error} />}
      {loading ? (
        <Loader />
      ) : (
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {cards.map((card) => {
            const Icon = card.icon;
            return (
              <div key={card.label} className="card flex items-center gap-4">
                <div className={`rounded-xl p-3 ${card.tone}`}>
                  <Icon className="h-6 w-6" />
                </div>
                <div>
                  <p className="text-xs text-slate-500">{card.label}</p>
                  <p className="text-2xl font-bold text-slate-900">{card.value}</p>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </DashboardLayout>
  );
}
