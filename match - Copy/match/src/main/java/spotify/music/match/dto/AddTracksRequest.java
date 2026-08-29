package spotify.music.match.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddTracksRequest {

    @NotEmpty(message = "Tracks list cannot be empty")
    private List<String> tracks;
}
