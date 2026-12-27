import api from './api';

const jobService = {
  async searchJobs(params = {}) {
    const cleanParams = Object.fromEntries(
      Object.entries(params).filter(([, value]) => value !== '' && value !== null && value !== undefined)
    );
    const res = await api.get('/jobs', { params: cleanParams });
    return res.data.data;
  },

  async getJobById(jobId) {
    const res = await api.get(`/jobs/${jobId}`);
    return res.data.data;
  },

  async getMyPostedJobs(params = {}) {
    const res = await api.get('/jobs/recruiter/my-jobs', { params });
    return res.data.data;
  },

  async createJob(payload) {
    const res = await api.post('/jobs', payload);
    return res.data.data;
  },

  async updateJob(jobId, payload) {
    const res = await api.put(`/jobs/${jobId}`, payload);
    return res.data.data;
  },

  async closeJob(jobId) {
    const res = await api.patch(`/jobs/${jobId}/close`);
    return res.data.data;
  },

  async deleteJob(jobId) {
    const res = await api.delete(`/jobs/${jobId}`);
    return res.data;
  },
};

export default jobService;
