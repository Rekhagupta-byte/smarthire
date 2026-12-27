import { Link } from 'react-router-dom';
import { Building2, Calendar, IndianRupee, MapPin } from 'lucide-react';
import { formatDate, formatEnumLabel, formatSalaryRange } from '../../utils/formatters';

export default function JobCard({ job }) {
  return (
    <div className="card flex flex-col justify-between transition hover:border-indigo-300 hover:shadow-md">
      <div>
        <div className="flex items-start justify-between gap-3">
          <div>
            <Link
              to={`/jobs/${job.id}`}
              className="text-lg font-semibold text-slate-900 hover:text-indigo-600"
            >
              {job.title}
            </Link>
            <div className="mt-1 flex items-center gap-1.5 text-sm font-medium text-slate-600">
              <Building2 className="h-4 w-4 text-slate-400" />
              <span>{job.companyName}</span>
            </div>
          </div>
          <span className="shrink-0 rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700">
            {formatEnumLabel(job.employmentType)}
          </span>
        </div>

        <p className="mt-3 line-clamp-2 text-sm text-slate-600">{job.description}</p>

        <div className="mt-4 flex flex-wrap gap-3 text-xs text-slate-600">
          <span className="inline-flex items-center gap-1">
            <MapPin className="h-3.5 w-3.5 text-slate-400" />
            {job.location}
          </span>
          <span className="inline-flex items-center gap-1">
            <IndianRupee className="h-3.5 w-3.5 text-slate-400" />
            {formatSalaryRange(job.minSalary, job.maxSalary)}
          </span>
          <span>
            Exp: {job.minExperience}–{job.maxExperience} yrs
          </span>
        </div>

        {job.skills?.length > 0 && (
          <div className="mt-4 flex flex-wrap gap-1.5">
            {job.skills.slice(0, 5).map((skill) => (
              <span
                key={skill}
                className="rounded-md bg-slate-100 px-2 py-0.5 text-xs font-medium text-slate-700"
              >
                {skill}
              </span>
            ))}
          </div>
        )}
      </div>

      <div className="mt-5 flex items-center justify-between border-t border-slate-100 pt-3 text-xs text-slate-500">
        <span className="inline-flex items-center gap-1">
          <Calendar className="h-3.5 w-3.5" />
          Apply by {formatDate(job.applicationDeadline)}
        </span>
        <Link to={`/jobs/${job.id}`} className="font-semibold text-indigo-600 hover:underline">
          View Details &rarr;
        </Link>
      </div>
    </div>
  );
}
