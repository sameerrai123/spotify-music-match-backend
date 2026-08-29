package spotify.music.match.dto.Friend;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageResponse {

    private String id;

    private String senderId;

    private String receiverId;

    private String content;

    private boolean read;

    private LocalDateTime createdAt;
}