import { useCallback, useEffect, useState } from 'react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import Pagination from '../../components/common/Pagination';
import adminService from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';
import { useAuth } from '../../context/AuthContext';
import { usePagination } from '../../hooks/usePagination';
import { formatDate } from '../../utils/formatters';

export default function ManageUsers() {
  const { user: currentUser } = useAuth();
  const { page, size, setPage, resetPage } = usePagination(15);
  const [roleFilter, setRoleFilter] = useState('');
  const [activeFilter, setActiveFilter] = useState('');
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadUsers = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await adminService.getUsers({
        role: roleFilter,
        active: activeFilter === '' ? undefined : activeFilter === 'true',
        page,
        size,
      });
      setData(res);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [roleFilter, activeFilter, page, size]);

  useEffect(() => {
    loadUsers();
  }, [loadUsers]);

  const handleToggleStatus = async (targetUser) => {
    const nextActive = !targetUser.active;
    const actionWord = nextActive ? 'activate' : 'suspend';
    if (!window.confirm(`Are you sure you want to ${actionWord} ${targetUser.email}?`)) return;
    try {
      await adminService.updateUserStatus(targetUser.id, nextActive);
      loadUsers();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout
      title="Manage Users"
      subtitle="View registered users and suspend or activate accounts"
      action={
        <div className="flex flex-wrap gap-2">
          <select
            value={roleFilter}
            onChange={(e) => {
              setRoleFilter(e.target.value);
              resetPage();
            }}
            className="input-field w-36"
          >
            <option value="">All Roles</option>
            <option value="CANDIDATE">Candidate</option>
            <option value="RECRUITER">Recruiter</option>
            <option value="ADMIN">Admin</option>
          </select>
          <select
            value={activeFilter}
            onChange={(e) => {
              setActiveFilter(e.target.value);
              resetPage();
            }}
            className="input-field w-36"
          >
            <option value="">All Status</option>
            <option value="true">Active</option>
            <option value="false">Suspended</option>
          </select>
        </div>
      }
    >
      {error && <AlertBanner message={error} onClose={() => setError('')} />}

      {loading ? (
        <Loader />
      ) : (
        <div className="card overflow-x-auto p-0">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">Role</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Joined</th>
                <th className="px-4 py-3 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {data?.content?.map((u) => (
                <tr key={u.id} className="hover:bg-slate-50/70">
                  <td className="px-4 py-3 font-medium text-slate-900">{u.fullName}</td>
                  <td className="px-4 py-3 text-slate-600">{u.email}</td>
                  <td className="px-4 py-3">
                    <span className="rounded bg-slate-100 px-2 py-0.5 text-xs font-semibold text-slate-700">
                      {u.role}
                    </span>
                  </td>
                  <td className="px-4 py-3">
                    <span
                      className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                        u.active ? 'bg-emerald-100 text-emerald-800' : 'bg-rose-100 text-rose-800'
                      }`}
                    >
                      {u.active ? 'Active' : 'Suspended'}
                    </span>
                  </td>
                  <td className="px-4 py-3 text-xs text-slate-500">{formatDate(u.createdAt)}</td>
                  <td className="px-4 py-3 text-right">
                    {u.id !== currentUser?.id && (
                      <button
                        type="button"
                        onClick={() => handleToggleStatus(u)}
                        className={u.active ? 'btn-danger px-3 py-1 text-xs' : 'btn-primary px-3 py-1 text-xs'}
                      >
                        {u.active ? 'Suspend' : 'Activate'}
                      </button>
                    )}
                  </td>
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
