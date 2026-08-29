package spotify.music.match.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import spotify.music.match.enums.NotificationType;

import java.time.LocalDateTime;

@Document(collection = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    private String id;

    @Indexed
    private String userId;

    private String senderId;

    private String senderDisplayName;

    private String title;

    private String message;

    private NotificationType type;

    private boolean read;

    private String relatedEntityId;

    @CreatedDate
    private LocalDateTime createdAt;
}
