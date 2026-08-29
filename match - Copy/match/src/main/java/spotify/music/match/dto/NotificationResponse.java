package spotify.music.match.dto;

import lombok.*;
import spotify.music.match.enums.NotificationType;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {

    private String id;
    private String userId;
    private String senderId;
    private String senderDisplayName;
    private String title;
    private String message;
    private NotificationType type;
    private boolean read;
    private String relatedEntityId;
    private LocalDateTime createdAt;
}
