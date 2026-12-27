import { formatEnumLabel } from '../../utils/formatters';

const STATUS_STYLES = {
  OPEN: 'bg-emerald-100 text-emerald-800',
  CLOSED: 'bg-slate-200 text-slate-700',
  EXPIRED: 'bg-amber-100 text-amber-800',
  APPLIED: 'bg-blue-100 text-blue-800',
  UNDER_REVIEW: 'bg-indigo-100 text-indigo-800',
  SHORTLISTED: 'bg-purple-100 text-purple-800',
  INTERVIEW_SCHEDULED: 'bg-amber-100 text-amber-800',
  SELECTED: 'bg-emerald-100 text-emerald-800',
  REJECTED: 'bg-rose-100 text-rose-800',
  WITHDRAWN: 'bg-slate-200 text-slate-700',
  SCHEDULED: 'bg-blue-100 text-blue-800',
  RESCHEDULED: 'bg-amber-100 text-amber-800',
  COMPLETED: 'bg-emerald-100 text-emerald-800',
  CANCELLED: 'bg-rose-100 text-rose-800',
  PASSED: 'bg-emerald-100 text-emerald-800',
  FAILED: 'bg-rose-100 text-rose-800',
  PENDING: 'bg-slate-100 text-slate-700',
};

export default function StatusBadge({ status }) {
  const style = STATUS_STYLES[status] || 'bg-slate-100 text-slate-700';
  return (
    <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold ${style}`}>
      {formatEnumLabel(status)}
    </span>
  );
}
