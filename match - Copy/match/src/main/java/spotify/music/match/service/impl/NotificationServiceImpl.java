package spotify.music.match.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import spotify.music.match.dto.NotificationResponse;
import spotify.music.match.entity.Notification;
import spotify.music.match.entity.User;
import spotify.music.match.enums.NotificationType;
import spotify.music.match.exception.UserNotFoundException;
import spotify.music.match.repository.NotificationRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.NotificationService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public NotificationResponse createAndSendNotification(
            String targetUserId,
            String senderId,
            String title,
            String message,
            NotificationType type,
            String relatedEntityId
    ) {
        String senderDisplayName = null;
        if (senderId != null) {
            senderDisplayName = userRepository.findById(senderId)
                    .map(User::getDisplayName)
                    .orElse(null);
        }

        Notification notification = Notification.builder()
                .userId(targetUserId)
                .senderId(senderId)
                .senderDisplayName(senderDisplayName)
                .title(title)
                .message(message)
                .type(type)
                .read(false)
                .relatedEntityId(relatedEntityId)
                .build();

        Notification saved = notificationRepository.save(notification);
        NotificationResponse response = mapToResponse(saved);

        // Real-time delivery via existing STOMP WebSocket topic
        try {
            String destination = "/topic/notifications/" + targetUserId;
            messagingTemplate.convertAndSend(destination, response);
        } catch (Exception e) {
            System.err.println("Failed to send real-time WebSocket notification: " + e.getMessage());
        }

        return response;
    }

    @Override
    public List<NotificationResponse> getUserNotifications(String userEmail) {
        User user = getRequiredUser(userEmail);
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return notifications.stream().map(this::mapToResponse).toList();
    }

    @Override
    public long getUnreadCount(String userEmail) {
        User user = getRequiredUser(userEmail);
        return notificationRepository.countByUserIdAndReadFalse(user.getId());
    }

    @Override
    public NotificationResponse markAsRead(String userEmail, String notificationId) {
        User user = getRequiredUser(userEmail);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));

        if (!notification.getUserId().equals(user.getId())) {
            throw new IllegalStateException("Unauthorized to modify this notification");
        }

        notification.setRead(true);
        Notification saved = notificationRepository.save(notification);
        return mapToResponse(saved);
    }

    @Override
    public void markAllAsRead(String userEmail) {
        User user = getRequiredUser(userEmail);
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalse(user.getId());
        for (Notification n : unread) {
            n.setRead(true);
        }
        notificationRepository.saveAll(unread);
    }

    private User getRequiredUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .senderId(notification.getSenderId())
                .senderDisplayName(notification.getSenderDisplayName())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .read(notification.isRead())
                .relatedEntityId(notification.getRelatedEntityId())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
