import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { extractErrorMessage } from '../../services/api';
import { isStrongPassword, isValidEmail } from '../../utils/validators';
import { getDashboardPathForRole } from '../../components/common/ProtectedRoute';
import AlertBanner from '../../components/common/AlertBanner';

export default function Register() {
  const { registerCandidate, registerRecruiter } = useAuth();
  const navigate = useNavigate();

  const [roleType, setRoleType] = useState('CANDIDATE');
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    phone: '',
    designation: '',
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (key) => (e) => {
    setForm((prev) => ({ ...prev, [key]: e.target.value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!isValidEmail(form.email)) {
      setError('Please enter a valid email address.');
      return;
    }
    if (!isStrongPassword(form.password)) {
      setError('Password must be 8+ characters with uppercase, lowercase, and a digit.');
      return;
    }

    setSubmitting(true);
    setError('');
    try {
      const user =
        roleType === 'CANDIDATE'
          ? await registerCandidate({
              fullName: form.fullName,
              email: form.email,
              password: form.password,
              phone: form.phone,
            })
          : await registerRecruiter(form);

      navigate(getDashboardPathForRole(user.role), { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="mx-auto max-w-md py-8">
      <div className="card space-y-6">
        <div className="text-center">
          <h1 className="text-2xl font-bold text-slate-900">Create Your SmartHire Account</h1>
          <p className="mt-1 text-sm text-slate-500">Choose whether you are hiring or applying</p>
        </div>

        <div className="grid grid-cols-2 gap-2 rounded-lg bg-slate-100 p-1">
          {['CANDIDATE', 'RECRUITER'].map((option) => (
            <button
              key={option}
              type="button"
              onClick={() => setRoleType(option)}
              className={`rounded-md py-2 text-xs font-semibold transition ${
                roleType === option
                  ? 'bg-white text-indigo-600 shadow-sm'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              {option === 'CANDIDATE' ? 'I am a Candidate' : 'I am a Recruiter'}
            </button>
          ))}
        </div>

        {error && <AlertBanner message={error} onClose={() => setError('')} />}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Full Name</label>
            <input
              type="text"
              required
              value={form.fullName}
              onChange={handleChange('fullName')}
              className="input-field"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Email Address</label>
            <input
              type="email"
              required
              value={form.email}
              onChange={handleChange('email')}
              className="input-field"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Phone</label>
            <input
              type="text"
              placeholder="+91-9876543210"
              value={form.phone}
              onChange={handleChange('phone')}
              className="input-field"
            />
          </div>

          {roleType === 'RECRUITER' && (
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Designation</label>
              <input
                type="text"
                required
                placeholder="e.g. Technical Recruiter"
                value={form.designation}
                onChange={handleChange('designation')}
                className="input-field"
              />
            </div>
          )}

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Password</label>
            <input
              type="password"
              required
              placeholder="Min 8 chars, upper, lower & digit"
              value={form.password}
              onChange={handleChange('password')}
              className="input-field"
            />
          </div>

          <button type="submit" disabled={submitting} className="btn-primary w-full py-2.5">
            {submitting
              ? 'Creating account...'
              : roleType === 'CANDIDATE'
              ? 'Register as Candidate'
              : 'Register as Recruiter'}
          </button>
        </form>

        <p className="text-center text-sm text-slate-600">
          Already registered?{' '}
          <Link to="/login" className="font-semibold text-indigo-600 hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
