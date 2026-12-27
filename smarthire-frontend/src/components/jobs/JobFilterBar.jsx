import { Search, RotateCcw } from 'lucide-react';

export default function JobFilterBar({ filters, onChange, onReset }) {
  const handleField = (key) => (e) => {
    onChange({ ...filters, [key]: e.target.value });
  };

  return (
    <div className="card space-y-4">
      <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-6">
        <div className="relative lg:col-span-2">
          <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
          <input
            type="text"
            placeholder="Job title, company, keyword..."
            value={filters.keyword}
            onChange={handleField('keyword')}
            className="input-field pl-9"
          />
        </div>

        <input
          type="text"
          placeholder="Location (e.g. Bengaluru)"
          value={filters.location}
          onChange={handleField('location')}
          className="input-field"
        />

        <input
          type="text"
          placeholder="Skill (e.g. Java, React)"
          value={filters.skill}
          onChange={handleField('skill')}
          className="input-field"
        />

        <select
          value={filters.employmentType}
          onChange={handleField('employmentType')}
          className="input-field"
        >
          <option value="">All Job Types</option>
          <option value="FULL_TIME">Full Time</option>
          <option value="PART_TIME">Part Time</option>
          <option value="CONTRACT">Contract</option>
          <option value="INTERNSHIP">Internship</option>
          <option value="REMOTE">Remote</option>
        </select>

        <input
          type="number"
          min="0"
          placeholder="Your exp (years)"
          value={filters.experience}
          onChange={handleField('experience')}
          className="input-field"
        />
      </div>

      <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-100 pt-3">
        <div className="flex flex-wrap items-center gap-3">
          <input
            type="number"
            min="0"
            placeholder="Min salary (INR/yr)"
            value={filters.minSalary}
            onChange={handleField('minSalary')}
            className="input-field w-44"
          />
          <select
            value={`${filters.sortBy}:${filters.sortDir}`}
            onChange={(e) => {
              const [sortBy, sortDir] = e.target.value.split(':');
              onChange({ ...filters, sortBy, sortDir });
            }}
            className="input-field w-44"
          >
            <option value="postedAt:desc">Newest First</option>
            <option value="maxSalary:desc">Highest Salary</option>
            <option value="applicationDeadline:asc">Deadline Soonest</option>
          </select>
        </div>

        <button type="button" onClick={onReset} className="btn-secondary px-3 py-1.5 text-xs">
          <RotateCcw className="h-3.5 w-3.5" />
          Reset Filters
        </button>
      </div>
    </div>
  );
}
