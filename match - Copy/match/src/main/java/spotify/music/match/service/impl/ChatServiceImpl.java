package spotify.music.match.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import spotify.music.match.dto.Friend.ConversationResponse;
import spotify.music.match.dto.Friend.MessageResponse;
import spotify.music.match.dto.Friend.MessageSendRequest;
import spotify.music.match.entity.Message;
import spotify.music.match.entity.User;
import spotify.music.match.repository.MessageRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.ChatService;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final spotify.music.match.service.NotificationService notificationService;


    // =========================================================
    // 1. SEND MESSAGE
    // =========================================================

    @Override
    public MessageResponse sendMessage(
            String senderEmail,
            MessageSendRequest request
    ) {

        System.out.println("🔥 CHAT SERVICE STARTED");

        // JWT email → actual MongoDB User ID
        String senderId =
                getUserIdFromEmail(senderEmail);

        String receiverId =
                request.getReceiverId();

        System.out.println("🔥 SENDER ID = " + senderId);
        System.out.println("🔥 RECEIVER ID = " + receiverId);
        System.out.println("🔥 CONTENT = " + request.getContent());


        // Cannot send message to yourself
        if (senderId.equals(receiverId)) {

            throw new IllegalArgumentException(
                    "You cannot send a message to yourself"
            );
        }


        // Check receiver exists
        userRepository.findById(receiverId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Receiver not found"
                        )
                );


        // Create message
        Message message =
                Message.builder()
                        .senderId(senderId)
                        .receiverId(receiverId)
                        .content(request.getContent())
                        .read(false)
                        .build();


        System.out.println("🔥 SAVING MESSAGE TO MONGODB");


        // Save in MongoDB
        Message saved =
                messageRepository.save(message);


        System.out.println("✅ MONGO SAVE SUCCESS");
        System.out.println("🔥 MESSAGE ID = " + saved.getId());
        System.out.println("🔥 SAVED SENDER = " + saved.getSenderId());
        System.out.println("🔥 SAVED RECEIVER = " + saved.getReceiverId());
        System.out.println("🔥 SAVED CONTENT = " + saved.getContent());

        try {
            User sender = userRepository.findById(senderId).orElse(null);
            String senderName = sender != null ? sender.getDisplayName() : "Someone";
            notificationService.createAndSendNotification(
                    receiverId,
                    senderId,
                    "New Message from " + senderName,
                    request.getContent(),
                    spotify.music.match.enums.NotificationType.NEW_MESSAGE,
                    saved.getId()
            );
        } catch (Exception ignored) {}

        return mapToResponse(saved);
    }


    // =========================================================
    // 2. GET CONVERSATION
    // =========================================================

    @Override
    public List<MessageResponse> getConversation(
            String userEmail,
            String otherUserId
    ) {

        String userId =
                getUserIdFromEmail(userEmail);


        // Check other user exists
        userRepository.findById(otherUserId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        )
                );


        List<Message> messages =
                messageRepository
                        .findBySenderIdAndReceiverIdOrSenderIdAndReceiverId(
                                userId,
                                otherUserId,
                                otherUserId,
                                userId
                        );


        return messages.stream()
                .map(this::mapToResponse)
                .toList();
    }


    // =========================================================
    // 3. GET UNREAD MESSAGES
    // =========================================================

    @Override
    public List<MessageResponse> getUnreadMessages(
            String userEmail
    ) {

        String userId =
                getUserIdFromEmail(userEmail);


        List<Message> messages =
                messageRepository
                        .findByReceiverIdAndReadFalse(
                                userId
                        );


        return messages.stream()
                .map(this::mapToResponse)
                .toList();
    }


    // =========================================================
    // 4. MARK MESSAGE AS READ
    // =========================================================

    @Override
    public MessageResponse markAsRead(
            String userEmail,
            String messageId
    ) {

        String userId =
                getUserIdFromEmail(userEmail);


        Message message =
                messageRepository.findById(messageId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Message not found"
                                )
                        );


        // Only receiver can mark the message as read
        if (!message.getReceiverId().equals(userId)) {

            throw new IllegalStateException(
                    "You cannot mark this message as read"
            );
        }


        message.setRead(true);


        Message saved =
                messageRepository.save(message);


        return mapToResponse(saved);
    }

    @Override
    public List<MessageResponse> getConversation(
            String userEmail,
            String otherUserId,
            int page,
            int size
    ) {
        String userId = getUserIdFromEmail(userEmail);
        userRepository.findById(otherUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(
                        page,
                        size,
                        org.springframework.data.domain.Sort.by("createdAt").descending()
                );

        org.springframework.data.domain.Page<Message> messagePage =
                messageRepository.findBySenderIdAndReceiverIdOrSenderIdAndReceiverId(
                        userId, otherUserId,
                        otherUserId, userId,
                        pageable
                );

        return messagePage.getContent().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public void deleteMessage(String userEmail, String messageId) {
        String userId = getUserIdFromEmail(userEmail);
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getSenderId().equals(userId)) {
            throw new IllegalStateException("You can only delete your own sent messages");
        }

        messageRepository.delete(message);
    }

    @Override
    public long getUnreadCount(String userEmail) {
        String userId = getUserIdFromEmail(userEmail);
        return messageRepository.countByReceiverIdAndReadFalse(userId);
    }

    @Override
    public List<MessageResponse> markConversationAsRead(String userEmail, String otherUserId) {
        String userId = getUserIdFromEmail(userEmail);
        List<Message> unreadMessages = messageRepository.findBySenderIdAndReceiverIdAndReadFalse(otherUserId, userId);

        for (Message msg : unreadMessages) {
            msg.setRead(true);
        }

        List<Message> saved = messageRepository.saveAll(unreadMessages);
        return saved.stream().map(this::mapToResponse).toList();
    }


    // =========================================================
    // CONVERSATION LIST (one row per counterpart, most recent
    // message + unread count from them)
    // =========================================================

    @Override
    public List<ConversationResponse> getConversations(
            String userEmail
    ) {

        String userId = getUserIdFromEmail(userEmail);

        List<Message> myMessages = new java.util.ArrayList<>(messageRepository.findBySenderId(userId));
        myMessages.addAll(messageRepository.findByReceiverId(userId));

        // Latest message per counterpart (messages come back unordered,
        // so compare createdAt as we fold them into the map).
        Map<String, Message> latestByCounterpart = new LinkedHashMap<>();
        for (Message message : myMessages) {
            String counterpartId =
                    message.getSenderId().equals(userId)
                            ? message.getReceiverId()
                            : message.getSenderId();

            Message existing = latestByCounterpart.get(counterpartId);
            if (existing == null
                    || (message.getCreatedAt() != null
                        && (existing.getCreatedAt() == null
                            || message.getCreatedAt().isAfter(existing.getCreatedAt())))) {
                latestByCounterpart.put(counterpartId, message);
            }
        }

        return latestByCounterpart.entrySet().stream()
                .map(entry -> {
                    String counterpartId = entry.getKey();
                    Message lastMessage = entry.getValue();
                    User counterpart = userRepository.findById(counterpartId).orElse(null);
                    long unread = messageRepository
                            .findBySenderIdAndReceiverIdAndReadFalse(counterpartId, userId)
                            .size();

                    return ConversationResponse.builder()
                            .userId(counterpartId)
                            .displayName(counterpart != null ? counterpart.getDisplayName() : null)
                            .profileImage(counterpart != null ? counterpart.getImageUrl() : null)
                            .lastMessage(lastMessage.getContent())
                            .unreadCount(unread)
                            .updatedAt(lastMessage.getCreatedAt())
                            .build();
                })
                .sorted(Comparator.comparing(
                        ConversationResponse::getUpdatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .toList();
    }


    // =========================================================
    // EMAIL → USER ID
    // =========================================================

    private String getUserIdFromEmail(
            String email
    ) {

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                )
                        );


        return user.getId();
    }


    // =========================================================
    // ENTITY → RESPONSE DTO
    // =========================================================

    private MessageResponse mapToResponse(
            Message message
    ) {

        return MessageResponse.builder()
                .id(message.getId())
                .senderId(message.getSenderId())
                .receiverId(message.getReceiverId())
                .content(message.getContent())
                .read(message.isRead())
                .createdAt(message.getCreatedAt())
                .build();
    }
}