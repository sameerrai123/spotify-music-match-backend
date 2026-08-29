package spotify.music.match.dto.Friend;

import lombok.*;

import java.time.LocalDateTime;

/**
 * One row in the "Conversations" sidebar on the Messages page: the other
 * participant plus a preview of the most recent message. Field names match
 * what the frontend chat page already reads (userId, displayName,
 * profileImage, lastMessage, unreadCount, updatedAt).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversationResponse {

    private String userId;

    private String displayName;

    private String profileImage;

    private String lastMessage;

    private long unreadCount;

    private LocalDateTime updatedAt;
}
