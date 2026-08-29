package spotify.music.match.entity;


import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection = "user_concerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserConcert {


    @Id
    private String id;


    // User.id
    private String userId;


    // Concert.id
    private String concertId;

}