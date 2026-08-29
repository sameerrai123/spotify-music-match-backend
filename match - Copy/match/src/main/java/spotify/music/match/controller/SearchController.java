package spotify.music.match.controller;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import spotify.music.match.dto.ConcertResponse;
import spotify.music.match.dto.UserProfileResponse;
import spotify.music.match.service.ConcertService;
import spotify.music.match.service.UserService;

import java.util.List;

/**
 * Single "search everything" endpoint backing the frontend's Discover page.
 * Combines the existing user-search and concert-search logic rather than
 * duplicating it.
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final UserService userService;
    private final ConcertService concertService;

    @GetMapping
    public ResponseEntity<GlobalSearchResponse> search(
            @RequestParam("query") String query,
            Authentication authentication
    ) {
        String userEmail = authentication != null ? authentication.getName() : null;

        List<UserProfileResponse> users = userService.searchUsers(query);
        List<ConcertResponse> concerts = concertService.getAllConcerts(query, userEmail);

        return ResponseEntity.ok(
                GlobalSearchResponse.builder()
                        .users(users)
                        .concerts(concerts)
                        .build()
        );
    }

    @Getter
    @Builder
    public static class GlobalSearchResponse {
        private List<UserProfileResponse> users;
        private List<ConcertResponse> concerts;
    }
}
