package spotify.music.match.service;

import spotify.music.match.dto.*;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;

import java.util.List;

public interface SpotifyService {

    String getAuthorizationUrl();
    SpotifyTokenResponse exchangeCodeForAccessToken(String code);
    SpotifyProfileResponse getCurrentUser(String accessToken);
    User saveOrUpdateSpotifyUser(SpotifyProfileResponse profile);
    List<SpotifyArtistResponse> getTopArtists(String accessToken);

    List<SpotifyTrackResponse> getTopTracks(String accessToken);



    void saveSpotifyTokens(
            User user,
            SpotifyTokenResponse tokenResponse
    );

    SpotifyTokenResponse refreshAccessToken(
            String refreshToken
    );

    String getValidAccessToken(User user);

    void syncSpotifyData(User user);



    List<SpotifyPlaylistResponse> getAllUserPlaylists(
            String accessToken
    );

}


/*
Authorization Code
        ↓
Create POST Body  (sening sensitive data so using post and sending in body)
        ↓
POST https://accounts.spotify.com/api/token
        ↓
Spotify verifies:
✓ Client ID
✓ Client Secret
✓ Redirect URI
✓ Authorization Code
        ↓
Returns SpotifyTokenResponse
        ↓
Extract Access Token
 */

/*
Authorization Code
       ↓
Token Endpoint
       ↓
Access Token + Refresh Token
       ↓
Access Token → Spotify APIs
       ↓
Access Token expires
       ↓
Refresh Token
       ↓
Spotify Token Endpoint
       ↓
NEW Access Token
       ↓
Continue using Spotify APIs


The refresh token acts like:

"Spotify, this user already authorized my application. Give me a new access token."

Access Token
→ used to access Spotify APIs

Refresh Token
→ used to obtain a new access token
 */