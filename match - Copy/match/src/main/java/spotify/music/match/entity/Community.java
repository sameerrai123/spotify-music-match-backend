package spotify.music.match.entity;


import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection = "communities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Community {


    @Id
    private String id;


    private String name;


    private String genre;


    private String city;


    private String description;

}