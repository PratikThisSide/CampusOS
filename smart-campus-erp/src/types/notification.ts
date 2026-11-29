export type NotificationPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export type NotificationStatus = 'UNREAD' | 'READ' | 'DISMISSED';

export type NotificationType =
  | 'INTERVENTION_ASSIGNED'
  | 'INTERVENTION_ACKNOWLEDGEMENT_REQUIRED'
  | 'INTERVENTION_STARTED'
  | 'INTERVENTION_PROGRESS_UPDATE'
  | 'INTERVENTION_COMPLETED'
  | 'INTERVENTION_REASSESSMENT_REQUIRED'
  | 'INTERVENTION_RESOLVED'
  | 'INTERVENTION_ESCALATED'
  | 'INTERVENTION_OVERDUE'
  | 'INTERVENTION_CRITICAL_RISK'
  | 'INTERVENTION_REASSIGNMENT'
  | 'TIMETABLE_SUBSTITUTION'
  | 'TIMETABLE_CHANGE'
  | 'TIMETABLE_ROLLBACK'
  | 'ACADEMIC_ALERT'
  | 'ATTENDANCE_WARNING'
  | 'DOCUMENT_REQUEST'
  | 'SYSTEM_ALERT';

export interface Notification {
  id: string;
  recipientUserId?: string;
  recipientEmail?: string;
  recipientRole?: string;
  title: string;
  message: string;
  notificationType: NotificationType;
  priority: NotificationPriority;
  status: NotificationStatus;
  readAt?: string | null;
  dismissedAt?: string | null;
  interventionId?: string | null;
  eventId?: string | null;
  deepLink?: string | null;
  sourceEventType?: string | null;
  targetEntityType?: string;
  targetEntityId?: string;
  isRead: boolean;
  createdAt: string;
}

export interface NotificationPage {
  content: Notification[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

export interface UnreadCountResponse {
  unreadCount: number;
}
