package spotify.music.match.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import spotify.music.match.config.SpotifyProperties;
import spotify.music.match.dto.*;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.enums.SyncStatus;
import spotify.music.match.repository.UserMusicRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.SpotifyService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SpotifyServiceImpl implements SpotifyService {

    @Autowired
    private SpotifyProperties spotifyProperties;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMusicRepository userMusicRepository;

    @Override
    public String getAuthorizationUrl() {

        return UriComponentsBuilder
                .fromHttpUrl("https://accounts.spotify.com/authorize")   //spotify login page

                .queryParam(
                        "client_id",
                        spotifyProperties.getClientId()   //which application is requesting login?  spotify gave client id to ur app ("This login request is coming from the MusicMatch application (Client ID: abc123xyz)." ,,Without the client_id, Spotify wouldn't know which application is requesting permission, so it would reject the request.)
                )

                .queryParam(
                        "response_type",
                        "code"
                )

                .queryParam(
                        "redirect_uri",
                        spotifyProperties.getRedirectUri()  //After login, where should Spotify send the user?  above code i.e. authorization code will be attached with this url and then redirect
                )

                .queryParam(
                        "scope",
                        "user-read-email user-read-private user-top-read playlist-read-private"
                )  //These are permissions.

                .build()
                .toUriString();
    }


    @Override
    public SpotifyTokenResponse exchangeCodeForAccessToken(String code) {

        String tokenUrl =
                "https://accounts.spotify.com/api/token";  //spotify token api endpoint

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_FORM_URLENCODED    //I'm sending Form Data  ,  NOT JSON

        );

        MultiValueMap<String, String> body =
                new LinkedMultiValueMap<>();  //creates request body

        body.add(
                "grant_type",
                "authorization_code"
        );

        body.add(
                "code",
                code
        );

        body.add(
                "redirect_uri",
                spotifyProperties.getRedirectUri()
        );

        body.add(
                "client_id",
                spotifyProperties.getClientId()
        );

        body.add(
                "client_secret",
                spotifyProperties.getClientSecret()
        );

        //combines header and body in single value request
        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);  //body is actual data we are sending and headers is extra info along with body

        ResponseEntity<SpotifyTokenResponse> response =
                restTemplate.postForEntity(   //postforEntitiy means sending post request to

                        tokenUrl,
                        request,
                        SpotifyTokenResponse.class  //response ko iss class ke format me convert kardo
                );

        return response
                .getBody()
                ;

    }

    @Override
    public SpotifyProfileResponse getCurrentUser(String accessToken) {

        String profileUrl =
                "https://api.spotify.com/v1/me";

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(accessToken);

        HttpEntity<Void> request =
                new HttpEntity<>(headers);

        ResponseEntity<SpotifyProfileResponse> response =
                restTemplate.exchange(
                        profileUrl,
                        HttpMethod.GET,
                        request,
                        SpotifyProfileResponse.class
                );

        return response.getBody();
    }

/*
Spotify Profile
      ↓
Find User
      ↓
Create/update User
      ↓
MongoDB
 */

    @Override
    public User saveOrUpdateSpotifyUser(
            SpotifyProfileResponse profile) {

        User user = userRepository
                .findBySpotifyId(profile.getId())
                .orElseGet(User::new);

        user.setSpotifyId(profile.getId());
        user.setDisplayName(profile.getDisplayName());
        user.setEmail(profile.getEmail());
        user.setCountry(profile.getCountry());

        if (profile.getImages() != null &&
                !profile.getImages().isEmpty()) {

            user.setImageUrl(
                    profile.getImages().get(0).getUrl()
            );
        }

        return userRepository.save(user);
    }

    @Override
    public List<SpotifyArtistResponse> getTopArtists(String accessToken) {

        String artistsUrl =
                "https://api.spotify.com/v1/me/top/artists";  //spotify artist api url

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(accessToken);

        HttpEntity<Void> request =
                new HttpEntity<>(headers);

        ResponseEntity<SpotifyTopArtistsResponse> response =
                restTemplate.exchange(
                        artistsUrl,
                        HttpMethod.GET,
                        request,
                        SpotifyTopArtistsResponse.class
                );

        return response
                .getBody()
                .getItems();
    }


    @Override
    public List<SpotifyTrackResponse> getTopTracks(
            String accessToken) {

        String tracksUrl =
                "https://api.spotify.com/v1/me/top/tracks";

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(accessToken);

        HttpEntity<Void> request =
                new HttpEntity<>(headers);

        ResponseEntity<SpotifyTopTracksResponse> response =
                restTemplate.exchange(
                        tracksUrl,
                        HttpMethod.GET,
                        request,
                        SpotifyTopTracksResponse.class
                );

        return response
                .getBody()
                .getItems();
    }

    // =====================================================
    // 7. SAVE ALL MUSIC DATA ONCE
    // =====================================================



    @Override
    public void saveSpotifyTokens(
            User user,
            SpotifyTokenResponse tokenResponse) {

        user.setSpotifyAccessToken(
                tokenResponse.getAccessToken()
        );

        if (tokenResponse.getRefreshToken() != null) {

            user.setSpotifyRefreshToken(
                    tokenResponse.getRefreshToken()
            );
        }

        user.setSpotifyTokenExpiresAt(
                LocalDateTime.now()
                        .plusSeconds(
                                tokenResponse.getExpiresIn()
                        )
        );

        userRepository.save(user);
    }

    @Override
    public SpotifyTokenResponse refreshAccessToken(
            String refreshToken) {

        String tokenUrl =
                "https://accounts.spotify.com/api/token";

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_FORM_URLENCODED
        );

        MultiValueMap<String, String> body =
                new LinkedMultiValueMap<>();

        body.add(
                "grant_type",
                "refresh_token"
        );

        body.add(
                "refresh_token",
                refreshToken
        );

        body.add(
                "client_id",
                spotifyProperties.getClientId()
        );

        body.add(
                "client_secret",
                spotifyProperties.getClientSecret()
        );

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);

        ResponseEntity<SpotifyTokenResponse> response =
                restTemplate.postForEntity(
                        tokenUrl,
                        request,
                        SpotifyTokenResponse.class
                );

        return response.getBody();
    }

    @Override
    public String getValidAccessToken(User user) {

        // Access token is still valid
        if (user.getSpotifyTokenExpiresAt() != null
                && LocalDateTime.now()
                .isBefore(user.getSpotifyTokenExpiresAt())) {

            return user.getSpotifyAccessToken();
        }

        // Access token expired
        SpotifyTokenResponse tokenResponse =
                refreshAccessToken(
                        user.getSpotifyRefreshToken()
                );

        // Save new access token
        user.setSpotifyAccessToken(
                tokenResponse.getAccessToken()
        );

        // Calculate new expiry time
        user.setSpotifyTokenExpiresAt(
                LocalDateTime.now()
                        .plusSeconds(
                                tokenResponse.getExpiresIn()
                        )
        );

        // Spotify may not send a new refresh token
        if (tokenResponse.getRefreshToken() != null) {

            user.setSpotifyRefreshToken(
                    tokenResponse.getRefreshToken()
            );
        }

        userRepository.save(user);

        return user.getSpotifyAccessToken();
    }

    @Override
    public void syncSpotifyData(User user) {

        UserMusic userMusic = userMusicRepository
                .findByUserId(user.getId())
                .orElseGet(UserMusic::new);

        try {

            String accessToken =
                    getValidAccessToken(user);

            // Artists
            List<SpotifyArtistResponse> artists =
                    getTopArtists(accessToken);

            // Tracks
            List<SpotifyTrackResponse> tracks =
                    getTopTracks(accessToken);

            // Playlists
            List<SpotifyPlaylistResponse> playlists =
                    getAllUserPlaylists(accessToken);


            // =========================
            // Convert artists
            // =========================

            List<String> topArtists =
                    artists.stream()
                            .map(SpotifyArtistResponse::getName)
                            .toList();


            // =========================
            // Convert tracks
            // =========================

            List<String> topTracks =
                    tracks.stream()
                            .map(SpotifyTrackResponse::getName)
                            .toList();


            // =========================
            // Extract genres
            // =========================

            List<String> genres =
                    artists.stream()
                            .filter(artist ->
                                    artist.getGenres() != null)
                            .flatMap(artist ->
                                    artist.getGenres().stream())
                            .distinct()
                            .toList();


            // =========================
            // Extract playlists
            // =========================

            List<String> playlistNames =
                    playlists
                            .stream()
                            .map(
                                    SpotifyPlaylistResponse::getName
                            )
                            .toList();


            // =========================
            // Set UserMusic
            // =========================

            userMusic.setUserId(user.getId());

            userMusic.setTopArtists(topArtists);

            userMusic.setTopTracks(topTracks);

            userMusic.setGenres(genres);

            userMusic.setPlaylists(playlistNames);

            userMusic.setPlaylistCount(
                    playlists.size()
            );


            // =========================
            // Sync information
            // =========================

            userMusic.setLastSyncedAt(
                    LocalDateTime.now()
            );

            userMusic.setSyncStatus(
                    SyncStatus.SUCCESS
            );


            // ONE MongoDB save
            userMusicRepository.save(userMusic);

        } catch (Exception e) {

            userMusic.setUserId(user.getId());

            userMusic.setSyncStatus(
                    SyncStatus.FAILED
            );

            userMusicRepository.save(userMusic);

            throw new RuntimeException(
                    "Spotify synchronization failed",
                    e
            );
        }
    }





    @Override
    public List<SpotifyPlaylistResponse> getAllUserPlaylists(
            String accessToken) {

        List<SpotifyPlaylistResponse> allPlaylists =
                new ArrayList<>();

        String nextUrl =
                "https://api.spotify.com/v1/me/playlists?limit=50";

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(accessToken);

        while (nextUrl != null) {

            HttpEntity<Void> request =
                    new HttpEntity<>(headers);

            ResponseEntity<SpotifyPlaylistResponsePage> response =
                    restTemplate.exchange(
                            nextUrl,
                            HttpMethod.GET,
                            request,
                            SpotifyPlaylistResponsePage.class
                    );

            SpotifyPlaylistResponsePage page =
                    response.getBody();

            if (page == null) {
                break;
            }

            if (page.getItems() != null) {

                allPlaylists.addAll(
                        page.getItems()
                );
            }

            nextUrl = page.getNext();
        }

        return allPlaylists;
    }

}

/*
What is @RequestParam("code")?

When Spotify redirects:

http://localhost:8080/api/spotify/callback?code=AQD8dhh73...

Spring automatically extracts:

String code = "AQD8dhh73..."

So now your backend has the Authorization Code.
 */


/*
Authorization URL
        ↓
User clicks ALLOW
        ↓
Authorization Code
        ↓
Access Token
        ↓
Call Spotify APIs
        ↓
Spotify checks scopes
        ↓
Returns only the data allowed by those scopes
 */


/*
Key takeaway
Authorization Code = one-time temporary code used only to obtain an access token.
Access Token = credential used to call Spotify APIs.
Scopes = permissions attached to the access token that determine what Spotify data your backend is allowed to access.
 */


/*
accessToken
    ↓
headers.setBearerAuth(accessToken)
    ↓
Authorization: Bearer <accessToken>
    ↓
HttpEntity
    ↓
RestTemplate.exchange()
    ↓
GET /v1/me
    ↓
Spotify
    ↓
JSON profile
    ↓
SpotifyProfileResponse


 */

/*
Spotify Login
      ↓
Authorization Code
      ↓
POST /api/token
      ↓
┌───────────────────────────┐
│ access_token              │
│ refresh_token             │
│ expires_in                │
└───────────────────────────┘
      ↓
SpotifyTokenResponse
      ↓
Find/Create User
      ↓
Save OAuth credentials
      ↓
MongoDB User
      │
      ├── spotifyAccessToken
      ├── spotifyRefreshToken
      └── spotifyTokenExpiresAt

      then

      Access Token
      ↓
Spotify APIs
      ↓
Token expires
      ↓
Refresh Token
      ↓
Spotify /api/token
      ↓
NEW Access Token
      ↓
Continue Spotify API calls
 */


/*
flow after syncspotifydata

User
 ↓
JWT authentication
 ↓
POST /api/spotify/sync
 ↓
syncSpotifyData(user)
 ↓
getValidAccessToken()
 ↓
 ┌───────────────┐
 │ Token valid?  │
 └───────┬───────┘
      YES│   │NO
         ↓   ↓
       use  refresh
            ↓
        new token
            ↓
     Spotify APIs
       ↓       ↓
    Artists   Tracks
       \       /
        \     /
         UserMusic
            ↓
       ONE MongoDB save
 */