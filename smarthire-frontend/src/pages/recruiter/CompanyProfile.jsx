import { useEffect, useState } from 'react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import recruiterService from '../../services/recruiterService';
import { extractErrorMessage } from '../../services/api';

export default function CompanyProfile() {
  const [exists, setExists] = useState(false);
  const [form, setForm] = useState({
    name: '',
    industry: '',
    website: '',
    location: '',
    companySize: '',
    description: '',
  });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    let active = true;
    async function loadCompany() {
      try {
        const company = await recruiterService.getCompany();
        if (active) {
          setExists(true);
          setForm({
            name: company.name || '',
            industry: company.industry || '',
            website: company.website || '',
            location: company.location || '',
            companySize: company.companySize || '',
            description: company.description || '',
          });
        }
      } catch (err) {
        if (err?.response?.status !== 404 && active) {
          setError(extractErrorMessage(err));
        }
      } finally {
        if (active) setLoading(false);
      }
    }
    loadCompany();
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
      if (exists) {
        await recruiterService.updateCompany(form);
        setSuccess('Company profile updated successfully.');
      } else {
        await recruiterService.createCompany(form);
        setExists(true);
        setSuccess('Company profile created! You can now post jobs.');
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <DashboardLayout
      title="Company Profile"
      subtitle={exists ? 'Update your organization details' : 'Create your company profile to start hiring'}
    >
      {loading ? (
        <Loader />
      ) : (
        <form onSubmit={handleSubmit} className="card max-w-2xl space-y-4">
          {error && <AlertBanner message={error} onClose={() => setError('')} />}
          {success && <AlertBanner type="success" message={success} onClose={() => setSuccess('')} />}

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Company Name</label>
            <input
              type="text"
              required
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              className="input-field"
            />
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Industry</label>
              <input
                type="text"
                placeholder="Software & SaaS"
                value={form.industry}
                onChange={(e) => setForm({ ...form, industry: e.target.value })}
                className="input-field"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Location</label>
              <input
                type="text"
                required
                placeholder="Bengaluru, India"
                value={form.location}
                onChange={(e) => setForm({ ...form, location: e.target.value })}
                className="input-field"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Website</label>
              <input
                type="url"
                placeholder="https://company.com"
                value={form.website}
                onChange={(e) => setForm({ ...form, website: e.target.value })}
                className="input-field"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Company Size</label>
              <input
                type="text"
                placeholder="51-200 employees"
                value={form.companySize}
                onChange={(e) => setForm({ ...form, companySize: e.target.value })}
                className="input-field"
              />
            </div>
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Description</label>
            <textarea
              rows={4}
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              className="input-field"
            />
          </div>

          <div className="flex justify-end">
            <button type="submit" disabled={saving} className="btn-primary">
              {saving ? 'Saving...' : exists ? 'Update Company' : 'Create Company'}
            </button>
          </div>
        </form>
      )}
    </DashboardLayout>
  );
}
