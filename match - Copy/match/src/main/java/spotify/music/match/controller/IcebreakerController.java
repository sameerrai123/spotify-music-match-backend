package spotify.music.match.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import spotify.music.match.dto.IcebreakerResponse;
import spotify.music.match.service.IcebreakerService;

@RestController
@RequestMapping("/api/icebreaker")
@RequiredArgsConstructor
public class IcebreakerController {

    private final IcebreakerService icebreakerService;

    @PostMapping("/{targetUserId}")
    public ResponseEntity<IcebreakerResponse> generate(
            Authentication authentication,
            @PathVariable String targetUserId
    ) {
        String userEmail = authentication.getName();
        return ResponseEntity.ok(
                icebreakerService.generateIcebreaker(userEmail, targetUserId)
        );
    }
}
