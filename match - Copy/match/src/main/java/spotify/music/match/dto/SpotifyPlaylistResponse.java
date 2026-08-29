package spotify.music.match.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SpotifyPlaylistResponse {

    private String id;

    private String name;

    private Boolean collaborative;

   @JsonProperty("public")
    private Boolean isPublic;
}