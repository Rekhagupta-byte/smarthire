import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, Calendar, CheckCircle2, Users } from 'lucide-react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import recruiterService from '../../services/recruiterService';
import { extractErrorMessage } from '../../services/api';

export default function RecruiterDashboard() {
  const [stats, setStats] = useState(null);
  const [hasCompany, setHasCompany] = useState(true);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadData() {
      try {
        const [statsRes, companyRes] = await Promise.allSettled([
          recruiterService.getStats(),
          recruiterService.getCompany(),
        ]);
        if (active) {
          if (statsRes.status === 'fulfilled') setStats(statsRes.value);
          setHasCompany(companyRes.status === 'fulfilled');
        }
      } catch (err) {
        if (active) setError(extractErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadData();
    return () => {
      active = false;
    };
  }, []);

  return (
    <DashboardLayout
      title="Recruiter Dashboard"
      subtitle="Manage job postings, review applicants, and run interviews"
      action={
        <Link to="/recruiter/jobs/create" className="btn-primary">
          Post New Job
        </Link>
      }
    >
      {error && <AlertBanner message={error} />}

      {loading ? (
        <Loader />
      ) : (
        <>
          {!hasCompany && (
            <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900">
              <span>Create your company profile before posting your first job.</span>
              <Link to="/recruiter/company" className="btn-primary px-3 py-1.5 text-xs">
                Set Up Company
              </Link>
            </div>
          )}

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
            <div className="card flex items-center gap-4">
              <div className="rounded-xl bg-indigo-50 p-3 text-indigo-600">
                <Briefcase className="h-6 w-6" />
              </div>
              <div>
                <p className="text-xs text-slate-500">Jobs Posted (Open / Total)</p>
                <p className="text-2xl font-bold text-slate-900">
                  {stats?.openJobs ?? 0} / {stats?.totalJobsPosted ?? 0}
                </p>
              </div>
            </div>

            <div className="card flex items-center gap-4">
              <div className="rounded-xl bg-blue-50 p-3 text-blue-600">
                <Users className="h-6 w-6" />
              </div>
              <div>
                <p className="text-xs text-slate-500">Total Applications</p>
                <p className="text-2xl font-bold text-slate-900">{stats?.totalApplications ?? 0}</p>
              </div>
            </div>

            <div className="card flex items-center gap-4">
              <div className="rounded-xl bg-purple-50 p-3 text-purple-600">
                <CheckCircle2 className="h-6 w-6" />
              </div>
              <div>
                <p className="text-xs text-slate-500">Shortlisted</p>
                <p className="text-2xl font-bold text-slate-900">
                  {stats?.shortlistedApplications ?? 0}
                </p>
              </div>
            </div>

            <div className="card flex items-center gap-4">
              <div className="rounded-xl bg-amber-50 p-3 text-amber-600">
                <Calendar className="h-6 w-6" />
              </div>
              <div>
                <p className="text-xs text-slate-500">Scheduled Interviews</p>
                <p className="text-2xl font-bold text-slate-900">
                  {stats?.scheduledInterviews ?? 0}
                </p>
              </div>
            </div>

            <div className="card flex items-center gap-4">
              <div className="rounded-xl bg-emerald-50 p-3 text-emerald-600">
                <CheckCircle2 className="h-6 w-6" />
              </div>
              <div>
                <p className="text-xs text-slate-500">Selected Candidates</p>
                <p className="text-2xl font-bold text-slate-900">
                  {stats?.selectedCandidates ?? 0}
                </p>
              </div>
            </div>
          </div>
        </>
      )}
    </DashboardLayout>
  );
}
