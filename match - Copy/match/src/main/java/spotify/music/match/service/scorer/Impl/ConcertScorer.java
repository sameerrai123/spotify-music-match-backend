package spotify.music.match.service.scorer.Impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserConcert;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.repository.UserConcertRepository;
import spotify.music.match.service.scorer.MatchScorer;


import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Component
public class ConcertScorer implements MatchScorer {


    private static final double WEIGHT = 10.0;


    @Autowired
    private UserConcertRepository userConcertRepository;



    @Override
    public double calculateScore(
            User user1,
            User user2,
            UserMusic music1,
            UserMusic music2
    ) {


        List<UserConcert> user1Concerts =
                userConcertRepository.findByUserId(user1.getId());


        List<UserConcert> user2Concerts =
                userConcertRepository.findByUserId(user2.getId());



        Set<String> concerts = new HashSet<>();


        for(UserConcert concert : user1Concerts){

            concerts.add(concert.getConcertId());

        }



        int common = 0;


        for(UserConcert concert : user2Concerts){

            if(concerts.contains(concert.getConcertId())){

                common++;

            }
        }



        int maxConcerts = Math.max(
                user1Concerts.size(),
                user2Concerts.size()
        );


        if(maxConcerts == 0){
            return 0;
        }


        double similarity =
                ((double) common / maxConcerts) * 100;


        return similarity * (WEIGHT / 100);

    }
}