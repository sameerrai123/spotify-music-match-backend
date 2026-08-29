package spotify.music.match.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InviteCollaboratorRequest {

    @NotBlank(message = "Collaborator user ID or email is required")
    private String collaboratorIdentifier;
}
