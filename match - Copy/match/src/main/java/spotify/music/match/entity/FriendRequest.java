package spotify.music.match.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import spotify.music.match.enums.FriendRequestStatus;

import java.time.LocalDateTime;

@Document(collection = "friend_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndex(
        name = "unique_friend_request",
        def = "{'senderId': 1, 'receiverId': 1}",
        unique = true
)
public class FriendRequest {

    @Id
    private String id;

    // User who sends the request
    private String senderId;

    // User who receives the request
    private String receiverId;

    // PENDING / ACCEPTED / REJECTED
    private FriendRequestStatus status;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}