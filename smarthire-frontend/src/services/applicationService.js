import api from './api';

const applicationService = {
  async apply(payload) {
    const res = await api.post('/applications', payload);
    return res.data.data;
  },

  async getMyApplications(page = 0, size = 10) {
    const res = await api.get('/applications/my', { params: { page, size } });
    return res.data.data;
  },

  async withdraw(applicationId) {
    const res = await api.patch(`/applications/${applicationId}/withdraw`);
    return res.data.data;
  },

  async getApplicationsForJob(jobId, params = {}) {
    const cleanParams = Object.fromEntries(
      Object.entries(params).filter(([, value]) => value !== '' && value !== null && value !== undefined)
    );
    const res = await api.get(`/applications/job/${jobId}`, { params: cleanParams });
    return res.data.data;
  },

  async updateStatus(applicationId, status, remarks = '') {
    const res = await api.patch(`/applications/${applicationId}/status`, { status, remarks });
    return res.data.data;
  },

  async getHistory(applicationId) {
    const res = await api.get(`/applications/${applicationId}/history`);
    return res.data.data;
  },
};

export default applicationService;
