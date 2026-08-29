package spotify.music.match.service.scorer.Impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.service.scorer.MatchScorer;
import spotify.music.match.util.MoodSimilarityCalculator;


@Component
public class MoodScorer implements MatchScorer {


    private static final double WEIGHT = 15.0;


    @Autowired
    private MoodSimilarityCalculator moodSimilarityCalculator;



    @Override
    public double calculateScore(User user1,
                                 User user2,
                                 UserMusic music1,
                                 UserMusic music2) {


        double energyScore =
                moodSimilarityCalculator.calculateSimilarity(
                        music1.getEnergy(),
                        music2.getEnergy()
                );


        double danceScore =
                moodSimilarityCalculator.calculateSimilarity(
                        music1.getDanceability(),
                        music2.getDanceability()
                );


        double valenceScore =
                moodSimilarityCalculator.calculateSimilarity(
                        music1.getValence(),
                        music2.getValence()
                );


        double acousticScore =
                moodSimilarityCalculator.calculateSimilarity(
                        music1.getAcousticness(),
                        music2.getAcousticness()
                );


        double average =
                (energyScore
                        + danceScore
                        + valenceScore
                        + acousticScore) / 4;



        return average * (WEIGHT / 100);

    }
}