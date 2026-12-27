import api from './api';

const recruiterService = {
  async createCompany(payload) {
    const res = await api.post('/recruiters/company', payload);
    return res.data.data;
  },

  async getCompany() {
    const res = await api.get('/recruiters/company');
    return res.data.data;
  },

  async updateCompany(payload) {
    const res = await api.put('/recruiters/company', payload);
    return res.data.data;
  },

  async getStats() {
    const res = await api.get('/recruiters/stats');
    return res.data.data;
  },

  async getApplicantProfile(candidateId) {
    const res = await api.get(`/recruiters/candidates/${candidateId}`);
    return res.data.data;
  },
};

export default recruiterService;
