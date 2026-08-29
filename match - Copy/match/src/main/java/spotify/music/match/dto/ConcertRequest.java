package spotify.music.match.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConcertRequest {

    @NotBlank(message = "Concert name is required")
    private String concertName;

    @NotBlank(message = "Artist name is required")
    private String artistName;

    private String venue;
    private String city;
    private LocalDateTime eventDate;
    private Double latitude;
    private Double longitude;
}
