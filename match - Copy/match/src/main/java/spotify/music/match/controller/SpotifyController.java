//This is the entry point of the OAuth flow.

package spotify.music.match.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import spotify.music.match.dto.SpotifyArtistResponse;
import spotify.music.match.dto.SpotifyProfileResponse;
import spotify.music.match.dto.SpotifyTokenResponse;
import spotify.music.match.dto.SpotifyTrackResponse;
import spotify.music.match.entity.User;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.SpotifyService;

import java.util.List;

@RestController
@RequestMapping("/api/spotify")
public class SpotifyController {

    @Autowired
    private SpotifyService spotifyService;

    @Autowired
    private UserRepository userRepository;
    @GetMapping("/login")
    public ResponseEntity<String> login() {

        String authorizationUrl =
                spotifyService.getAuthorizationUrl();

        return ResponseEntity.ok(authorizationUrl);

    }

    @GetMapping("/callback")
    public ResponseEntity<User> callback(
            @RequestParam("code") String code
    ) {

        // Authorization Code → Spotify Tokens
        SpotifyTokenResponse tokenResponse =
                spotifyService.exchangeCodeForAccessToken(code);

        // Access Token → Spotify Profile
        SpotifyProfileResponse profile =
                spotifyService.getCurrentUser(
                        tokenResponse.getAccessToken()
                );

        // Spotify Profile → Our User
        User user =
                spotifyService.saveOrUpdateSpotifyUser(
                        profile
                );

        // Save OAuth credentials
        spotifyService.saveSpotifyTokens(
                user,
                tokenResponse
        );

        return ResponseEntity.ok(user);
    }






    /*
    @RequestParam: Extracts values from the query string at the end of the URL (e.g., /users?role=admin). It filters or sorts resources.
     */

    @PostMapping("/sync")
    public ResponseEntity<String> syncSpotifyData(
            Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        spotifyService.syncSpotifyData(user);

        return ResponseEntity.ok(
                "Spotify data synced successfully"
        );
    }

}

/*
Authorization Code
        ↓
Access Token
        ↓
Spotify /v1/me
        ↓
SpotifyProfileResponse
        ↓
saveOrUpdateSpotifyUser()
        ↓
UserRepository
        ↓
MongoDB users document
 */


/*final architecture after sync

                 Spotify OAuth
                      │
                      ▼
              /api/spotify/login
                      │
                      ▼
                Spotify Login
                      │
                      ▼
             Authorization Code
                      │
                      ▼
             /api/spotify/callback
                      │
             ┌────────┴────────┐
             ▼                 ▼
       Access Token       Refresh Token
             │                 │
             ▼                 ▼
        Spotify APIs       Saved securely
             │
             ▼
            User
             │
             ▼
        MongoDB User


        Later: Sync
             │
             ▼
      JWT authenticated
             │
             ▼
       /api/spotify/sync
             │
             ▼
      getValidAccessToken()
             │
       ┌─────┴─────┐
       ▼           ▼
     valid       expired
       │           │
       │      refresh token
       │           │
       └─────┬─────┘
             ▼
       Spotify APIs
             │
             ▼
       UserMusic
             │
             ▼
      ONE MongoDB save

 */