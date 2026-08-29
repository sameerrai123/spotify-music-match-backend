package spotify.music.match.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import spotify.music.match.dto.Friend.FriendRequestCreateRequest;
import spotify.music.match.dto.Friend.FriendRequestResponse;
import spotify.music.match.dto.Friend.FriendSuggestionResponse;
import spotify.music.match.service.FriendService;

import java.util.List;

@RestController
@RequestMapping("/friend")
@RequiredArgsConstructor
public class FriendController {

    private final FriendService friendService;

    @PostMapping("/request")
    public ResponseEntity<FriendRequestResponse> sendRequest(
            Authentication authentication,
            @Valid @RequestBody FriendRequestCreateRequest request
    ) {

        String senderEmail = authentication.getName();

        return ResponseEntity.ok(
                friendService.sendRequest(senderEmail, request)
        );
    }

    @PutMapping("/request/{requestId}/accept")
    public ResponseEntity<FriendRequestResponse> acceptRequest(
            Authentication authentication,
            @PathVariable String requestId
    ) {

        String receiverEmail = authentication.getName();

        return ResponseEntity.ok(
                friendService.acceptRequest(
                        receiverEmail,
                        requestId
                )
        );
    }

    @PutMapping("/request/{requestId}/reject")
    public ResponseEntity<FriendRequestResponse> rejectRequest(
            Authentication authentication,
            @PathVariable String requestId
    ) {

        String receiverEmail = authentication.getName();

        return ResponseEntity.ok(
                friendService.rejectRequest(
                        receiverEmail,
                        requestId
                )
        );
    }

    @GetMapping("/requests/pending")
    public ResponseEntity<List<FriendRequestResponse>> getPendingRequests(
            Authentication authentication
    ) {

        String receiverEmail = authentication.getName();

        return ResponseEntity.ok(
                friendService.getPendingRequests(receiverEmail)
        );
    }

    @GetMapping("/requests/sent")
    public ResponseEntity<List<FriendRequestResponse>> getSentRequests(
            Authentication authentication
    ) {

        String senderEmail = authentication.getName();

        return ResponseEntity.ok(
                friendService.getSentRequests(senderEmail)
        );
    }

    @PutMapping("/request/{requestId}/cancel")
    public ResponseEntity<FriendRequestResponse> cancelRequest(
            Authentication authentication,
            @PathVariable String requestId
    ) {
        String senderEmail = authentication.getName();
        return ResponseEntity.ok(
                friendService.cancelRequest(senderEmail, requestId)
        );
    }

    @DeleteMapping("/{friendUserId}")
    public ResponseEntity<String> removeFriend(
            Authentication authentication,
            @PathVariable String friendUserId
    ) {
        String userEmail = authentication.getName();
        friendService.removeFriend(userEmail, friendUserId);
        return ResponseEntity.ok("Friend removed successfully");
    }

    @GetMapping
    public ResponseEntity<List<FriendRequestResponse>> getFriends(
            Authentication authentication
    ) {

        String userEmail = authentication.getName();

        return ResponseEntity.ok(
                friendService.getFriends(userEmail)
        );
    }

    @GetMapping("/suggestions")
    public ResponseEntity<List<FriendSuggestionResponse>> getSuggestions(
            Authentication authentication
    ) {

        String userEmail = authentication.getName();

        return ResponseEntity.ok(
                friendService.getSuggestions(userEmail)
        );
    }
}


/*
The only important change was that authentication.getName() gives us the email, while our FriendRequest stores MongoDB user IDs.

So we convert email → user ID.

Authentication
      ↓
authentication.getName()
      ↓
"Ram@gmail.com"          ← email
      ↓
UserRepository.findByEmail()
      ↓
"6a7ffdd83aed4e2daa66085e"   ← actual User ID
      ↓
FriendRequest.senderId
 */