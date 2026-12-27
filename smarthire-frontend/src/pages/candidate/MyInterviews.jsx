import { useEffect, useState } from 'react';
import { Calendar, Clock, Video } from 'lucide-react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import StatusBadge from '../../components/common/StatusBadge';
import Pagination from '../../components/common/Pagination';
import interviewService from '../../services/interviewService';
import { extractErrorMessage } from '../../services/api';
import { usePagination } from '../../hooks/usePagination';
import { formatDateTime, formatEnumLabel } from '../../utils/formatters';

export default function MyInterviews() {
  const { page, size, setPage } = usePagination(10);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadInterviews() {
      setLoading(true);
      try {
        const res = await interviewService.getMyCandidateInterviews(page, size);
        if (active) setData(res);
      } catch (err) {
        if (active) setError(extractErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadInterviews();
    return () => {
      active = false;
    };
  }, [page, size]);

  return (
    <DashboardLayout title="My Interviews" subtitle="View your upcoming and completed interviews">
      {error && <AlertBanner message={error} onClose={() => setError('')} />}

      {loading ? (
        <Loader />
      ) : data?.content?.length > 0 ? (
        <>
          <div className="space-y-4">
            {data.content.map((item) => (
              <div key={item.id} className="card space-y-3">
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <h3 className="text-base font-semibold text-slate-900">{item.jobTitle}</h3>
                    <p className="text-xs text-slate-500">
                      {item.companyName} &bull; Scheduled by {item.recruiterName}
                    </p>
                  </div>
                  <div className="flex gap-2">
                    <StatusBadge status={item.status} />
                    {item.result !== 'PENDING' && <StatusBadge status={item.result} />}
                  </div>
                </div>

                <div className="flex flex-wrap gap-4 text-xs text-slate-600">
                  <span className="inline-flex items-center gap-1.5">
                    <Calendar className="h-4 w-4 text-indigo-600" />
                    {formatDateTime(item.scheduledAt)}
                  </span>
                  <span className="inline-flex items-center gap-1.5">
                    <Clock className="h-4 w-4 text-indigo-600" />
                    {item.durationMinutes} mins
                  </span>
                  <span className="inline-flex items-center gap-1.5">
                    <Video className="h-4 w-4 text-indigo-600" />
                    {formatEnumLabel(item.interviewType)}: {item.meetingDetails}
                  </span>
                </div>

                {item.feedback && (
                  <p className="rounded-lg bg-slate-50 p-3 text-xs text-slate-700">
                    <span className="font-semibold">Feedback:</span> {item.feedback}
                  </p>
                )}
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
          No interviews scheduled yet.
        </div>
      )}
    </DashboardLayout>
  );
}
