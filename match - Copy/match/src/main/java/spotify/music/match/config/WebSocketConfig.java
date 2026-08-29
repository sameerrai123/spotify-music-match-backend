package spotify.music.match.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker  //WebSocket configuration. This creates the real-time communication channel for chat.
@RequiredArgsConstructor
public class WebSocketConfig
        implements WebSocketMessageBrokerConfigurer {
 private final  WebSocketAuthInterceptor webSocketAuthInterceptor;
    @Override
    public void configureMessageBroker(  //setijng broker in path ot receive msg
            MessageBrokerRegistry config
    ) {

        // Where clients subscribe to receive messages
        config.enableSimpleBroker("/topic");   //msg coming from server

        // Prefix for messages sent from client to server
        config.setApplicationDestinationPrefixes("/app");   //msg going to server
    }

    @Override
    public void registerStompEndpoints(
            StompEndpointRegistry registry  //stopm is simple messsaging or text protocal which provides connect , send and other features
    ) {
//both users connect to this stomp end point and frontend also connct with backend server at this end pojnt so both messages passes from this server as both user from frontedn will send msg to this end pont first then it will pass to server
        // WebSocket connection endpoint
        //// Clients establish a WebSocket connection through /ws.
        //// STOMP messages are then exchanged over that WebSocket connection.
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*");
    }

//connect webscoket config to websocket interceptor
    @Override
    public void configureClientInboundChannel(
            ChannelRegistration registration
    ) {


        registration.interceptors(
                webSocketAuthInterceptor
        );
    }
}


/*
STOMP is being used on top of WebSocket here. It gives us a simple messaging structure such as:

/app/chat
/topic/chat/{userId}

instead of manually handling raw WebSocket frames.
 */

/*
WebSocket message( webscoket config)
       ↓
Inbound channel
       ↓
WebSocketAuthInterceptor
       ↓
JWT validation
       ↓
Controller
 */


/*
final flow
Frontend
   │
   │ CONNECT /ws
   │ Authorization: Bearer JWT
   ▼
WebSocketAuthInterceptor
   │
   ▼
Existing JwtUtil
   │
   ├── validate token
   └── extract email
          │
          ▼
   Authentication
          │
          ▼
ChatWebSocketController
          │
          ▼
ChatService
          │
          ▼
MongoDB
 */