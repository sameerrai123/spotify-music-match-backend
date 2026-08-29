package spotify.music.match.service.scorer.Impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserCommunity;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.repository.UserCommunityRepository;
import spotify.music.match.service.scorer.MatchScorer;


import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Component
public class CommunityScorer implements MatchScorer {


    private static final double WEIGHT = 5.0;


    @Autowired
    private UserCommunityRepository userCommunityRepository;



    @Override
    public double calculateScore(
            User user1,
            User user2,
            UserMusic music1,
            UserMusic music2) {



        List<UserCommunity> user1Communities =
                userCommunityRepository.findByUserId(user1.getId());


        List<UserCommunity> user2Communities =
                userCommunityRepository.findByUserId(user2.getId());



        Set<String> communityIds = new HashSet<>();


        for(UserCommunity community : user1Communities){

            communityIds.add(
                    community.getCommunityId()
            );

        }



        int common = 0;


        for(UserCommunity community : user2Communities){

            if(communityIds.contains(
                    community.getCommunityId()
            )){

                common++;

            }

        }



        int max = Math.max(
                user1Communities.size(),
                user2Communities.size()
        );


        if(max == 0){
            return 0;
        }


        double similarity =
                ((double)common/max)*100;


        return similarity * (WEIGHT/100);

    }
}