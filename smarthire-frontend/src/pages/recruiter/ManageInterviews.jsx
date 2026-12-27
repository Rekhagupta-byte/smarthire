import { useCallback, useEffect, useState } from 'react';
import { Calendar, Clock, MessageSquare, Video, XCircle } from 'lucide-react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import StatusBadge from '../../components/common/StatusBadge';
import Pagination from '../../components/common/Pagination';
import ScheduleInterviewModal from '../../components/recruiter/ScheduleInterviewModal';
import InterviewFeedbackModal from '../../components/recruiter/InterviewFeedbackModal';
import interviewService from '../../services/interviewService';
import { extractErrorMessage } from '../../services/api';
import { usePagination } from '../../hooks/usePagination';
import { formatDateTime, formatEnumLabel } from '../../utils/formatters';

export default function ManageInterviews() {
  const { page, size, setPage, resetPage } = usePagination(10);
  const [statusFilter, setStatusFilter] = useState('');
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [rescheduleItem, setRescheduleItem] = useState(null);
  const [feedbackItem, setFeedbackItem] = useState(null);

  const loadInterviews = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await interviewService.getMyRecruiterInterviews({
        status: statusFilter,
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
    loadInterviews();
  }, [loadInterviews]);

  const handleCancel = async (interviewId) => {
    const reason = window.prompt('Reason for cancelling (optional):', '') ?? '';
    try {
      await interviewService.cancel(interviewId, reason);
      loadInterviews();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout
      title="Manage Interviews"
      subtitle="Reschedule, cancel, or record feedback for scheduled interviews"
      action={
        <select
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value);
            resetPage();
          }}
          className="input-field w-44"
        >
          <option value="">All Statuses</option>
          <option value="SCHEDULED">Scheduled</option>
          <option value="RESCHEDULED">Rescheduled</option>
          <option value="COMPLETED">Completed</option>
          <option value="CANCELLED">Cancelled</option>
        </select>
      }
    >
      {error && <AlertBanner message={error} onClose={() => setError('')} />}

      {loading ? (
        <Loader />
      ) : data?.content?.length > 0 ? (
        <>
          <div className="space-y-4">
            {data.content.map((item) => {
              const isActive = item.status === 'SCHEDULED' || item.status === 'RESCHEDULED';
              return (
                <div key={item.id} className="card space-y-3">
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div>
                      <h3 className="text-base font-semibold text-slate-900">
                        {item.candidateName} — {item.jobTitle}
                      </h3>
                      <p className="text-xs text-slate-500">{item.candidateEmail}</p>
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

                  {item.status !== 'CANCELLED' && (
                    <div className="flex flex-wrap gap-2 border-t border-slate-100 pt-3">
                      {isActive && (
                        <>
                          <button
                            type="button"
                            onClick={() => setRescheduleItem(item)}
                            className="btn-secondary px-3 py-1.5 text-xs"
                          >
                            Reschedule
                          </button>
                          <button
                            type="button"
                            onClick={() => handleCancel(item.id)}
                            className="btn-danger px-3 py-1.5 text-xs"
                          >
                            <XCircle className="h-3.5 w-3.5" />
                            Cancel
                          </button>
                        </>
                      )}
                      <button
                        type="button"
                        onClick={() => setFeedbackItem(item)}
                        className="btn-primary px-3 py-1.5 text-xs"
                      >
                        <MessageSquare className="h-3.5 w-3.5" />
                        Add / Update Feedback
                      </button>
                    </div>
                  )}
                </div>
              );
            })}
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
          No interviews found.
        </div>
      )}

      <ScheduleInterviewModal
        isOpen={Boolean(rescheduleItem)}
        existingInterview={rescheduleItem}
        onClose={() => setRescheduleItem(null)}
        onSuccess={loadInterviews}
      />

      <InterviewFeedbackModal
        isOpen={Boolean(feedbackItem)}
        interview={feedbackItem}
        onClose={() => setFeedbackItem(null)}
        onSuccess={loadInterviews}
      />
    </DashboardLayout>
  );
}
