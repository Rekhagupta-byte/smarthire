import api from './api';

const adminService = {
  async getDashboardStats() {
    const res = await api.get('/admin/dashboard');
    return res.data.data;
  },

  async getUsers(params = {}) {
    const cleanParams = Object.fromEntries(
      Object.entries(params).filter(([, value]) => value !== '' && value !== null && value !== undefined)
    );
    const res = await api.get('/admin/users', { params: cleanParams });
    return res.data.data;
  },

  async updateUserStatus(userId, active) {
    const res = await api.patch(`/admin/users/${userId}/status`, { active });
    return res.data.data;
  },

  async getCompanies(page = 0, size = 15) {
    const res = await api.get('/admin/companies', { params: { page, size } });
    return res.data.data;
  },

  async getJobs(params = {}) {
    const cleanParams = Object.fromEntries(
      Object.entries(params).filter(([, value]) => value !== '' && value !== null && value !== undefined)
    );
    const res = await api.get('/admin/jobs', { params: cleanParams });
    return res.data.data;
  },

  async getApplications(params = {}) {
    const cleanParams = Object.fromEntries(
      Object.entries(params).filter(([, value]) => value !== '' && value !== null && value !== undefined)
    );
    const res = await api.get('/admin/applications', { params: cleanParams });
    return res.data.data;
  },
};

export default adminService;
