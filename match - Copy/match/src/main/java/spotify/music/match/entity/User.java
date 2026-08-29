package spotify.music.match.entity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.event.AuditingEntityCallback;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;



import java.time.LocalDateTime;

@Document(collection = "users") //This class maps to the users collection in MongoDB.
//@Data // we can use but in prod dev prefer getter and setter annotation
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
   @Id   //marks primary key for mongodb
    private String id;

   @Indexed(unique = true)  // every user will have unique spptify id
    private String spotifyId;


    private String displayName;


    @Indexed(unique = true)
    private String email;

    private String password;

    private String country;

    private String imageUrl;

   private Double latitude;

   private Double longitude;

    @CreatedDate   // these annot need mongoconfig class with configuration and enavblemongoauditing annot in it
    private LocalDateTime createdAt ;

    @LastModifiedDate  //same reason as createdDate annot
    private LocalDateTime updatedAt ;

    private String SpotifyAccessToken;

    private String SpotifyRefreshToken;

    private LocalDateTime SpotifyTokenExpiresAt;
}


/*
entity data send karta hai woh dto ke pass jata hai thne validation verify hota hai dto me so validation handles in dto like @Email , @Notblank
DTO = data coming from/to the client, so validation (@NotBlank, @Email) belongs here because it checks user input before it reaches your business logic.
Entity = data stored in the database, so it should mainly represent the database structure, not request validation rules.
 */

/*
Your UserMusic entity is for music data, so don't put the Spotify refresh token there. The refresh token is an OAuth credential, not music information.
 */