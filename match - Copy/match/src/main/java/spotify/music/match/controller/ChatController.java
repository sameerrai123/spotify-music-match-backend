package spotify.music.match.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import spotify.music.match.dto.Friend.ConversationResponse;
import spotify.music.match.dto.Friend.MessageResponse;
import spotify.music.match.service.ChatService;

import java.util.List;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    // =========================================================
    // 0. GET CONVERSATION LIST (sidebar preview)
    // =========================================================

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationResponse>> getConversations(
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        return ResponseEntity.ok(chatService.getConversations(userEmail));
    }

    // =========================================================
    // 1. GET CONVERSATION (with optional pagination)
    // =========================================================

    @GetMapping("/history/{otherUserId}")
    public ResponseEntity<List<MessageResponse>> getConversation(
            @PathVariable String otherUserId,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        if (page != null && size != null) {
            List<MessageResponse> messages = chatService.getConversation(userEmail, otherUserId, page, size);
            return ResponseEntity.ok(messages);
        }
        List<MessageResponse> messages = chatService.getConversation(userEmail, otherUserId);
        return ResponseEntity.ok(messages);
    }

    // =========================================================
    // 2. GET UNREAD MESSAGES
    // =========================================================

    @GetMapping("/unread")
    public ResponseEntity<List<MessageResponse>> getUnreadMessages(
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        List<MessageResponse> messages = chatService.getUnreadMessages(userEmail);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadCount(
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        return ResponseEntity.ok(chatService.getUnreadCount(userEmail));
    }

    // =========================================================
    // 3. MARK MESSAGE AS READ
    // =========================================================

    @PutMapping("/read/{messageId}")
    public ResponseEntity<MessageResponse> markAsRead(
            @PathVariable String messageId,
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        MessageResponse response = chatService.markAsRead(userEmail, messageId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/read/conversation/{otherUserId}")
    public ResponseEntity<List<MessageResponse>> markConversationAsRead(
            @PathVariable String otherUserId,
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        List<MessageResponse> responses = chatService.markConversationAsRead(userEmail, otherUserId);
        return ResponseEntity.ok(responses);
    }

    // =========================================================
    // 4. DELETE MESSAGE
    // =========================================================

    @DeleteMapping("/message/{messageId}")
    public ResponseEntity<String> deleteMessage(
            @PathVariable String messageId,
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        chatService.deleteMessage(userEmail, messageId);
        return ResponseEntity.ok("Message deleted successfully");
    }
}