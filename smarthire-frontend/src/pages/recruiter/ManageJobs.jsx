import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Edit, Trash2, Users, XCircle } from 'lucide-react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import StatusBadge from '../../components/common/StatusBadge';
import Pagination from '../../components/common/Pagination';
import jobService from '../../services/jobService';
import { extractErrorMessage } from '../../services/api';
import { usePagination } from '../../hooks/usePagination';
import { formatDate } from '../../utils/formatters';

export default function ManageJobs() {
  const { page, size, setPage, resetPage } = usePagination(10);
  const [statusFilter, setStatusFilter] = useState('');
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadJobs = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await jobService.getMyPostedJobs({
        ...(statusFilter ? { status: statusFilter } : {}),
        page,
        size,
      });
      setData(res);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [statusFilter, page, size]);

  useEffect(() => {
    loadJobs();
  }, [loadJobs]);

  const handleCloseJob = async (jobId) => {
    if (!window.confirm('Close this job posting? Candidates will no longer be able to apply.')) return;
    try {
      await jobService.closeJob(jobId);
      loadJobs();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleDeleteJob = async (jobId) => {
    if (!window.confirm('Delete this job posting? (Only possible if no applications exist)')) return;
    try {
      await jobService.deleteJob(jobId);
      loadJobs();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout
      title="Manage Jobs"
      subtitle="Review your job postings, view applicants, or close positions"
      action={
        <div className="flex items-center gap-3">
          <select
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value);
              resetPage();
            }}
            className="input-field w-40"
          >
            <option value="">All Statuses</option>
            <option value="OPEN">Open</option>
            <option value="CLOSED">Closed</option>
            <option value="EXPIRED">Expired</option>
          </select>
          <Link to="/recruiter/jobs/create" className="btn-primary">
            Post Job
          </Link>
        </div>
      }
    >
      {error && <AlertBanner message={error} onClose={() => setError('')} />}

      {loading ? (
        <Loader />
      ) : data?.content?.length > 0 ? (
        <>
          <div className="space-y-3">
            {data.content.map((job) => (
              <div key={job.id} className="card flex flex-wrap items-center justify-between gap-4">
                <div>
                  <div className="flex items-center gap-2.5">
                    <h3 className="text-base font-semibold text-slate-900">{job.title}</h3>
                    <StatusBadge status={job.status} />
                  </div>
                  <p className="mt-1 text-xs text-slate-500">
                    {job.location} &bull; {job.vacancies} vacancies &bull; Deadline{' '}
                    {formatDate(job.applicationDeadline)}
                  </p>
                </div>

                <div className="flex flex-wrap items-center gap-2">
                  <Link
                    to={`/recruiter/jobs/${job.id}/applicants`}
                    className="btn-primary px-3 py-1.5 text-xs"
                  >
                    <Users className="h-3.5 w-3.5" />
                    Applicants
                  </Link>
                  <Link
                    to={`/recruiter/jobs/${job.id}/edit`}
                    className="btn-secondary px-3 py-1.5 text-xs"
                  >
                    <Edit className="h-3.5 w-3.5" />
                    Edit
                  </Link>
                  {job.status === 'OPEN' && (
                    <button
                      type="button"
                      onClick={() => handleCloseJob(job.id)}
                      className="btn-secondary px-3 py-1.5 text-xs text-amber-700"
                    >
                      <XCircle className="h-3.5 w-3.5" />
                      Close
                    </button>
                  )}
                  <button
                    type="button"
                    onClick={() => handleDeleteJob(job.id)}
                    className="btn-danger px-3 py-1.5 text-xs"
                  >
                    <Trash2 className="h-3.5 w-3.5" />
                  </button>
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
          No job postings found.
        </div>
      )}
    </DashboardLayout>
  );
}
