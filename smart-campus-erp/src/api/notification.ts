import { api } from './client';
import type { Notification, NotificationPage, NotificationStatus, UnreadCountResponse } from '../types/notification';

export const notificationApi = {
  getMyNotifications: (page: number = 0, size: number = 10, status?: NotificationStatus) => {
    const params = new URLSearchParams();
    params.set('page', String(page));
    params.set('size', String(size));
    if (status) {
      params.set('status', status);
    }
    return api.request<NotificationPage>(`/notifications?${params.toString()}`);
  },

  getNotificationById: (id: string) =>
    api.request<Notification>(`/notifications/${id}`),

  getUnreadCount: () =>
    api.request<UnreadCountResponse>('/notifications/unread-count'),

  markAsRead: (id: string) =>
    api.request<{ message: string; id: string }>(`/notifications/${id}/read`, {
      method: 'PATCH',
    }),

  markAsDismissed: (id: string) =>
    api.request<{ message: string; id: string }>(`/notifications/${id}/dismiss`, {
      method: 'PATCH',
    }),

  markAllAsRead: () =>
    api.request<{ message: string }>('/notifications/read-all', {
      method: 'POST',
    }),
};
