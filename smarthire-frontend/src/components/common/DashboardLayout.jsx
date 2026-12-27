import Sidebar from './Sidebar';

export default function DashboardLayout({ title, subtitle, action, children }) {
  return (
    <div className="flex flex-col gap-6 md:flex-row">
      <Sidebar />
      <div className="min-w-0 flex-1 space-y-6">
        {(title || action) && (
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div>
              {title && <h1 className="text-2xl font-bold text-slate-900">{title}</h1>}
              {subtitle && <p className="mt-1 text-sm text-slate-500">{subtitle}</p>}
            </div>
            {action}
          </div>
        )}
        {children}
      </div>
    </div>
  );
}
