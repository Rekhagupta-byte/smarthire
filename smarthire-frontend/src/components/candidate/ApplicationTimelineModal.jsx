import { useEffect, useState } from 'react';
import Modal from '../common/Modal';
import Loader from '../common/Loader';
import StatusBadge from '../common/StatusBadge';
import AlertBanner from '../common/AlertBanner';
import applicationService from '../../services/applicationService';
import { extractErrorMessage } from '../../services/api';
import { formatDateTime } from '../../utils/formatters';

export default function ApplicationTimelineModal({ application, isOpen, onClose }) {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!isOpen || !application) return;
    let active = true;
    async function loadHistory() {
      setLoading(true);
      setError('');
      try {
        const data = await applicationService.getHistory(application.id);
        if (active) setHistory(data);
      } catch (err) {
        if (active) setError(extractErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadHistory();
    return () => {
      active = false;
    };
  }, [isOpen, application]);

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={application ? `Status History — ${application.jobTitle}` : 'Application History'}
    >
      {loading ? (
        <Loader label="Loading timeline..." />
      ) : error ? (
        <AlertBanner message={error} />
      ) : (
        <div className="space-y-4">
          {history.map((item) => (
            <div key={item.id} className="relative border-l-2 border-indigo-200 pl-4">
              <span className="absolute -left-[7px] top-1.5 h-3 w-3 rounded-full bg-indigo-600" />
              <div className="flex flex-wrap items-center gap-2">
                {item.previousStatus && (
                  <>
                    <StatusBadge status={item.previousStatus} />
                    <span className="text-xs text-slate-400">&rarr;</span>
                  </>
                )}
                <StatusBadge status={item.newStatus} />
              </div>
              <p className="mt-1 text-xs text-slate-500">
                Updated by <span className="font-medium text-slate-700">{item.changedByName}</span> (
                {item.changedByRole}) &bull; {formatDateTime(item.changedAt)}
              </p>
              {item.remarks && (
                <p className="mt-1 rounded bg-slate-50 px-2.5 py-1.5 text-xs text-slate-700">
                  {item.remarks}
                </p>
              )}
            </div>
          ))}
        </div>
      )}
    </Modal>
  );
}
