package spotify.music.match.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import spotify.music.match.dto.Friend.FriendRequestCreateRequest;
import spotify.music.match.dto.Friend.FriendRequestResponse;
import spotify.music.match.dto.Friend.FriendSuggestionResponse;
import spotify.music.match.entity.FriendRequest;
import spotify.music.match.entity.User;
import spotify.music.match.enums.FriendRequestStatus;
import spotify.music.match.repository.FriendRequestRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.FriendService;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService {

    private final FriendRequestRepository friendRequestRepository;
    private final UserRepository userRepository;
    private final spotify.music.match.service.NotificationService notificationService;


    // =========================================================
    // 1. SEND FRIEND REQUEST
    // =========================================================

    @Override
    public FriendRequestResponse sendRequest(
            String senderEmail,
            FriendRequestCreateRequest request
    ) {

        // JWT gives us email
        // Convert email → actual MongoDB user ID
        String senderId = getUserIdFromEmail(senderEmail);

        String receiverId = request.getReceiverId();

        // User cannot send request to himself
        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException(
                    "You cannot send a friend request to yourself"
            );
        }

        // Make sure receiver actually exists
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() ->
                        new RuntimeException("Receiver not found")
                );

        // Check if request already exists
        FriendRequest existingRequest =
                friendRequestRepository
                        .findBySenderIdAndReceiverId(
                                senderId,
                                receiver.getId()
                        )
                        .orElse(null);

        if (existingRequest != null) {
            throw new IllegalStateException(
                    "Friend request already exists"
            );
        }

        // Create new request
        FriendRequest friendRequest = FriendRequest.builder()
                .senderId(senderId)
                .receiverId(receiver.getId())
                .status(FriendRequestStatus.PENDING)
                .build();

        FriendRequest saved =
                friendRequestRepository.save(friendRequest);

        try {
            User sender = userRepository.findById(senderId).orElse(null);
            String senderName = sender != null ? sender.getDisplayName() : "Someone";
            notificationService.createAndSendNotification(
                    receiver.getId(),
                    senderId,
                    "New Friend Request",
                    senderName + " sent you a friend request",
                    spotify.music.match.enums.NotificationType.FRIEND_REQUEST,
                    saved.getId()
            );
        } catch (Exception ignored) {}

        return mapToResponse(saved);
    }


    // =========================================================
    // 2. ACCEPT FRIEND REQUEST
    // =========================================================

    @Override
    public FriendRequestResponse acceptRequest(
            String receiverEmail,
            String requestId
    ) {

        // JWT email → User ID
        String receiverId = getUserIdFromEmail(receiverEmail);

        FriendRequest friendRequest =
                friendRequestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Friend request not found"
                                )
                        );

        // Only the actual receiver can accept
        if (!friendRequest.getReceiverId().equals(receiverId)) {
            throw new IllegalStateException(
                    "You cannot accept this friend request"
            );
        }

        // Only pending requests can be accepted
        if (friendRequest.getStatus()
                != FriendRequestStatus.PENDING) {

            throw new IllegalStateException(
                    "Friend request is no longer pending"
            );
        }

        friendRequest.setStatus(
                FriendRequestStatus.ACCEPTED
        );

        FriendRequest saved =
                friendRequestRepository.save(friendRequest);

        try {
            User receiverUser = userRepository.findById(receiverId).orElse(null);
            String receiverName = receiverUser != null ? receiverUser.getDisplayName() : "Someone";
            notificationService.createAndSendNotification(
                    friendRequest.getSenderId(),
                    receiverId,
                    "Friend Request Accepted",
                    receiverName + " accepted your friend request",
                    spotify.music.match.enums.NotificationType.FRIEND_ACCEPTED,
                    saved.getId()
            );
        } catch (Exception ignored) {}

        return mapToResponse(saved);
    }


    // =========================================================
    // 3. REJECT FRIEND REQUEST
    // =========================================================

    @Override
    public FriendRequestResponse rejectRequest(
            String receiverEmail,
            String requestId
    ) {

        // JWT email → User ID
        String receiverId = getUserIdFromEmail(receiverEmail);

        FriendRequest friendRequest =
                friendRequestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Friend request not found"
                                )
                        );

        // Only receiver can reject
        if (!friendRequest.getReceiverId().equals(receiverId)) {
            throw new IllegalStateException(
                    "You cannot reject this friend request"
            );
        }

        // Only pending requests can be rejected
        if (friendRequest.getStatus()
                != FriendRequestStatus.PENDING) {

            throw new IllegalStateException(
                    "Friend request is no longer pending"
            );
        }

        friendRequest.setStatus(
                FriendRequestStatus.REJECTED
        );

        FriendRequest saved =
                friendRequestRepository.save(friendRequest);

        return mapToResponse(saved);
    }


    // =========================================================
    // 4. GET PENDING REQUESTS RECEIVED BY USER
    // =========================================================

    @Override
    public List<FriendRequestResponse> getPendingRequests(
            String receiverEmail
    ) {

        // JWT email → User ID
        String receiverId = getUserIdFromEmail(receiverEmail);

        List<FriendRequest> requests =
                friendRequestRepository
                        .findByReceiverIdAndStatus(
                                receiverId,
                                FriendRequestStatus.PENDING
                        );

        return requests.stream()
                .map(this::mapToResponse)
                .toList();
    }


    // =========================================================
    // 5. GET REQUESTS SENT BY USER
    // =========================================================

    @Override
    public List<FriendRequestResponse> getSentRequests(
            String senderEmail
    ) {

        // JWT email → User ID
        String senderId = getUserIdFromEmail(senderEmail);

        List<FriendRequest> requests =
                friendRequestRepository
                        .findBySenderIdAndStatus(
                                senderId,
                                FriendRequestStatus.PENDING
                        );

        return requests.stream()
                .map(this::mapToResponse)
                .toList();
    }


    // =========================================================
    // 6. GET ACCEPTED FRIENDS
    // =========================================================

    @Override
    public List<FriendRequestResponse> getFriends(
            String userEmail
    ) {

        // JWT email → User ID
        String userId = getUserIdFromEmail(userEmail);

        List<FriendRequest> requests =
                friendRequestRepository
                        .findBySenderIdOrReceiverId(
                                userId,
                                userId
                        );

        return requests.stream()
                .filter(request ->
                        request.getStatus()
                                 == FriendRequestStatus.ACCEPTED
                )
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public FriendRequestResponse cancelRequest(
            String senderEmail,
            String requestId
    ) {
        String senderId = getUserIdFromEmail(senderEmail);

        FriendRequest friendRequest = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Friend request not found"));

        if (!friendRequest.getSenderId().equals(senderId)) {
            throw new IllegalStateException("You cannot cancel this friend request");
        }

        if (friendRequest.getStatus() != FriendRequestStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be cancelled");
        }

        friendRequest.setStatus(FriendRequestStatus.CANCELLED);
        FriendRequest saved = friendRequestRepository.save(friendRequest);
        return mapToResponse(saved);
    }

    @Override
    public void removeFriend(
            String userEmail,
            String friendUserId
    ) {
        String userId = getUserIdFromEmail(userEmail);

        FriendRequest friendRequest = friendRequestRepository
                .findBySenderIdAndReceiverId(userId, friendUserId)
                .or(() -> friendRequestRepository.findBySenderIdAndReceiverId(friendUserId, userId))
                .orElseThrow(() -> new RuntimeException("Friendship not found"));

        if (friendRequest.getStatus() != FriendRequestStatus.ACCEPTED) {
            throw new IllegalStateException("Users are not friends");
        }

        friendRequestRepository.delete(friendRequest);
    }


    // =========================================================
    // 9. SUGGESTED FRIENDS (people who aren't already friends,
    //    aren't pending either way, and aren't the current user)
    // =========================================================

    @Override
    public List<FriendSuggestionResponse> getSuggestions(
            String userEmail
    ) {

        String userId = getUserIdFromEmail(userEmail);

        List<FriendRequest> related =
                friendRequestRepository.findBySenderIdOrReceiverId(userId, userId);

        Set<String> excludedIds = related.stream()
                .map(request ->
                        request.getSenderId().equals(userId)
                                ? request.getReceiverId()
                                : request.getSenderId()
                )
                .collect(Collectors.toSet());

        excludedIds.add(userId);

        return userRepository.findAll().stream()
                .filter(user -> !excludedIds.contains(user.getId()))
                .limit(20)
                .map(user -> FriendSuggestionResponse.builder()
                        .id(user.getId())
                        .displayName(user.getDisplayName())
                        .profileImage(user.getImageUrl())
                        .location(user.getCountry())
                        .build())
                .toList();
    }


    // =========================================================
    // HELPER: EMAIL → USER ID
    // =========================================================

    private String getUserIdFromEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                )
                .getId();
    }


    // =========================================================
    // HELPER: ENTITY → RESPONSE DTO
    // =========================================================

    private FriendRequestResponse mapToResponse(
            FriendRequest friendRequest
    ) {
        User sender = userRepository.findById(friendRequest.getSenderId()).orElse(null);
        User receiver = userRepository.findById(friendRequest.getReceiverId()).orElse(null);

        return FriendRequestResponse.builder()
                .id(friendRequest.getId())
                .senderId(friendRequest.getSenderId())
                .senderDisplayName(sender != null ? sender.getDisplayName() : null)
                .senderImageUrl(sender != null ? sender.getImageUrl() : null)
                .receiverId(friendRequest.getReceiverId())
                .receiverDisplayName(receiver != null ? receiver.getDisplayName() : null)
                .receiverImageUrl(receiver != null ? receiver.getImageUrl() : null)
                .status(friendRequest.getStatus())
                .createdAt(friendRequest.getCreatedAt())
                .updatedAt(friendRequest.getUpdatedAt())
                .build();
    }
}

/*  for sending request flow
POST /friend/request
        ↓
FriendController
        ↓
authentication.getName()
        ↓
senderId
        ↓
FriendService.sendRequest()
        ↓
FriendServiceImpl
        ↓
UserRepository
        ↓
FriendRequestRepository
        ↓
MongoDB
        ↓
FriendRequestResponse
        ↓
HTTP response
 */


/*
for accepting frequest flow
PUT /friend/request/{requestId}/accept
        ↓
authentication.getName()
        ↓
receiverId
        ↓
FriendService.acceptRequest()
        ↓
PENDING → ACCEPTED
        ↓
MongoDB
 */