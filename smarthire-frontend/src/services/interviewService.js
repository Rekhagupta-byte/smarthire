import api from './api';

const interviewService = {
  async schedule(payload) {
    const res = await api.post('/interviews', payload);
    return res.data.data;
  },

  async reschedule(interviewId, payload) {
    const res = await api.put(`/interviews/${interviewId}/reschedule`, payload);
    return res.data.data;
  },

  async cancel(interviewId, reason = '') {
    const res = await api.patch(`/interviews/${interviewId}/cancel`, null, {
      params: reason ? { reason } : {},
    });
    return res.data.data;
  },

  async submitFeedback(interviewId, payload) {
    const res = await api.patch(`/interviews/${interviewId}/feedback`, payload);
    return res.data.data;
  },

  async getMyCandidateInterviews(page = 0, size = 10) {
    const res = await api.get('/interviews/my', { params: { page, size } });
    return res.data.data;
  },

  async getMyRecruiterInterviews(params = {}) {
    const cleanParams = Object.fromEntries(
      Object.entries(params).filter(([, value]) => value !== '' && value !== null && value !== undefined)
    );
    const res = await api.get('/interviews/recruiter', { params: cleanParams });
    return res.data.data;
  },
};

export default interviewService;
