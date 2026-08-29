package spotify.music.match.dto.Friend;

import lombok.*;
import spotify.music.match.enums.FriendRequestStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FriendRequestResponse {

    private String id;

    private String senderId;
    private String senderDisplayName;
    private String senderImageUrl;

    private String receiverId;
    private String receiverDisplayName;
    private String receiverImageUrl;

    private FriendRequestStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}