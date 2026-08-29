package spotify.music.match.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import spotify.music.match.entity.FriendRequest;
import spotify.music.match.enums.FriendRequestStatus;

import java.util.List;
import java.util.Optional;

public interface FriendRequestRepository
        extends MongoRepository<FriendRequest, String> {

    Optional<FriendRequest> findBySenderIdAndReceiverId(
            String senderId,
            String receiverId
    );

    List<FriendRequest> findByReceiverIdAndStatus(
            String receiverId,
            FriendRequestStatus status
    );

    List<FriendRequest> findBySenderIdAndStatus(
            String senderId,
            FriendRequestStatus status
    );

    List<FriendRequest> findBySenderIdOrReceiverId(
            String senderId,
            String receiverId
    );
}