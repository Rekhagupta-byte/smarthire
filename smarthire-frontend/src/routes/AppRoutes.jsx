import { Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from '../components/common/ProtectedRoute';

import Home from '../pages/public/Home';
import Login from '../pages/public/Login';
import Register from '../pages/public/Register';
import ForgotPassword from '../pages/public/ForgotPassword';
import ResetPassword from '../pages/public/ResetPassword';
import JobDetails from '../pages/public/JobDetails';

import CandidateDashboard from '../pages/candidate/CandidateDashboard';
import CandidateProfile from '../pages/candidate/CandidateProfile';
import MyResume from '../pages/candidate/MyResume';
import MyApplications from '../pages/candidate/MyApplications';
import MyInterviews from '../pages/candidate/MyInterviews';

import RecruiterDashboard from '../pages/recruiter/RecruiterDashboard';
import CompanyProfile from '../pages/recruiter/CompanyProfile';
import ManageJobs from '../pages/recruiter/ManageJobs';
import CreateJob from '../pages/recruiter/CreateJob';
import Applicants from '../pages/recruiter/Applicants';
import ManageInterviews from '../pages/recruiter/ManageInterviews';

import AdminDashboard from '../pages/admin/AdminDashboard';
import ManageUsers from '../pages/admin/ManageUsers';
import ManageCompanies from '../pages/admin/ManageCompanies';
import ManagePlatformJobs from '../pages/admin/ManagePlatformJobs';

export default function AppRoutes() {
  return (
    <Routes>
      {/* Public Routes */}
      <Route path="/" element={<Home />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/forgot-password" element={<ForgotPassword />} />
      <Route path="/reset-password" element={<ResetPassword />} />
      <Route path="/jobs/:jobId" element={<JobDetails />} />

      {/* Candidate Routes */}
      <Route
        path="/candidate/dashboard"
        element={<ProtectedRoute allowedRoles={['CANDIDATE']}><CandidateDashboard /></ProtectedRoute>}
      />
      <Route
        path="/candidate/profile"
        element={<ProtectedRoute allowedRoles={['CANDIDATE']}><CandidateProfile /></ProtectedRoute>}
      />
      <Route
        path="/candidate/resume"
        element={<ProtectedRoute allowedRoles={['CANDIDATE']}><MyResume /></ProtectedRoute>}
      />
      <Route
        path="/candidate/applications"
        element={<ProtectedRoute allowedRoles={['CANDIDATE']}><MyApplications /></ProtectedRoute>}
      />
      <Route
        path="/candidate/interviews"
        element={<ProtectedRoute allowedRoles={['CANDIDATE']}><MyInterviews /></ProtectedRoute>}
      />

      {/* Recruiter Routes */}
      <Route
        path="/recruiter/dashboard"
        element={<ProtectedRoute allowedRoles={['RECRUITER']}><RecruiterDashboard /></ProtectedRoute>}
      />
      <Route
        path="/recruiter/company"
        element={<ProtectedRoute allowedRoles={['RECRUITER']}><CompanyProfile /></ProtectedRoute>}
      />
      <Route
        path="/recruiter/jobs"
        element={<ProtectedRoute allowedRoles={['RECRUITER']}><ManageJobs /></ProtectedRoute>}
      />
      <Route
        path="/recruiter/jobs/create"
        element={<ProtectedRoute allowedRoles={['RECRUITER']}><CreateJob /></ProtectedRoute>}
      />
      <Route
        path="/recruiter/jobs/:jobId/edit"
        element={<ProtectedRoute allowedRoles={['RECRUITER']}><CreateJob /></ProtectedRoute>}
      />
      <Route
        path="/recruiter/jobs/:jobId/applicants"
        element={<ProtectedRoute allowedRoles={['RECRUITER']}><Applicants /></ProtectedRoute>}
      />
      <Route
        path="/recruiter/interviews"
        element={<ProtectedRoute allowedRoles={['RECRUITER']}><ManageInterviews /></ProtectedRoute>}
      />

      {/* Administrator Routes */}
      <Route
        path="/admin/dashboard"
        element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminDashboard /></ProtectedRoute>}
      />
      <Route
        path="/admin/users"
        element={<ProtectedRoute allowedRoles={['ADMIN']}><ManageUsers /></ProtectedRoute>}
      />
      <Route
        path="/admin/companies"
        element={<ProtectedRoute allowedRoles={['ADMIN']}><ManageCompanies /></ProtectedRoute>}
      />
      <Route
        path="/admin/jobs"
        element={<ProtectedRoute allowedRoles={['ADMIN']}><ManagePlatformJobs /></ProtectedRoute>}
      />

      {/* Fallback */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
