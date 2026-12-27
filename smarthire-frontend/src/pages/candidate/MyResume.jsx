import { useEffect, useState } from 'react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';
import ResumeUploadCard from '../../components/candidate/ResumeUploadCard';
import candidateService from '../../services/candidateService';
import { extractErrorMessage } from '../../services/api';

export default function MyResume() {
  const [resume, setResume] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadResume() {
      try {
        const profile = await candidateService.getProfile();
        if (active) setResume(profile.activeResume);
      } catch (err) {
        if (active) setError(extractErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadResume();
    return () => {
      active = false;
    };
  }, []);

  return (
    <DashboardLayout title="My Resume" subtitle="Manage the PDF resume attached to your applications">
      {error && <AlertBanner message={error} onClose={() => setError('')} />}
      {loading ? (
        <Loader />
      ) : (
        <ResumeUploadCard activeResume={resume} onUploaded={(saved) => setResume(saved)} />
      )}
    </DashboardLayout>
  );
}
