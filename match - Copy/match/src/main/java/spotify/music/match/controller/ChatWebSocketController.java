package spotify.music.match.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import spotify.music.match.dto.Friend.MessageResponse;
import spotify.music.match.dto.Friend.MessageSendRequest;
import spotify.music.match.service.ChatService;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final ChatService chatService;

    private final SimpMessagingTemplate messagingTemplate;
    // It lets our server choose exactly where to send the message.


    @MessageMapping("/chat")
    public void sendMessage(
            @Payload MessageSendRequest request,
            Principal principal
    ) {

        System.out.println("🔥🔥 CHAT CONTROLLER REACHED 🔥🔥");


        if (principal == null || principal.getName() == null) {
            throw new IllegalArgumentException("Unauthenticated STOMP message request");
        }

        // Check authenticated user
        System.out.println(
                "🔥 PRINCIPAL = " + principal
        );

        String senderEmail = principal.getName();

        System.out.println(
                "🔥 SENDER EMAIL = " + senderEmail
        );


        // Check received request
        System.out.println(
                "🔥 RECEIVER ID = " + request.getReceiverId()
        );

        System.out.println(
                "🔥 MESSAGE = " + request.getContent()
        );


        // Call service
        System.out.println(
                "➡️ CALLING CHAT SERVICE..."
        );

        MessageResponse response =
                chatService.sendMessage(
                        senderEmail,
                        request
                );


        System.out.println(
                "✅ CHAT SERVICE COMPLETED"
        );


        // Send message to receiver's topic
        String destination =
                "/topic/chat/" + request.getReceiverId();

        System.out.println(
                "📡 SENDING TO = " + destination
        );

        messagingTemplate.convertAndSend(
                destination,
                response
        );

        System.out.println(
                "✅ MESSAGE SENT TO WEBSOCKET TOPIC"
        );
    }
}


/*
WebSocket messages don't automatically give us a normal Authentication parameter in the same simple way.

So before we finalize this controller, we need to connect WebSocket authentication with your existing JWT authentication.
 */


/*
Frontend
   ↓
/ws
   ↓
WebSocket
   ↓
/app/chat
   ↓
ChatWebSocketController
   ↓
ChatService.sendMessage()
   ↓
MessageRepository
   ↓
MongoDB


but we still need
JWT
 ↓
WebSocket
 ↓
identify current user
 ↓
senderId
 */


/*
Final flow:

Frontend
   ↓
STOMP CONNECT
   ↓
JWT
   ↓
WebSocketAuthInterceptor
   ↓
Authentication
   ↓
ChatWebSocketController
   ↓
Principal.getName()
   ↓
senderEmail
   ↓
ChatService
   ↓
senderEmail → MongoDB User ID
   ↓
MessageRepository.save()
   ↓
MongoDB
   ↓
SimpMessagingTemplate
   ↓
/topic/chat/{receiverId}
   ↓
Receiver
*/