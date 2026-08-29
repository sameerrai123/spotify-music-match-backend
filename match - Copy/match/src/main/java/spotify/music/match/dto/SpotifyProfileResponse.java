package spotify.music.match.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class SpotifyProfileResponse {

    private String id;

    @JsonProperty("display_name")
    private String displayName;

    private String email;

    private String country;

    private List<SpotifyImage> images;
}