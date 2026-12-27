import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, Calendar, Download, History, User } from 'lucide-react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import StatusBadge from '../../components/common/StatusBadge';
import Pagination from '../../components/common/Pagination';
import ApplicantDetailsModal from '../../components/recruiter/ApplicantDetailsModal';
import ScheduleInterviewModal from '../../components/recruiter/ScheduleInterviewModal';
import ApplicationTimelineModal from '../../components/candidate/ApplicationTimelineModal';
import applicationService from '../../services/applicationService';
import candidateService from '../../services/candidateService';
import { extractErrorMessage } from '../../services/api';
import { usePagination } from '../../hooks/usePagination';
import { formatDate } from '../../utils/formatters';

const NEXT_STATUS_OPTIONS = {
  APPLIED: ['UNDER_REVIEW', 'SHORTLISTED', 'REJECTED'],
  UNDER_REVIEW: ['SHORTLISTED', 'REJECTED'],
  SHORTLISTED: ['REJECTED'],
  INTERVIEW_SCHEDULED: ['SELECTED', 'REJECTED'],
};

export default function Applicants() {
  const { jobId } = useParams();
  const { page, size, setPage, resetPage } = usePagination(10);
  const [statusFilter, setStatusFilter] = useState('');
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [profileCandidateId, setProfileCandidateId] = useState(null);
  const [interviewApp, setInterviewApp] = useState(null);
  const [historyApp, setHistoryApp] = useState(null);

  const loadApplicants = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await applicationService.getApplicationsForJob(jobId, {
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
  }, [jobId, statusFilter, page, size]);

  useEffect(() => {
    loadApplicants();
  }, [loadApplicants]);

  const handleStatusChange = async (applicationId, newStatus) => {
    if (!newStatus) return;
    const remarks = window.prompt(`Optional remarks for moving to ${newStatus}:`, '') ?? '';
    try {
      await applicationService.updateStatus(applicationId, newStatus, remarks);
      loadApplicants();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleDownloadResume = async (app) => {
    try {
      await candidateService.downloadResume(app.resumeId, app.resumeFileName);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout
      title="Job Applicants"
      subtitle="Review profiles, download resumes, shortlist candidates, and schedule interviews"
      action={
        <div className="flex items-center gap-3">
          <select
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value);
              resetPage();
            }}
            className="input-field w-44"
          >
            <option value="">All Stages</option>
            <option value="APPLIED">Applied</option>
            <option value="UNDER_REVIEW">Under Review</option>
            <option value="SHORTLISTED">Shortlisted</option>
            <option value="INTERVIEW_SCHEDULED">Interview Scheduled</option>
            <option value="SELECTED">Selected</option>
            <option value="REJECTED">Rejected</option>
          </select>
          <Link to="/recruiter/jobs" className="btn-secondary">
            <ArrowLeft className="h-4 w-4" />
            Jobs
          </Link>
        </div>
      }
    >
      {error && <AlertBanner message={error} onClose={() => setError('')} />}

      {loading ? (
        <Loader />
      ) : data?.content?.length > 0 ? (
        <>
          <div className="space-y-4">
            {data.content.map((app) => {
              const allowedNext = NEXT_STATUS_OPTIONS[app.status] || [];
              const canScheduleInterview =
                app.status === 'SHORTLISTED' || app.status === 'INTERVIEW_SCHEDULED';

              return (
                <div key={app.id} className="card space-y-3">
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div>
                      <div className="flex flex-wrap items-center gap-2.5">
                        <h3 className="text-base font-semibold text-slate-900">
                          {app.candidateName}
                        </h3>
                        <StatusBadge status={app.status} />
                      </div>
                      <p className="mt-1 text-xs text-slate-500">
                        {app.candidateEmail} &bull; {app.candidateExperienceYears} yrs exp &bull;
                        Applied {formatDate(app.appliedAt)}
                      </p>
                    </div>

                    <div className="flex flex-wrap items-center gap-2">
                      <button
                        type="button"
                        onClick={() => setProfileCandidateId(app.candidateId)}
                        className="btn-secondary px-3 py-1.5 text-xs"
                      >
                        <User className="h-3.5 w-3.5" />
                        Profile
                      </button>
                      <button
                        type="button"
                        onClick={() => handleDownloadResume(app)}
                        className="btn-secondary px-3 py-1.5 text-xs"
                      >
                        <Download className="h-3.5 w-3.5" />
                        Resume
                      </button>
                      <button
                        type="button"
                        onClick={() => setHistoryApp(app)}
                        className="btn-secondary px-3 py-1.5 text-xs"
                      >
                        <History className="h-3.5 w-3.5" />
                        History
                      </button>
                    </div>
                  </div>

                  {app.coverLetter && (
                    <p className="rounded-lg bg-slate-50 p-3 text-xs text-slate-600">
                      <span className="font-semibold text-slate-700">Cover Letter:</span>{' '}
                      {app.coverLetter}
                    </p>
                  )}

                  <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-100 pt-3">
                    <div className="flex flex-wrap items-center gap-2">
                      {allowedNext.map((nextStatus) => (
                        <button
                          key={nextStatus}
                          type="button"
                          onClick={() => handleStatusChange(app.id, nextStatus)}
                          className={
                            nextStatus === 'REJECTED'
                              ? 'btn-danger px-3 py-1.5 text-xs'
                              : 'btn-secondary px-3 py-1.5 text-xs'
                          }
                        >
                          Mark {nextStatus.replace('_', ' ')}
                        </button>
                      ))}
                    </div>

                    {canScheduleInterview && (
                      <button
                        type="button"
                        onClick={() => setInterviewApp(app)}
                        className="btn-primary px-3 py-1.5 text-xs"
                      >
                        <Calendar className="h-3.5 w-3.5" />
                        Schedule Interview
                      </button>
                    )}
                  </div>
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
          No applications found for this job.
        </div>
      )}

      <ApplicantDetailsModal
        isOpen={Boolean(profileCandidateId)}
        candidateId={profileCandidateId}
        onClose={() => setProfileCandidateId(null)}
      />

      <ScheduleInterviewModal
        isOpen={Boolean(interviewApp)}
        application={interviewApp}
        onClose={() => setInterviewApp(null)}
        onSuccess={loadApplicants}
      />

      <ApplicationTimelineModal
        isOpen={Boolean(historyApp)}
        application={historyApp}
        onClose={() => setHistoryApp(null)}
      />
    </DashboardLayout>
  );
}
