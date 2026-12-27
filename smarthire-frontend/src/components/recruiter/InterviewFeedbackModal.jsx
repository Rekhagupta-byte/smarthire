import { useEffect, useState } from 'react';
import Modal from '../common/Modal';
import AlertBanner from '../common/AlertBanner';
import interviewService from '../../services/interviewService';
import { extractErrorMessage } from '../../services/api';

export default function InterviewFeedbackModal({ isOpen, onClose, interview, onSuccess }) {
  const [result, setResult] = useState('PASSED');
  const [feedback, setFeedback] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!isOpen) return;
    setResult(interview?.result && interview.result !== 'PENDING' ? interview.result : 'PASSED');
    setFeedback(interview?.feedback || '');
    setError('');
  }, [isOpen, interview]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    try {
      await interviewService.submitFeedback(interview.id, { feedback, result });
      onSuccess?.();
      onClose();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="Submit Interview Feedback">
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && <AlertBanner message={error} onClose={() => setError('')} />}

        <div>
          <label className="mb-1 block text-xs font-semibold text-slate-700">Outcome</label>
          <select value={result} onChange={(e) => setResult(e.target.value)} className="input-field">
            <option value="PASSED">Passed</option>
            <option value="FAILED">Failed</option>
            <option value="PENDING">Pending</option>
          </select>
        </div>

        <div>
          <label className="mb-1 block text-xs font-semibold text-slate-700">Evaluation Notes</label>
          <textarea
            rows={4}
            placeholder="Summarize technical skills, problem-solving, and communication..."
            value={feedback}
            onChange={(e) => setFeedback(e.target.value)}
            required
            className="input-field"
          />
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <button type="button" onClick={onClose} className="btn-secondary">
            Cancel
          </button>
          <button type="submit" disabled={submitting} className="btn-primary">
            {submitting ? 'Submitting...' : 'Save Feedback'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
