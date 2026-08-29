package spotify.music.match.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import spotify.music.match.entity.Concert;

import java.util.List;

public interface ConcertRepository extends MongoRepository<Concert, String> {

    List<Concert> findByCityContainingIgnoreCaseOrArtistNameContainingIgnoreCaseOrConcertNameContainingIgnoreCase(
            String city, String artistName, String concertName
    );
}
