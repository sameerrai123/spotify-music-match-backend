package spotify.music.match.config;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import spotify.music.match.security.JwtUtil;

/*
our websocket controller not accept norml authentication parameter
so we connect our authentication jwt service with webscoket controller
using this class and then can take auth parameter
 */
@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor
        implements ChannelInterceptor {

    private final JwtUtil jwtUtil;

    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel
    ) {

        StompHeaderAccessor accessor =
                StompHeaderAccessor.wrap(message);

        System.out.println(
                "🔥 COMMAND = " + accessor.getCommand()
        );

        System.out.println(
                "🔥 USER BEFORE = " + accessor.getUser()
        );

        // CONNECT
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            String authorization =
                    accessor.getFirstNativeHeader("Authorization");

            if (authorization == null ||
                    !authorization.startsWith("Bearer ")) {

                throw new IllegalArgumentException(
                        "Missing WebSocket Authorization token"
                );
            }

            String token = authorization.substring(7);

            if (!jwtUtil.isTokenValid(token)) {
                throw new IllegalArgumentException(
                        "Invalid WebSocket token"
                );
            }

            String email = jwtUtil.extractEmail(token);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            java.util.Collections.emptyList()
                    );

            // Attach authentication to STOMP accessor
            accessor.setUser(authentication);

            // 🔥 Store authentication in WebSocket session
            accessor.getSessionAttributes().put(
                    "AUTHENTICATION",
                    authentication
            );

            System.out.println(
                    "✅ USER ATTACHED = " + email
            );
        }

        // For SUBSCRIBE / SEND / etc.
        else {

            Object authentication =
                    accessor.getSessionAttributes()
                            .get("AUTHENTICATION");

            if (authentication instanceof Authentication) {

                accessor.setUser(
                        (Authentication) authentication
                );

                System.out.println(
                        "✅ RESTORED USER = " +
                                ((Authentication) authentication).getName()
                );
            }
        }

        System.out.println(
                "🔥 USER AFTER = " + accessor.getUser()
        );

        /*
        VERY IMPORTANT:

        We modified the STOMP accessor using setUser().
        Therefore we must return a NEW message containing
        the modified accessor.

        If we return the original message:
            controller receives principal = null

        If we return the rebuilt message:
            controller receives principal = Ram@gmail.com
         */
        return MessageBuilder
                .createMessage(
                        message.getPayload(),
                        accessor.getMessageHeaders()
                );
    }
}


/*
Why are we doing this?

When the frontend connects:

/ws

it sends something like:

CONNECT
Authorization: Bearer eyJhbGciOi...

Our interceptor catches that:

WebSocket CONNECT
        ↓
WebSocketAuthInterceptor
        ↓
Get Authorization header
        ↓
Extract JWT
        ↓
Validate JWT
        ↓
Get email from JWT
        ↓
Create Authentication
        ↓
Attach Authentication to STOMP session
        ↓
SUBSCRIBE / SEND
        ↓
Restore Authentication
        ↓
ChatWebSocketController
 */


/*
IMPORTANT:

The authentication is stored inside the WebSocket session:

"AUTHENTICATION"

So every new STOMP message can restore the
authenticated user.

CONNECT
   ↓
JWT
   ↓
Authentication
   ↓
WebSocket Session
   ↓
SUBSCRIBE
   ↓
Restore Authentication
   ↓
SEND
   ↓
Restore Authentication
   ↓
Controller Principal
 */