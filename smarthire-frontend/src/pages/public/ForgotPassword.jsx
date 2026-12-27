import { useState } from 'react';
import { Link } from 'react-router-dom';
import authService from '../../services/authService';
import { extractErrorMessage } from '../../services/api';
import AlertBanner from '../../components/common/AlertBanner';

export default function ForgotPassword() {
  const [email, setEmail] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    setSuccess('');
    try {
      const res = await authService.forgotPassword(email);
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
          <h1 className="text-2xl font-bold text-slate-900">Forgot Password</h1>
          <p className="mt-1 text-sm text-slate-500">
            Enter your email address and we will send a password reset link.
          </p>
        </div>

        {error && <AlertBanner message={error} onClose={() => setError('')} />}
        {success && <AlertBanner type="success" message={success} />}

        <form onSubmit={handleSubmit} className="space-y-4">
          <input
            type="email"
            required
            placeholder="you@example.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="input-field"
          />
          <button type="submit" disabled={submitting} className="btn-primary w-full py-2.5">
            {submitting ? 'Sending...' : 'Send Reset Link'}
          </button>
        </form>

        <p className="text-center text-sm">
          <Link to="/login" className="font-medium text-indigo-600 hover:underline">
            Back to Sign In
          </Link>
        </p>
      </div>
    </div>
  );
}
