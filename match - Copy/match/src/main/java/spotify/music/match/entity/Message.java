package spotify.music.match.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndex(name = "sender_receiver_idx", def = "{'senderId': 1, 'receiverId': 1, 'createdAt': -1}")
public class Message {

    @Id
    private String id;

    // User who sends the message
    @Indexed
    private String senderId;

    // User who receives the message
    @Indexed
    private String receiverId;

    // Actual message
    private String content;

    // Whether receiver has read the message
    private boolean read;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}