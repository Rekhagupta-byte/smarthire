import { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import authService from '../../services/authService';
import { extractErrorMessage } from '../../services/api';
import { isStrongPassword } from '../../utils/validators';
import AlertBanner from '../../components/common/AlertBanner';

export default function ResetPassword() {
  const [searchParams] = useSearchParams();
  const [token, setToken] = useState(searchParams.get('token') || '');
  const [newPassword, setNewPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!isStrongPassword(newPassword)) {
      setError('Password must be 8+ characters with uppercase, lowercase, and a digit.');
      return;
    }

    setSubmitting(true);
    setError('');
    setSuccess('');
    try {
      const res = await authService.resetPassword(token, newPassword);
      setSuccess(res.message);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="mx-auto max-w-md py-8">
      <div className="card space-y-5">
        <div className="text-center">
          <h1 className="text-2xl font-bold text-slate-900">Reset Password</h1>
          <p className="mt-1 text-sm text-slate-500">Choose a strong new password</p>
        </div>

        {error && <AlertBanner message={error} onClose={() => setError('')} />}
        {success && <AlertBanner type="success" message={success} />}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Reset Token</label>
            <input
              type="text"
              required
              value={token}
              onChange={(e) => setToken(e.target.value)}
              className="input-field"
            />
          </div>
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">New Password</label>
            <input
              type="password"
              required
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              className="input-field"
            />
          </div>
          <button type="submit" disabled={submitting} className="btn-primary w-full py-2.5">
            {submitting ? 'Resetting...' : 'Reset Password'}
          </button>
        </form>

        <p className="text-center text-sm">
          <Link to="/login" className="font-medium text-indigo-600 hover:underline">
            Proceed to Sign In
          </Link>
        </p>
      </div>
    </div>
  );
}
