package spotify.music.match.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchRecommendationResponse {

    private String userId;

    private String displayName;

    private String profileImage;

    private double totalScore;

    private List<String> reasons;

}