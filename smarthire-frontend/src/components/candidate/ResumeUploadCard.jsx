import { useState } from 'react';
import { Download, FileText, Upload } from 'lucide-react';
import candidateService from '../../services/candidateService';
import { extractErrorMessage } from '../../services/api';
import { validatePdfFile } from '../../utils/validators';
import { formatDateTime, formatFileSize } from '../../utils/formatters';
import AlertBanner from '../common/AlertBanner';

export default function ResumeUploadCard({ activeResume, onUploaded }) {
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleFileChange = async (e) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    const validationErr = validatePdfFile(file);
    if (validationErr) {
      setError(validationErr);
      setSuccess('');
      return;
    }

    setUploading(true);
    setError('');
    setSuccess('');
    try {
      const saved = await candidateService.uploadResume(file);
      setSuccess('PDF resume uploaded successfully.');
      onUploaded?.(saved);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setUploading(false);
    }
  };

  const handleDownload = async () => {
    if (!activeResume) return;
    try {
      await candidateService.downloadResume(activeResume.id, activeResume.originalFileName);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <div className="card space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h3 className="text-base font-semibold text-slate-900">Resume (PDF Only, Max 5MB)</h3>
          <p className="text-xs text-slate-500">
            Your active resume is attached automatically when you apply for jobs.
          </p>
        </div>

        <label className="btn-primary cursor-pointer">
          <Upload className="h-4 w-4" />
          <span>{uploading ? 'Uploading...' : activeResume ? 'Replace Resume' : 'Upload PDF'}</span>
          <input
            type="file"
            accept="application/pdf,.pdf"
            onChange={handleFileChange}
            disabled={uploading}
            className="hidden"
          />
        </label>
      </div>

      {error && <AlertBanner type="error" message={error} onClose={() => setError('')} />}
      {success && <AlertBanner type="success" message={success} onClose={() => setSuccess('')} />}

      {activeResume ? (
        <div className="flex flex-wrap items-center justify-between gap-3 rounded-lg border border-slate-200 bg-slate-50 p-4">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-indigo-100 text-indigo-700">
              <FileText className="h-5 w-5" />
            </div>
            <div>
              <p className="text-sm font-semibold text-slate-900">{activeResume.originalFileName}</p>
              <p className="text-xs text-slate-500">
                {formatFileSize(activeResume.fileSizeBytes)} &bull; Uploaded{' '}
                {formatDateTime(activeResume.uploadedAt)}
              </p>
            </div>
          </div>

          <button type="button" onClick={handleDownload} className="btn-secondary px-3 py-1.5 text-xs">
            <Download className="h-4 w-4" />
            Download PDF
          </button>
        </div>
      ) : (
        <p className="rounded-lg border border-dashed border-slate-300 p-4 text-center text-sm text-slate-500">
          No resume uploaded yet. Upload your PDF resume before applying for jobs.
        </p>
      )}
    </div>
  );
}
