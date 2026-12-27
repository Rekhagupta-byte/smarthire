import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, Calendar, FileText, UserCheck } from 'lucide-react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import StatusBadge from '../../components/common/StatusBadge';
import AlertBanner from '../../components/common/AlertBanner';
import candidateService from '../../services/candidateService';
import applicationService from '../../services/applicationService';
import interviewService from '../../services/interviewService';
import { extractErrorMessage } from '../../services/api';
import { formatDate } from '../../utils/formatters';

export default function CandidateDashboard() {
  const [profile, setProfile] = useState(null);
  const [appsData, setAppsData] = useState(null);
  const [interviewsData, setInterviewsData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadDashboard() {
      try {
        const [prof, apps, interviews] = await Promise.all([
          candidateService.getProfile(),
          applicationService.getMyApplications(0, 5),
          interviewService.getMyCandidateInterviews(0, 5),
        ]);
        if (active) {
          setProfile(prof);
          setAppsData(apps);
          setInterviewsData(interviews);
        }
      } catch (err) {
        if (active) setError(extractErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadDashboard();
    return () => {
      active = false;
    };
  }, []);

  return (
    <DashboardLayout
      title={profile ? `Welcome, ${profile.fullName}` : 'Candidate Dashboard'}
      subtitle="Track your applications, interviews, and resume readiness"
      action={
        <Link to="/" className="btn-primary">
          Browse Open Jobs
        </Link>
      }
    >
      {loading ? (
        <Loader />
      ) : error ? (
        <AlertBanner message={error} />
      ) : (
        <>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <div className="card flex items-center gap-4">
              <div className="rounded-xl bg-indigo-50 p-3 text-indigo-600">
                <Briefcase className="h-6 w-6" />
              </div>
              <div>
                <p className="text-xs text-slate-500">Total Applications</p>
                <p className="text-2xl font-bold text-slate-900">{appsData?.totalElements ?? 0}</p>
              </div>
            </div>

            <div className="card flex items-center gap-4">
              <div className="rounded-xl bg-amber-50 p-3 text-amber-600">
                <Calendar className="h-6 w-6" />
              </div>
              <div>
                <p className="text-xs text-slate-500">Interviews</p>
                <p className="text-2xl font-bold text-slate-900">{interviewsData?.totalElements ?? 0}</p>
              </div>
            </div>

            <div className="card flex items-center gap-4">
              <div className="rounded-xl bg-emerald-50 p-3 text-emerald-600">
                <FileText className="h-6 w-6" />
              </div>
              <div>
                <p className="text-xs text-slate-500">Resume Status</p>
                <p className="text-sm font-bold text-slate-900">
                  {profile?.activeResume ? 'Uploaded' : 'Missing'}
                </p>
              </div>
            </div>

            <div className="card flex items-center gap-4">
              <div className="rounded-xl bg-purple-50 p-3 text-purple-600">
                <UserCheck className="h-6 w-6" />
              </div>
              <div>
                <p className="text-xs text-slate-500">Skills Listed</p>
                <p className="text-2xl font-bold text-slate-900">{profile?.skills?.length ?? 0}</p>
              </div>
            </div>
          </div>

          {!profile?.activeResume && (
            <AlertBanner
              message="You have not uploaded a PDF resume yet. Upload one under 'My Resume' before applying for jobs."
            />
          )}

          <div className="card">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-base font-semibold text-slate-900">Recent Applications</h2>
              <Link to="/candidate/applications" className="text-xs font-semibold text-indigo-600 hover:underline">
                View All
              </Link>
            </div>
            {appsData?.content?.length > 0 ? (
              <div className="divide-y divide-slate-100">
                {appsData.content.map((app) => (
                  <div key={app.id} className="flex flex-wrap items-center justify-between gap-3 py-3">
                    <div>
                      <Link to={`/jobs/${app.jobId}`} className="font-semibold text-slate-900 hover:text-indigo-600">
                        {app.jobTitle}
                      </Link>
                      <p className="text-xs text-slate-500">
                        {app.companyName} &bull; Applied {formatDate(app.appliedAt)}
                      </p>
                    </div>
                    <StatusBadge status={app.status} />
                  </div>
                ))}
              </div>
            ) : (
              <p className="py-6 text-center text-sm text-slate-500">
                You haven&apos;t applied to any jobs yet.
              </p>
            )}
          </div>
        </>
      )}
    </DashboardLayout>
  );
}
