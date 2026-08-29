package spotify.music.match.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConcertResponse {

    private String id;
    private String concertName;
    private String artistName;
    private String venue;
    private String city;
    private LocalDateTime eventDate;
    private Double latitude;
    private Double longitude;
    private long attendeeCount;
    private boolean isAttending;
}
