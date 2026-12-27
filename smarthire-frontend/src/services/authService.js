import api from './api';

const authService = {
  async registerCandidate(payload) {
    const res = await api.post('/auth/register/candidate', payload);
    return res.data.data;
  },

  async registerRecruiter(payload) {
    const res = await api.post('/auth/register/recruiter', payload);
    return res.data.data;
  },

  async login(payload) {
    const res = await api.post('/auth/login', payload);
    return res.data.data;
  },

  async logout() {
    const res = await api.post('/auth/logout');
    return res.data;
  },

  async forgotPassword(email) {
    const res = await api.post('/auth/forgot-password', { email });
    return res.data;
  },

  async resetPassword(token, newPassword) {
    const res = await api.post('/auth/reset-password', { token, newPassword });
    return res.data;
  },

  async getCurrentUser() {
    const res = await api.get('/auth/me');
    return res.data.data;
  },
};

export default authService;
