package spotify.music.match.service;

import spotify.music.match.dto.NotificationResponse;
import spotify.music.match.enums.NotificationType;

import java.util.List;

public interface NotificationService {

    NotificationResponse createAndSendNotification(
            String targetUserId,
            String senderId,
            String title,
            String message,
            NotificationType type,
            String relatedEntityId
    );

    List<NotificationResponse> getUserNotifications(String userEmail);

    long getUnreadCount(String userEmail);

    NotificationResponse markAsRead(String userEmail, String notificationId);

    void markAllAsRead(String userEmail);
}
