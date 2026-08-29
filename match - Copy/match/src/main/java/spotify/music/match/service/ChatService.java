package spotify.music.match.service;

import spotify.music.match.dto.Friend.ConversationResponse;
import spotify.music.match.dto.Friend.MessageResponse;
import spotify.music.match.dto.Friend.MessageSendRequest;

import java.util.List;

public interface ChatService {

    List<ConversationResponse> getConversations(
            String userEmail
    );

    MessageResponse sendMessage(
            String senderEmail,
            MessageSendRequest request
    );

    List<MessageResponse> getConversation(
            String userEmail,
            String otherUserId
    );

    List<MessageResponse> getUnreadMessages(
            String userEmail
    );

    MessageResponse markAsRead(
            String userEmail,
            String messageId
    );

    List<MessageResponse> getConversation(
            String userEmail,
            String otherUserId,
            int page,
            int size
    );

    void deleteMessage(
            String userEmail,
            String messageId
    );

    long getUnreadCount(
            String userEmail
    );

    List<MessageResponse> markConversationAsRead(
            String userEmail,
            String otherUserId
    );
}