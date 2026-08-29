package spotify.music.match.repository;


import org.springframework.data.mongodb.repository.MongoRepository;
import spotify.music.match.entity.UserCommunity;

import java.util.List;


public interface UserCommunityRepository
        extends MongoRepository<UserCommunity,String> {


    List<UserCommunity> findByUserId(String userId);


}