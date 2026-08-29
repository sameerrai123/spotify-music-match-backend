package spotify.music.match.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "spotify")
@Getter
@Setter
public class SpotifyProperties {

    private String clientId;

    private String clientSecret;

    private String redirectUri;
}
/*
Frontend
    ↓
Authorization URL (Spotify Login)
    ↓
User logs in + clicks Allow
    ↓
Spotify redirects to
http://localhost:8080/api/spotify/callback?code=...
    ↓
Backend callback method receives the Authorization Code
    ↓
Backend sends:
Authorization Code + Client ID + Client Secret
to Spotify's Token API
    ↓
Spotify returns Access Token
    ↓
Backend calls Spotify APIs
Authorization: Bearer <access_token>
    ↓
Spotify verifies the token
    ↓
Returns Profile, Top Artists, Top Tracks, etc.


The redirect URL is the backend endpoint that receives the authorization code, not the access token.
Your backend then exchanges that authorization code for an access token by calling Spotify's Token API.
 */
