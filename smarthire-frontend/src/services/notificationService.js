import api from './api';

const notificationService = {
  async getMyNotifications(page = 0, size = 15) {
    const res = await api.get('/notifications', { params: { page, size } });
    return res.data.data;
  },

  async getUnreadCount() {
    const res = await api.get('/notifications/unread-count');
    return res.data.data.unreadCount;
  },

  async markAsRead(notificationId) {
    const res = await api.patch(`/notifications/${notificationId}/read`);
    return res.data.data;
  },

  async markAllAsRead() {
    const res = await api.patch('/notifications/read-all');
    return res.data;
  },
};

export default notificationService;
