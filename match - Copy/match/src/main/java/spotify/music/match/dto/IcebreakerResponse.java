package spotify.music.match.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IcebreakerResponse {

    private String targetUserId;
    private String icebreaker;
    private List<String> sharedArtists;
    private List<String> sharedGenres;
    private List<String> sharedTracks;
}
