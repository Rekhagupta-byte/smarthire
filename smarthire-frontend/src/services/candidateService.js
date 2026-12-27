import api from './api';

const candidateService = {
  async getProfile() {
    const res = await api.get('/candidates/profile');
    return res.data.data;
  },

  async updateProfile(payload) {
    const res = await api.put('/candidates/profile', payload);
    return res.data.data;
  },

  async uploadResume(file) {
    const formData = new FormData();
    formData.append('file', file);
    const res = await api.post('/candidates/resume', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return res.data.data;
  },

  async getActiveResume() {
    const res = await api.get('/candidates/resume');
    return res.data.data;
  },

  async downloadResume(resumeId, fallbackFileName = 'resume.pdf') {
    const res = await api.get(`/candidates/resume/${resumeId}/download`, {
      responseType: 'blob',
    });
    const disposition = res.headers['content-disposition'];
    let filename = fallbackFileName;
    if (disposition) {
      const match = disposition.match(/filename="?([^"]+)"?/);
      if (match?.[1]) {
        filename = match[1];
      }
    }
    const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
};

export default candidateService;
