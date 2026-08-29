package spotify.music.match.repository;


import org.springframework.data.mongodb.repository.MongoRepository;
import spotify.music.match.entity.UserConcert;

import java.util.List;


public interface UserConcertRepository
        extends MongoRepository<UserConcert,String> {


    List<UserConcert> findByUserId(String userId);

    List<UserConcert> findByConcertId(String concertId);

    java.util.Optional<UserConcert> findByUserIdAndConcertId(String userId, String concertId);

    boolean existsByUserIdAndConcertId(String userId, String concertId);

    long countByConcertId(String concertId);
}