import { useEffect, useState } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import candidateService from '../../services/candidateService';
import { extractErrorMessage } from '../../services/api';

export default function CandidateProfile() {
  const [form, setForm] = useState({
    fullName: '',
    phone: '',
    location: '',
    headline: '',
    summary: '',
    totalExperienceYears: 0,
    skillsText: '',
    education: [],
    workExperience: [],
    linkedinUrl: '',
    githubUrl: '',
  });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    let active = true;
    async function loadProfile() {
      try {
        const data = await candidateService.getProfile();
        if (active) {
          setForm({
            fullName: data.fullName || '',
            phone: data.phone || '',
            location: data.location || '',
            headline: data.headline || '',
            summary: data.summary || '',
            totalExperienceYears: data.totalExperienceYears ?? 0,
            skillsText: (data.skills || []).join(', '),
            education: data.education || [],
            workExperience: data.workExperience || [],
            linkedinUrl: data.linkedinUrl || '',
            githubUrl: data.githubUrl || '',
          });
        }
      } catch (err) {
        if (active) setError(extractErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadProfile();
    return () => {
      active = false;
    };
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    setSuccess('');
    try {
      const skills = form.skillsText
        .split(',')
        .map((s) => s.trim())
        .filter(Boolean);

      await candidateService.updateProfile({
        fullName: form.fullName,
        phone: form.phone,
        location: form.location,
        headline: form.headline,
        summary: form.summary,
        totalExperienceYears: Number(form.totalExperienceYears),
        skills,
        education: form.education,
        workExperience: form.workExperience,
        linkedinUrl: form.linkedinUrl,
        githubUrl: form.githubUrl,
      });
      setSuccess('Profile saved successfully.');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const addEducation = () => {
    setForm((p) => ({
      ...p,
      education: [...p.education, { degree: '', institution: '', year: '' }],
    }));
  };

  const updateEducation = (idx, key, val) => {
    setForm((p) => ({
      ...p,
      education: p.education.map((item, i) => (i === idx ? { ...item, [key]: val } : item)),
    }));
  };

  const removeEducation = (idx) => {
    setForm((p) => ({ ...p, education: p.education.filter((_, i) => i !== idx) }));
  };

  const addExperience = () => {
    setForm((p) => ({
      ...p,
      workExperience: [...p.workExperience, { company: '', role: '', years: '' }],
    }));
  };

  const updateExperience = (idx, key, val) => {
    setForm((p) => ({
      ...p,
      workExperience: p.workExperience.map((item, i) => (i === idx ? { ...item, [key]: val } : item)),
    }));
  };

  const removeExperience = (idx) => {
    setForm((p) => ({ ...p, workExperience: p.workExperience.filter((_, i) => i !== idx) }));
  };

  return (
    <DashboardLayout title="My Profile" subtitle="Keep your skills, education, and experience up to date">
      {loading ? (
        <Loader />
      ) : (
        <form onSubmit={handleSubmit} className="space-y-6">
          {error && <AlertBanner message={error} onClose={() => setError('')} />}
          {success && <AlertBanner type="success" message={success} onClose={() => setSuccess('')} />}

          <div className="card space-y-4">
            <h2 className="text-base font-semibold text-slate-900">Personal Information</h2>
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">Full Name</label>
                <input
                  type="text"
                  required
                  value={form.fullName}
                  onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                  className="input-field"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">Phone</label>
                <input
                  type="text"
                  value={form.phone}
                  onChange={(e) => setForm({ ...form, phone: e.target.value })}
                  className="input-field"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">Location</label>
                <input
                  type="text"
                  placeholder="Bengaluru, India"
                  value={form.location}
                  onChange={(e) => setForm({ ...form, location: e.target.value })}
                  className="input-field"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">
                  Total Experience (Years)
                </label>
                <input
                  type="number"
                  step="0.5"
                  min="0"
                  required
                  value={form.totalExperienceYears}
                  onChange={(e) => setForm({ ...form, totalExperienceYears: e.target.value })}
                  className="input-field"
                />
              </div>
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Professional Headline</label>
              <input
                type="text"
                placeholder="Java Full Stack Developer | Spring Boot & React"
                value={form.headline}
                onChange={(e) => setForm({ ...form, headline: e.target.value })}
                className="input-field"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Summary</label>
              <textarea
                rows={3}
                value={form.summary}
                onChange={(e) => setForm({ ...form, summary: e.target.value })}
                className="input-field"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">
                Technical Skills (comma-separated)
              </label>
              <input
                type="text"
                placeholder="Java, Spring Boot, MySQL, React, Docker"
                value={form.skillsText}
                onChange={(e) => setForm({ ...form, skillsText: e.target.value })}
                className="input-field"
              />
            </div>

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">LinkedIn URL</label>
                <input
                  type="url"
                  value={form.linkedinUrl}
                  onChange={(e) => setForm({ ...form, linkedinUrl: e.target.value })}
                  className="input-field"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">GitHub URL</label>
                <input
                  type="url"
                  value={form.githubUrl}
                  onChange={(e) => setForm({ ...form, githubUrl: e.target.value })}
                  className="input-field"
                />
              </div>
            </div>
          </div>

          <div className="card space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="text-base font-semibold text-slate-900">Education</h2>
              <button type="button" onClick={addEducation} className="btn-secondary px-3 py-1.5 text-xs">
                <Plus className="h-3.5 w-3.5" /> Add Education
              </button>
            </div>
            {form.education.map((edu, idx) => (
              <div key={idx} className="grid grid-cols-1 gap-3 rounded-lg bg-slate-50 p-3 sm:grid-cols-4">
                <input
                  type="text"
                  placeholder="Degree (e.g. B.Tech CS)"
                  value={edu.degree || ''}
                  onChange={(e) => updateEducation(idx, 'degree', e.target.value)}
                  className="input-field sm:col-span-2"
                />
                <input
                  type="text"
                  placeholder="Institution"
                  value={edu.institution || ''}
                  onChange={(e) => updateEducation(idx, 'institution', e.target.value)}
                  className="input-field"
                />
                <div className="flex gap-2">
                  <input
                    type="text"
                    placeholder="Year"
                    value={edu.year || ''}
                    onChange={(e) => updateEducation(idx, 'year', e.target.value)}
                    className="input-field"
                  />
                  <button
                    type="button"
                    onClick={() => removeEducation(idx)}
                    className="rounded-lg p-2 text-rose-600 hover:bg-rose-50"
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              </div>
            ))}
          </div>

          <div className="card space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="text-base font-semibold text-slate-900">Work Experience</h2>
              <button type="button" onClick={addExperience} className="btn-secondary px-3 py-1.5 text-xs">
                <Plus className="h-3.5 w-3.5" /> Add Experience
              </button>
            </div>
            {form.workExperience.map((exp, idx) => (
              <div key={idx} className="grid grid-cols-1 gap-3 rounded-lg bg-slate-50 p-3 sm:grid-cols-4">
                <input
                  type="text"
                  placeholder="Company"
                  value={exp.company || ''}
                  onChange={(e) => updateExperience(idx, 'company', e.target.value)}
                  className="input-field"
                />
                <input
                  type="text"
                  placeholder="Role / Title"
                  value={exp.role || ''}
                  onChange={(e) => updateExperience(idx, 'role', e.target.value)}
                  className="input-field sm:col-span-2"
                />
                <div className="flex gap-2">
                  <input
                    type="text"
                    placeholder="Years (e.g. 2024-2026)"
                    value={exp.years || ''}
                    onChange={(e) => updateExperience(idx, 'years', e.target.value)}
                    className="input-field"
                  />
                  <button
                    type="button"
                    onClick={() => removeExperience(idx)}
                    className="rounded-lg p-2 text-rose-600 hover:bg-rose-50"
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              </div>
            ))}
          </div>

          <div className="flex justify-end">
            <button type="submit" disabled={saving} className="btn-primary px-6 py-2.5">
              {saving ? 'Saving...' : 'Save Profile'}
            </button>
          </div>
        </form>
      )}
    </DashboardLayout>
  );
}
