import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { History } from 'lucide-react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import StatusBadge from '../../components/common/StatusBadge';
import Pagination from '../../components/common/Pagination';
import ApplicationTimelineModal from '../../components/candidate/ApplicationTimelineModal';
import applicationService from '../../services/applicationService';
import { extractErrorMessage } from '../../services/api';
import { usePagination } from '../../hooks/usePagination';
import { formatDate } from '../../utils/formatters';

const TERMINAL_STATUSES = ['SELECTED', 'REJECTED', 'WITHDRAWN'];

export default function MyApplications() {
  const { page, size, setPage } = usePagination(10);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedApp, setSelectedApp] = useState(null);

  const loadApplications = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await applicationService.getMyApplications(page, size);
      setData(res);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [page, size]);

  useEffect(() => {
    loadApplications();
  }, [loadApplications]);

  const handleWithdraw = async (applicationId) => {
    if (!window.confirm('Are you sure you want to withdraw this application?')) return;
    try {
      await applicationService.withdraw(applicationId);
      loadApplications();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout title="My Applications" subtitle="Track recruitment stages and status history">
      {error && <AlertBanner message={error} onClose={() => setError('')} />}

      {loading ? (
        <Loader />
      ) : data?.content?.length > 0 ? (
        <>
          <div className="space-y-3">
            {data.content.map((app) => (
              <div key={app.id} className="card flex flex-wrap items-center justify-between gap-4">
                <div>
                  <div className="flex flex-wrap items-center gap-2.5">
                    <Link to={`/jobs/${app.jobId}`} className="text-base font-semibold text-slate-900 hover:text-indigo-600">
                      {app.jobTitle}
                    </Link>
                    <StatusBadge status={app.status} />
                  </div>
                  <p className="mt-1 text-xs text-slate-500">
                    {app.companyName} &bull; {app.jobLocation} &bull; Applied {formatDate(app.appliedAt)}
                  </p>
                </div>

                <div className="flex flex-wrap items-center gap-2">
                  <button
                    type="button"
                    onClick={() => setSelectedApp(app)}
                    className="btn-secondary px-3 py-1.5 text-xs"
                  >
                    <History className="h-3.5 w-3.5" />
                    Status History
                  </button>
                  {!TERMINAL_STATUSES.includes(app.status) && (
                    <button
                      type="button"
                      onClick={() => handleWithdraw(app.id)}
                      className="btn-danger px-3 py-1.5 text-xs"
                    >
                      Withdraw
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>

          <Pagination
            page={data.page}
            totalPages={data.totalPages}
            totalElements={data.totalElements}
            onPageChange={setPage}
          />
        </>
      ) : (
        <div className="card py-12 text-center text-sm text-slate-500">
          You have not applied for any jobs yet.{' '}
          <Link to="/" className="font-semibold text-indigo-600 hover:underline">
            Explore jobs
          </Link>
        </div>
      )}

      <ApplicationTimelineModal
        application={selectedApp}
        isOpen={Boolean(selectedApp)}
        onClose={() => setSelectedApp(null)}
      />
    </DashboardLayout>
  );
}
