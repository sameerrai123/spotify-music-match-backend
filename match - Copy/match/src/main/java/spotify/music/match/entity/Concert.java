package spotify.music.match.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;


@Document(collection = "concerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Concert {


    @Id
    private String id;


    private String concertName;


    private String artistName;


    private String venue;


    private String city;


    private LocalDateTime eventDate;


    private Double latitude;


    private Double longitude;

}