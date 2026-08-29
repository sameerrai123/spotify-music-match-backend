package spotify.music.match.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import spotify.music.match.dto.*;
import spotify.music.match.service.SharedPlaylistService;

import java.util.List;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class SharedPlaylistController {

    private final SharedPlaylistService playlistService;

    @PostMapping
    public ResponseEntity<SharedPlaylistResponse> createPlaylist(
            Authentication authentication,
            @Valid @RequestBody SharedPlaylistRequest request
    ) {
        String email = authentication.getName();
        return ResponseEntity.status(HttpStatus.CREATED).body(playlistService.createPlaylist(email, request));
    }

    @GetMapping
    public ResponseEntity<List<SharedPlaylistResponse>> getUserPlaylists(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(playlistService.getUserPlaylists(email));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SharedPlaylistResponse> getPlaylistById(
            Authentication authentication,
            @PathVariable String id
    ) {
        String email = authentication.getName();
        return ResponseEntity.ok(playlistService.getPlaylistById(email, id));
    }

    @PostMapping("/{id}/collaborators")
    public ResponseEntity<SharedPlaylistResponse> addCollaborator(
            Authentication authentication,
            @PathVariable String id,
            @Valid @RequestBody InviteCollaboratorRequest request
    ) {
        String email = authentication.getName();
        return ResponseEntity.ok(playlistService.addCollaborator(email, id, request));
    }

    @PostMapping("/{id}/tracks")
    public ResponseEntity<SharedPlaylistResponse> addTracks(
            Authentication authentication,
            @PathVariable String id,
            @Valid @RequestBody AddTracksRequest request
    ) {
        String email = authentication.getName();
        return ResponseEntity.ok(playlistService.addTracks(email, id, request));
    }

    @DeleteMapping("/{id}/tracks")
    public ResponseEntity<SharedPlaylistResponse> removeTrack(
            Authentication authentication,
            @PathVariable String id,
            @RequestParam("track") String trackName
    ) {
        String email = authentication.getName();
        return ResponseEntity.ok(playlistService.removeTrack(email, id, trackName));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePlaylist(
            Authentication authentication,
            @PathVariable String id
    ) {
        String email = authentication.getName();
        playlistService.deletePlaylist(email, id);
        return ResponseEntity.ok("Playlist deleted successfully");
    }
}
