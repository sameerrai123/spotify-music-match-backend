package spotify.music.match.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import spotify.music.match.entity.UserMusic;

import java.util.Optional;

public interface UserMusicRepository extends MongoRepository<UserMusic, String> {

    Optional<UserMusic> findByUserId(String userId);
    //optional becuase if user new login it doesnt exist so to avoid nullpointer exception

    boolean existsByUserId(String userId);
}