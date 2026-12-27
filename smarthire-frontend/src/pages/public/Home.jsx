import { useEffect, useState } from 'react';
import jobService from '../../services/jobService';
import { extractErrorMessage } from '../../services/api';
import { useDebounce } from '../../hooks/useDebounce';
import { usePagination } from '../../hooks/usePagination';
import JobFilterBar from '../../components/jobs/JobFilterBar';
import JobCard from '../../components/jobs/JobCard';
import Pagination from '../../components/common/Pagination';
import Loader from '../../components/common/Loader';
import AlertBanner from '../../components/common/AlertBanner';

const INITIAL_FILTERS = {
  keyword: '',
  location: '',
  skill: '',
  employmentType: '',
  experience: '',
  minSalary: '',
  sortBy: 'postedAt',
  sortDir: 'desc',
};

export default function Home() {
  const [filters, setFilters] = useState(INITIAL_FILTERS);
  const debouncedFilters = useDebounce(filters, 350);
  const { page, size, setPage, resetPage } = usePagination(9);

  const [jobsData, setJobsData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadJobs() {
      setLoading(true);
      setError('');
      try {
        const data = await jobService.searchJobs({
          ...debouncedFilters,
          page,
          size,
        });
        if (active) setJobsData(data);
      } catch (err) {
        if (active) setError(extractErrorMessage(err));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadJobs();
    return () => {
      active = false;
    };
  }, [debouncedFilters, page, size]);

  const handleFilterChange = (nextFilters) => {
    setFilters(nextFilters);
    resetPage();
  };

  const handleReset = () => {
    setFilters(INITIAL_FILTERS);
    resetPage();
  };

  return (
    <div className="space-y-6">
      <section className="rounded-2xl bg-gradient-to-r from-indigo-700 via-indigo-600 to-violet-600 px-6 py-10 text-white shadow-lg sm:px-10">
        <h1 className="text-3xl font-extrabold tracking-tight sm:text-4xl">
          Find Your Next Engineering Role on SmartHire
        </h1>
        <p className="mt-2 max-w-2xl text-sm text-indigo-100 sm:text-base">
          Explore verified openings, track every recruitment stage transparently, and manage
          interviews in one modern Applicant Tracking System.
        </p>
      </section>

      <JobFilterBar filters={filters} onChange={handleFilterChange} onReset={handleReset} />

      {error && <AlertBanner message={error} onClose={() => setError('')} />}

      {loading ? (
        <Loader label="Searching open positions..." />
      ) : jobsData?.content?.length > 0 ? (
        <>
          <div className="grid grid-cols-1 gap-5 md:grid-cols-2 lg:grid-cols-3">
            {jobsData.content.map((job) => (
              <JobCard key={job.id} job={job} />
            ))}
          </div>
          <Pagination
            page={jobsData.page}
            totalPages={jobsData.totalPages}
            totalElements={jobsData.totalElements}
            onPageChange={setPage}
          />
        </>
      ) : (
        <div className="card py-12 text-center">
          <p className="text-base font-semibold text-slate-800">No matching open jobs found</p>
          <p className="mt-1 text-sm text-slate-500">
            Try clearing some filters or searching for broader skills.
          </p>
        </div>
      )}
    </div>
  );
}
