package spotify.music.match.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NearbyUserResponse {

    private String userId;
    private String displayName;
    private String imageUrl;
    private String country;
    private Double latitude;
    private Double longitude;
    private Double distanceKm;
    private Double matchPercentage;
    private List<String> sharedReasons;
}
