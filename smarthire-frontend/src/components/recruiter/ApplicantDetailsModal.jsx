import { useEffect, useState } from 'react';
import Modal from '../common/Modal';
import Loader from '../common/Loader';
import AlertBanner from '../common/AlertBanner';
import recruiterService from '../../services/recruiterService';
import { extractErrorMessage } from '../../services/api';

export default function ApplicantDetailsModal({ isOpen, onClose, candidateId }) {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!isOpen || !candidateId) return;
    let active = true;
    async function loadProfile() {
      setLoading(true);
      setError('');
      try {
        const data = await recruiterService.getApplicantProfile(candidateId);
        if (active) setProfile(data);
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
  }, [isOpen, candidateId]);

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="Candidate Profile" maxWidth="max-w-2xl">
      {loading ? (
        <Loader label="Loading candidate profile..." />
      ) : error ? (
        <AlertBanner message={error} />
      ) : profile ? (
        <div className="space-y-4 text-sm">
          <div>
            <h4 className="text-lg font-bold text-slate-900">{profile.fullName}</h4>
            <p className="text-slate-600">{profile.headline || 'Candidate'}</p>
            <p className="mt-1 text-xs text-slate-500">
              {profile.email} {profile.phone ? `• ${profile.phone}` : ''}{' '}
              {profile.location ? `• ${profile.location}` : ''} • {profile.totalExperienceYears} yrs exp
            </p>
          </div>

          {profile.summary && (
            <div>
              <h5 className="font-semibold text-slate-800">Summary</h5>
              <p className="mt-1 text-slate-600">{profile.summary}</p>
            </div>
          )}

          {profile.skills?.length > 0 && (
            <div>
              <h5 className="font-semibold text-slate-800">Skills</h5>
              <div className="mt-1.5 flex flex-wrap gap-1.5">
                {profile.skills.map((skill) => (
                  <span key={skill} className="rounded bg-indigo-50 px-2.5 py-0.5 text-xs font-medium text-indigo-700">
                    {skill}
                  </span>
                ))}
              </div>
            </div>
          )}

          {profile.education?.length > 0 && (
            <div>
              <h5 className="font-semibold text-slate-800">Education</h5>
              <ul className="mt-1 space-y-1 text-slate-600">
                {profile.education.map((edu, idx) => (
                  <li key={idx}>
                    {edu.degree} — {edu.institution} ({edu.year})
                  </li>
                ))}
              </ul>
            </div>
          )}

          {profile.workExperience?.length > 0 && (
            <div>
              <h5 className="font-semibold text-slate-800">Work Experience</h5>
              <ul className="mt-1 space-y-1 text-slate-600">
                {profile.workExperience.map((exp, idx) => (
                  <li key={idx}>
                    {exp.role} at {exp.company} ({exp.years})
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>
      ) : null}
    </Modal>
  );
}
