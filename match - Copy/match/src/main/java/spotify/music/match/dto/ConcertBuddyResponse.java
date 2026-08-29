package spotify.music.match.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConcertBuddyResponse {

    private String userId;
    private String displayName;
    private String imageUrl;
    private String country;
    private double matchPercentage;
    private List<String> reasons;
}
