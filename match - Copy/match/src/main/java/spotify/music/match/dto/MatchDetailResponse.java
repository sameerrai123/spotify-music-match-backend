package spotify.music.match.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchDetailResponse {

    private String targetUserId;
    private String displayName;
    private String profileImage;
    private double matchPercentage;
    private List<String> reasons;
    private List<String> sharedArtists;
    private List<String> sharedGenres;
    private List<String> sharedTracks;
}
