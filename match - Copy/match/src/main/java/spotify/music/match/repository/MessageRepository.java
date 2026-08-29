package spotify.music.match.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import spotify.music.match.entity.Message;

import java.util.List;

public interface MessageRepository
        extends MongoRepository<Message, String> {

    // Messages sent by a user
    List<Message> findBySenderId(String senderId);

    // Messages received by a user
    List<Message> findByReceiverId(String receiverId);

    // Complete conversation between two users
    List<Message> findBySenderIdAndReceiverIdOrSenderIdAndReceiverId(
            String senderId1,
            String receiverId1,
            String senderId2,
            String receiverId2
    );

    org.springframework.data.domain.Page<Message> findBySenderIdAndReceiverIdOrSenderIdAndReceiverId(
            String senderId1,
            String receiverId1,
            String senderId2,
            String receiverId2,
            org.springframework.data.domain.Pageable pageable
    );

    // Unread messages received by a user
    List<Message> findByReceiverIdAndReadFalse(String receiverId);

    long countByReceiverIdAndReadFalse(String receiverId);

    List<Message> findBySenderIdAndReceiverIdAndReadFalse(String senderId, String receiverId);
}