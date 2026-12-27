import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, Building2, Calendar, IndianRupee, MapPin, Users } from 'lucide-react';
import jobService from '../../services/jobService';
import applicationService from '../../services/applicationService';
import { extractErrorMessage } from '../../services/api';
import { useAuth } from '../../context/AuthContext';
import { formatDate, formatEnumLabel, formatSalaryRange } from '../../utils/formatters';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import StatusBadge from '../../components/common/StatusBadge';
import Modal from '../../components/common/Modal';

export default function JobDetails() {
  const { jobId } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated, role } = useAuth();

  const [job, setJob] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [applyOpen, setApplyOpen] = useState(false);
  const [coverLetter, setCoverLetter] = useState('');
  const [applying, setApplying] = useState(false);
  const [applyError, setApplyError] = useState('');
  const [applySuccess, setApplySuccess] = useState('');

  useEffect(() => {
    let active = true;
    async function loadJob() {
      setLoading(true);
      try {
        const data = await jobService.getJobById(jobId);
        if (active) setJob(data);
      } catch (err) {
        if (active) setError(extractErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadJob();
    return () => {
      active = false;
    };
  }, [jobId]);

  const handleApplyClick = () => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    setApplyError('');
    setApplyOpen(true);
  };

  const handleApplySubmit = async (e) => {
    e.preventDefault();
    setApplying(true);
    setApplyError('');
    try {
      await applicationService.apply({ jobId: Number(jobId), coverLetter });
      setApplySuccess('Application submitted! Check your Applications dashboard for updates.');
      setApplyOpen(false);
    } catch (err) {
      setApplyError(extractErrorMessage(err));
    } finally {
      setApplying(false);
    }
  };

  if (loading) return <Loader label="Loading job details..." />;
  if (error) return <AlertBanner message={error} />;
  if (!job) return null;

  const canApply = job.status === 'OPEN' && (!isAuthenticated || role === 'CANDIDATE');

  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <Link to="/" className="inline-flex items-center gap-1.5 text-sm font-medium text-indigo-600 hover:underline">
        <ArrowLeft className="h-4 w-4" />
        Back to all jobs
      </Link>

      {applySuccess && <AlertBanner type="success" message={applySuccess} />}

      <div className="card space-y-6">
        <div className="flex flex-wrap items-start justify-between gap-4 border-b border-slate-100 pb-5">
          <div>
            <div className="flex items-center gap-3">
              <h1 className="text-2xl font-bold text-slate-900">{job.title}</h1>
              <StatusBadge status={job.status} />
            </div>
            <p className="mt-1 flex items-center gap-1.5 text-base font-medium text-slate-700">
              <Building2 className="h-4 w-4 text-slate-400" />
              {job.companyName}
            </p>
          </div>

          {canApply && (
            <button type="button" onClick={handleApplyClick} className="btn-primary px-6 py-2.5">
              {isAuthenticated ? 'Apply Now' : 'Sign In to Apply'}
            </button>
          )}
        </div>

        <div className="grid grid-cols-1 gap-4 rounded-xl bg-slate-50 p-4 text-sm text-slate-700 sm:grid-cols-2 lg:grid-cols-4">
          <div className="flex items-center gap-2">
            <MapPin className="h-4 w-4 text-indigo-600" />
            <span>{job.location}</span>
          </div>
          <div className="flex items-center gap-2">
            <IndianRupee className="h-4 w-4 text-indigo-600" />
            <span>{formatSalaryRange(job.minSalary, job.maxSalary)}</span>
          </div>
          <div className="flex items-center gap-2">
            <Users className="h-4 w-4 text-indigo-600" />
            <span>
              {job.minExperience}–{job.maxExperience} yrs &bull; {job.vacancies} openings
            </span>
          </div>
          <div className="flex items-center gap-2">
            <Calendar className="h-4 w-4 text-indigo-600" />
            <span>Deadline: {formatDate(job.applicationDeadline)}</span>
          </div>
        </div>

        <div>
          <h2 className="text-base font-semibold text-slate-900">Employment Type</h2>
          <p className="mt-1 text-sm text-slate-600">{formatEnumLabel(job.employmentType)}</p>
        </div>

        <div>
          <h2 className="text-base font-semibold text-slate-900">Job Description</h2>
          <p className="mt-2 whitespace-pre-line text-sm leading-relaxed text-slate-700">
            {job.description}
          </p>
        </div>

        {job.skills?.length > 0 && (
          <div>
            <h2 className="text-base font-semibold text-slate-900">Required Skills</h2>
            <div className="mt-2 flex flex-wrap gap-2">
              {job.skills.map((skill) => (
                <span
                  key={skill}
                  className="rounded-lg bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700"
                >
                  {skill}
                </span>
              ))}
            </div>
          </div>
        )}
      </div>

      <Modal isOpen={applyOpen} onClose={() => setApplyOpen(false)} title={`Apply for ${job.title}`}>
        <form onSubmit={handleApplySubmit} className="space-y-4">
          {applyError && <AlertBanner message={applyError} onClose={() => setApplyError('')} />}
          <p className="text-xs text-slate-500">
            Your active PDF resume from your profile will be attached automatically.
          </p>
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">
              Cover Letter / Note to Recruiter (Optional)
            </label>
            <textarea
              rows={4}
              placeholder="Briefly explain why you are a strong fit..."
              value={coverLetter}
              onChange={(e) => setCoverLetter(e.target.value)}
              className="input-field"
            />
          </div>
          <div className="flex justify-end gap-2">
            <button type="button" onClick={() => setApplyOpen(false)} className="btn-secondary">
              Cancel
            </button>
            <button type="submit" disabled={applying} className="btn-primary">
              {applying ? 'Submitting...' : 'Submit Application'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
