import { useEffect, useState } from 'react';
import Modal from '../common/Modal';
import AlertBanner from '../common/AlertBanner';
import interviewService from '../../services/interviewService';
import { extractErrorMessage } from '../../services/api';

function toLocalDateTimeInput(isoString) {
  if (!isoString) return '';
  const date = new Date(isoString);
  const pad = (n) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(
    date.getHours()
  )}:${pad(date.getMinutes())}`;
}

export default function ScheduleInterviewModal({
  isOpen,
  onClose,
  application,
  existingInterview = null,
  onSuccess,
}) {
  const isReschedule = Boolean(existingInterview);
  const [scheduledAt, setScheduledAt] = useState('');
  const [durationMinutes, setDurationMinutes] = useState(45);
  const [interviewType, setInterviewType] = useState('ONLINE');
  const [meetingDetails, setMeetingDetails] = useState('');
  const [reason, setReason] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!isOpen) return;
    setScheduledAt(toLocalDateTimeInput(existingInterview?.scheduledAt));
    setDurationMinutes(existingInterview?.durationMinutes || 45);
    setInterviewType(existingInterview?.interviewType || 'ONLINE');
    setMeetingDetails(existingInterview?.meetingDetails || '');
    setReason('');
    setError('');
  }, [isOpen, existingInterview]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!scheduledAt) {
      setError('Please pick a future date and time.');
      return;
    }

    setSubmitting(true);
    setError('');
    try {
      const isoDate = new Date(scheduledAt).toISOString();
      if (isReschedule) {
        await interviewService.reschedule(existingInterview.id, {
          scheduledAt: isoDate,
          durationMinutes: Number(durationMinutes),
          interviewType,
          meetingDetails,
          reason,
        });
      } else {
        await interviewService.schedule({
          applicationId: application.id,
          scheduledAt: isoDate,
          durationMinutes: Number(durationMinutes),
          interviewType,
          meetingDetails,
        });
      }
      onSuccess?.();
      onClose();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={isReschedule ? 'Reschedule Interview' : `Schedule Interview — ${application?.candidateName || ''}`}
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && <AlertBanner message={error} onClose={() => setError('')} />}

        <div>
          <label className="mb-1 block text-xs font-semibold text-slate-700">Date &amp; Time</label>
          <input
            type="datetime-local"
            value={scheduledAt}
            onChange={(e) => setScheduledAt(e.target.value)}
            required
            className="input-field"
          />
        </div>

        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Interview Type</label>
            <select
              value={interviewType}
              onChange={(e) => setInterviewType(e.target.value)}
              className="input-field"
            >
              <option value="ONLINE">Online</option>
              <option value="IN_PERSON">In Person</option>
              <option value="PHONE">Phone</option>
            </select>
          </div>
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Duration (mins)</label>
            <input
              type="number"
              min="15"
              max="480"
              value={durationMinutes}
              onChange={(e) => setDurationMinutes(e.target.value)}
              required
              className="input-field"
            />
          </div>
        </div>

        <div>
          <label className="mb-1 block text-xs font-semibold text-slate-700">
            Meeting Link / Venue / Phone Details
          </label>
          <input
            type="text"
            placeholder="https://meet.google.com/... or Office Address"
            value={meetingDetails}
            onChange={(e) => setMeetingDetails(e.target.value)}
            required
            className="input-field"
          />
        </div>

        {isReschedule && (
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Reason (Optional)</label>
            <input
              type="text"
              placeholder="Panel availability updated"
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              className="input-field"
            />
          </div>
        )}

        <div className="flex justify-end gap-2 pt-2">
          <button type="button" onClick={onClose} className="btn-secondary">
            Cancel
          </button>
          <button type="submit" disabled={submitting} className="btn-primary">
            {submitting ? 'Saving...' : isReschedule ? 'Confirm Reschedule' : 'Schedule Interview'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
