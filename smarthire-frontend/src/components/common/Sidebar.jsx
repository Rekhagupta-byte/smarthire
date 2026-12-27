import { NavLink } from 'react-router-dom';
import {
  Briefcase,
  Building2,
  Calendar,
  FileText,
  LayoutDashboard,
  PlusCircle,
  ShieldCheck,
  UserCircle,
  Users,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

const MENU_BY_ROLE = {
  CANDIDATE: [
    { to: '/candidate/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/candidate/profile', label: 'My Profile', icon: UserCircle },
    { to: '/candidate/resume', label: 'My Resume', icon: FileText },
    { to: '/candidate/applications', label: 'My Applications', icon: Briefcase },
    { to: '/candidate/interviews', label: 'My Interviews', icon: Calendar },
  ],
  RECRUITER: [
    { to: '/recruiter/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/recruiter/company', label: 'Company Profile', icon: Building2 },
    { to: '/recruiter/jobs', label: 'Manage Jobs', icon: Briefcase },
    { to: '/recruiter/jobs/create', label: 'Post New Job', icon: PlusCircle },
    { to: '/recruiter/interviews', label: 'Manage Interviews', icon: Calendar },
  ],
  ADMIN: [
    { to: '/admin/dashboard', label: 'Overview', icon: LayoutDashboard },
    { to: '/admin/users', label: 'Manage Users', icon: Users },
    { to: '/admin/companies', label: 'Companies', icon: Building2 },
    { to: '/admin/jobs', label: 'Platform Jobs', icon: ShieldCheck },
  ],
};

export default function Sidebar() {
  const { role } = useAuth();
  const links = MENU_BY_ROLE[role] || [];

  return (
    <aside className="w-full shrink-0 md:w-60">
      <div className="card p-3">
        <p className="mb-2 px-3 text-xs font-semibold uppercase tracking-wider text-slate-400">
          {role} Portal
        </p>
        <nav className="flex flex-row gap-1 overflow-x-auto md:flex-col">
          {links.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                className={({ isActive }) =>
                  `flex shrink-0 items-center gap-2.5 rounded-lg px-3 py-2 text-sm font-medium transition ${
                    isActive
                      ? 'bg-indigo-50 text-indigo-700'
                      : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'
                  }`
                }
              >
                <Icon className="h-4 w-4" />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>
      </div>
    </aside>
  );
}
