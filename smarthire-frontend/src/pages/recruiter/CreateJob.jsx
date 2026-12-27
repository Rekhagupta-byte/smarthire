import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import jobService from '../../services/jobService';
import { extractErrorMessage } from '../../services/api';

export default function CreateJob() {
  const { jobId } = useParams();
  const isEdit = Boolean(jobId);
  const navigate = useNavigate();

  const [form, setForm] = useState({
    title: '',
    description: '',
    location: '',
    employmentType: 'FULL_TIME',
    minExperience: 0,
    maxExperience: 3,
    minSalary: '',
    maxSalary: '',
    vacancies: 1,
    applicationDeadline: '',
    skillsText: '',
  });
  const [loading, setLoading] = useState(isEdit);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!isEdit) return;
    let active = true;
    async function loadJob() {
      try {
        const job = await jobService.getJobById(jobId);
        if (active) {
          setForm({
            title: job.title,
            description: job.description,
            location: job.location,
            employmentType: job.employmentType,
            minExperience: job.minExperience,
            maxExperience: job.maxExperience,
            minSalary: job.minSalary ?? '',
            maxSalary: job.maxSalary ?? '',
            vacancies: job.vacancies,
            applicationDeadline: job.applicationDeadline,
            skillsText: (job.skills || []).join(', '),
          });
        }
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
  }, [isEdit, jobId]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');

    const skills = form.skillsText
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean);

    const payload = {
      title: form.title,
      description: form.description,
      location: form.location,
      employmentType: form.employmentType,
      minExperience: Number(form.minExperience),
      maxExperience: Number(form.maxExperience),
      minSalary: form.minSalary !== '' ? Number(form.minSalary) : null,
      maxSalary: form.maxSalary !== '' ? Number(form.maxSalary) : null,
      vacancies: Number(form.vacancies),
      applicationDeadline: form.applicationDeadline,
      skills,
    };

    try {
      if (isEdit) {
        await jobService.updateJob(jobId, payload);
      } else {
        await jobService.createJob(payload);
      }
      navigate('/recruiter/jobs');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <DashboardLayout
      title={isEdit ? 'Edit Job Posting' : 'Post a New Job'}
      subtitle="Specify role details, experience, compensation, and required skills"
    >
      {loading ? (
        <Loader />
      ) : (
        <form onSubmit={handleSubmit} className="card max-w-3xl space-y-4">
          {error && <AlertBanner message={error} onClose={() => setError('')} />}

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Job Title</label>
              <input
                type="text"
                required
                value={form.title}
                onChange={(e) => setForm({ ...form, title: e.target.value })}
                className="input-field"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Location</label>
              <input
                type="text"
                required
                value={form.location}
                onChange={(e) => setForm({ ...form, location: e.target.value })}
                className="input-field"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Employment Type</label>
              <select
                value={form.employmentType}
                onChange={(e) => setForm({ ...form, employmentType: e.target.value })}
                className="input-field"
              >
                <option value="FULL_TIME">Full Time</option>
                <option value="PART_TIME">Part Time</option>
                <option value="CONTRACT">Contract</option>
                <option value="INTERNSHIP">Internship</option>
                <option value="REMOTE">Remote</option>
              </select>
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Vacancies</label>
              <input
                type="number"
                min="1"
                required
                value={form.vacancies}
                onChange={(e) => setForm({ ...form, vacancies: e.target.value })}
                className="input-field"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">
                Application Deadline
              </label>
              <input
                type="date"
                required
                value={form.applicationDeadline}
                onChange={(e) => setForm({ ...form, applicationDeadline: e.target.value })}
                className="input-field"
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Min Exp (yrs)</label>
              <input
                type="number"
                min="0"
                required
                value={form.minExperience}
                onChange={(e) => setForm({ ...form, minExperience: e.target.value })}
                className="input-field"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Max Exp (yrs)</label>
              <input
                type="number"
                min="0"
                required
                value={form.maxExperience}
                onChange={(e) => setForm({ ...form, maxExperience: e.target.value })}
                className="input-field"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Min Salary (INR)</label>
              <input
                type="number"
                min="0"
                value={form.minSalary}
                onChange={(e) => setForm({ ...form, minSalary: e.target.value })}
                className="input-field"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Max Salary (INR)</label>
              <input
                type="number"
                min="0"
                value={form.maxSalary}
                onChange={(e) => setForm({ ...form, maxSalary: e.target.value })}
                className="input-field"
              />
            </div>
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">
              Required Skills (comma-separated)
            </label>
            <input
              type="text"
              required
              placeholder="Java, Spring Boot, MySQL, React"
              value={form.skillsText}
              onChange={(e) => setForm({ ...form, skillsText: e.target.value })}
              className="input-field"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Job Description</label>
            <textarea
              rows={5}
              required
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              className="input-field"
            />
          </div>

          <div className="flex justify-end gap-2">
            <button type="button" onClick={() => navigate('/recruiter/jobs')} className="btn-secondary">
              Cancel
            </button>
            <button type="submit" disabled={submitting} className="btn-primary">
              {submitting ? 'Saving...' : isEdit ? 'Update Job' : 'Publish Job'}
            </button>
          </div>
        </form>
      )}
    </DashboardLayout>
  );
}
