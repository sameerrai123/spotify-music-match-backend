package spotify.music.match.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import spotify.music.match.dto.MatchDetailResponse;
import spotify.music.match.dto.MatchRecommendationResponse;
import spotify.music.match.service.MatchService;

import java.util.List;

@RestController
@RequestMapping("/match")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @GetMapping("/recommendations")
    public ResponseEntity<List<MatchRecommendationResponse>> getRecommendedMatches(
            Authentication authentication
    ) {
        String userIdentifier = authentication.getName();
        List<MatchRecommendationResponse> recommendations =
                matchService.getRecommendedMatches(userIdentifier);
        return ResponseEntity.ok(recommendations);
    }

    @GetMapping("/user/{targetUserId}")
    public ResponseEntity<MatchDetailResponse> getMatchDetails(
            Authentication authentication,
            @PathVariable String targetUserId
    ) {
        String userIdentifier = authentication.getName();
        MatchDetailResponse matchDetail = matchService.getMatchDetails(userIdentifier, targetUserId);
        return ResponseEntity.ok(matchDetail);
    }

    @GetMapping("/{targetUserId}")
    public ResponseEntity<MatchDetailResponse> getMatchDetailsDirect(
            Authentication authentication,
            @PathVariable String targetUserId
    ) {
        String userIdentifier = authentication.getName();
        MatchDetailResponse matchDetail = matchService.getMatchDetails(userIdentifier, targetUserId);
        return ResponseEntity.ok(matchDetail);
    }
}