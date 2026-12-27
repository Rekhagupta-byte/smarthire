import { useEffect, useState } from 'react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import StatusBadge from '../../components/common/StatusBadge';
import Pagination from '../../components/common/Pagination';
import adminService from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';
import { usePagination } from '../../hooks/usePagination';
import { formatDate } from '../../utils/formatters';

export default function ManagePlatformJobs() {
  const [activeTab, setActiveTab] = useState('jobs');
  const { page, size, setPage, resetPage } = usePagination(15);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadData() {
      setLoading(true);
      setError('');
      try {
        const res =
          activeTab === 'jobs'
            ? await adminService.getJobs({ page, size })
            : await adminService.getApplications({ page, size });
        if (active) setData(res);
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
  }, [activeTab, page, size]);

  const switchTab = (tab) => {
    setActiveTab(tab);
    resetPage();
  };

  return (
    <DashboardLayout
      title="Platform Jobs & Applications"
      subtitle="Monitor hiring activity across all companies"
      action={
        <div className="flex rounded-lg bg-slate-100 p-1">
          <button
            type="button"
            onClick={() => switchTab('jobs')}
            className={`rounded-md px-3 py-1.5 text-xs font-semibold ${
              activeTab === 'jobs' ? 'bg-white text-indigo-600 shadow-sm' : 'text-slate-600'
            }`}
          >
            All Jobs
          </button>
          <button
            type="button"
            onClick={() => switchTab('applications')}
            className={`rounded-md px-3 py-1.5 text-xs font-semibold ${
              activeTab === 'applications' ? 'bg-white text-indigo-600 shadow-sm' : 'text-slate-600'
            }`}
          >
            All Applications
          </button>
        </div>
      }
    >
      {error && <AlertBanner message={error} />}

      {loading ? (
        <Loader />
      ) : (
        <div className="card overflow-x-auto p-0">
          {activeTab === 'jobs' ? (
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-4 py-3">Job Title</th>
                  <th className="px-4 py-3">Company</th>
                  <th className="px-4 py-3">Location</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Deadline</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {data?.content?.map((j) => (
                  <tr key={j.id}>
                    <td className="px-4 py-3 font-medium text-slate-900">{j.title}</td>
                    <td className="px-4 py-3 text-slate-600">{j.companyName}</td>
                    <td className="px-4 py-3 text-slate-600">{j.location}</td>
                    <td className="px-4 py-3"><StatusBadge status={j.status} /></td>
                    <td className="px-4 py-3 text-xs text-slate-500">{formatDate(j.applicationDeadline)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : (
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-4 py-3">Candidate</th>
                  <th className="px-4 py-3">Job</th>
                  <th className="px-4 py-3">Company</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Applied</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {data?.content?.map((a) => (
                  <tr key={a.id}>
                    <td className="px-4 py-3 font-medium text-slate-900">{a.candidateName}</td>
                    <td className="px-4 py-3 text-slate-600">{a.jobTitle}</td>
                    <td className="px-4 py-3 text-slate-600">{a.companyName}</td>
                    <td className="px-4 py-3"><StatusBadge status={a.status} /></td>
                    <td className="px-4 py-3 text-xs text-slate-500">{formatDate(a.appliedAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
          <div className="px-4 pb-4">
            <Pagination
              page={data?.page}
              totalPages={data?.totalPages}
              totalElements={data?.totalElements}
              onPageChange={setPage}
            />
          </div>
        </div>
      )}
    </DashboardLayout>
  );
}
