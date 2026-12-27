import { useEffect, useState } from 'react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import Pagination from '../../components/common/Pagination';
import adminService from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';
import { usePagination } from '../../hooks/usePagination';
import { formatDate } from '../../utils/formatters';

export default function ManageCompanies() {
  const { page, size, setPage } = usePagination(15);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadCompanies() {
      setLoading(true);
      try {
        const res = await adminService.getCompanies(page, size);
        if (active) setData(res);
      } catch (err) {
        if (active) setError(extractErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadCompanies();
    return () => {
      active = false;
    };
  }, [page, size]);

  return (
    <DashboardLayout title="Registered Companies" subtitle="Overview of employer organizations on SmartHire">
      {error && <AlertBanner message={error} />}
      {loading ? (
        <Loader />
      ) : (
        <div className="card overflow-x-auto p-0">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">Company</th>
                <th className="px-4 py-3">Industry</th>
                <th className="px-4 py-3">Location</th>
                <th className="px-4 py-3">Size</th>
                <th className="px-4 py-3">Created</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {data?.content?.map((c) => (
                <tr key={c.id} className="hover:bg-slate-50/70">
                  <td className="px-4 py-3 font-semibold text-slate-900">{c.name}</td>
                  <td className="px-4 py-3 text-slate-600">{c.industry || '—'}</td>
                  <td className="px-4 py-3 text-slate-600">{c.location}</td>
                  <td className="px-4 py-3 text-slate-600">{c.companySize || '—'}</td>
                  <td className="px-4 py-3 text-xs text-slate-500">{formatDate(c.createdAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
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
