package spotify.music.match.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import spotify.music.match.dto.ConcertBuddyResponse;
import spotify.music.match.dto.ConcertRequest;
import spotify.music.match.dto.ConcertResponse;
import spotify.music.match.dto.UserProfileResponse;
import spotify.music.match.service.ConcertService;

import java.util.List;

@RestController
@RequestMapping("/api/concerts")
@RequiredArgsConstructor
public class ConcertController {

    private final ConcertService concertService;

    @PostMapping
    public ResponseEntity<ConcertResponse> createConcert(
            @Valid @RequestBody ConcertRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(concertService.createConcert(request));
    }

    @GetMapping
    public ResponseEntity<List<ConcertResponse>> getAllConcerts(
            @RequestParam(value = "search", required = false) String search,
            Authentication authentication
    ) {
        String userEmail = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(concertService.getAllConcerts(search, userEmail));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConcertResponse> getConcertById(
            @PathVariable String id,
            Authentication authentication
    ) {
        String userEmail = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(concertService.getConcertById(id, userEmail));
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<String> joinConcert(
            @PathVariable String id,
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        concertService.joinConcert(userEmail, id);
        return ResponseEntity.ok("Joined concert successfully");
    }

    @DeleteMapping("/{id}/leave")
    public ResponseEntity<String> leaveConcert(
            @PathVariable String id,
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        concertService.leaveConcert(userEmail, id);
        return ResponseEntity.ok("Left concert successfully");
    }

    @GetMapping("/{id}/attendees")
    public ResponseEntity<List<UserProfileResponse>> getAttendees(
            @PathVariable String id
    ) {
        return ResponseEntity.ok(concertService.getConcertAttendees(id));
    }

    @GetMapping("/{id}/buddies")
    public ResponseEntity<List<ConcertBuddyResponse>> getConcertBuddies(
            @PathVariable String id,
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        return ResponseEntity.ok(concertService.getConcertBuddies(userEmail, id));
    }
}
