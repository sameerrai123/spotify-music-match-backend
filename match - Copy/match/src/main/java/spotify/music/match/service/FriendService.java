package spotify.music.match.service;

import spotify.music.match.dto.Friend.FriendRequestCreateRequest;
import spotify.music.match.dto.Friend.FriendRequestResponse;
import spotify.music.match.dto.Friend.FriendSuggestionResponse;

import java.util.List;

public interface FriendService {

    List<FriendSuggestionResponse> getSuggestions(
            String userEmail
    );

    FriendRequestResponse sendRequest(
            String senderId,  //senderId come from jwt
            FriendRequestCreateRequest request
    );

    FriendRequestResponse acceptRequest(
            String receiverId,   //too from authentication
            String requestId
    );

    FriendRequestResponse rejectRequest(
            String receiverId,
            String requestId
    );

    List<FriendRequestResponse> getPendingRequests(
            String receiverId
    );

    List<FriendRequestResponse> getSentRequests(
            String senderId
    );

    List<FriendRequestResponse> getFriends(
            String userId
    );

    FriendRequestResponse cancelRequest(
            String senderId,
            String requestId
    );

    void removeFriend(
            String userEmail,
            String friendUserId
    );
}