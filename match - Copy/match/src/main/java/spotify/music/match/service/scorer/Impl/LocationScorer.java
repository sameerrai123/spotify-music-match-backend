package spotify.music.match.service.scorer.Impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.service.scorer.MatchScorer;
import spotify.music.match.util.DistanceCalculator;


@Component
public class LocationScorer implements MatchScorer {


    private static final double WEIGHT = 10.0;


    @Autowired
    private DistanceCalculator distanceCalculator;



    @Override
    public double calculateScore(
            User user1,
            User user2,
            UserMusic music1,
            UserMusic music2
    ) {


        if(user1.getLatitude()==null ||
                user1.getLongitude()==null ||
                user2.getLatitude()==null ||
                user2.getLongitude()==null){

            return 0;
        }


        double distance =
                distanceCalculator.calculateDistance(
                        user1.getLatitude(),
                        user1.getLongitude(),
                        user2.getLatitude(),
                        user2.getLongitude()
                );


        double locationScore;


        if(distance <= 5){

            locationScore = 100;

        }
        else if(distance <= 25){

            locationScore = 80;

        }
        else if(distance <= 100){

            locationScore = 50;

        }
        else{

            locationScore = 10;

        }


        return locationScore * (WEIGHT / 100);
    }
}