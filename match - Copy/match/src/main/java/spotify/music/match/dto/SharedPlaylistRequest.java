package spotify.music.match.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SharedPlaylistRequest {

    @NotBlank(message = "Playlist name is required")
    private String name;

    private String description;
}
