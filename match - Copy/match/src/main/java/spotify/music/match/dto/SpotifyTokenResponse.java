
package spotify.music.match.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SpotifyTokenResponse {

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("token_type")
    private String tokenType;

    @JsonProperty("expires_in")
    private Integer expiresIn;

    @JsonProperty("refresh_token")
    private String refreshToken;

    private String scope;
}


/*
Java Standard: Uses camelCase (e.g., refreshToken).JSON Standard: API responses commonly use snake_case (e.g., "refresh_token").


 Spotify returns:

{
  "access_token": "..."
}

But our Java field is:

private String accessToken;
 @JsonProperty("access_token") tells Jackson:

"access_token" from JSON → accessToken in Java.
 */