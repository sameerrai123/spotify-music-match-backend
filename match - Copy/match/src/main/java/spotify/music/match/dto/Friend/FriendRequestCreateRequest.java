package spotify.music.match.dto.Friend;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FriendRequestCreateRequest {

    @NotBlank(message = "Receiver ID is required")
    private String receiverId;
}