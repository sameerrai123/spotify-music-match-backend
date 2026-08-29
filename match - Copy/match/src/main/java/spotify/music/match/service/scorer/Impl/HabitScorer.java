package spotify.music.match.service.scorer.Impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.service.scorer.MatchScorer;
import spotify.music.match.util.NumberSimilarityCalculator;


@Component
public class HabitScorer implements MatchScorer {


    private static final double WEIGHT = 10.0;


    @Autowired
    private NumberSimilarityCalculator numberSimilarityCalculator;



    @Override
    public double calculateScore(User user1,
                                 User user2,
                                 UserMusic music1,
                                 UserMusic music2) {


        double listeningTimeScore =
                numberSimilarityCalculator.calculateSimilarity(
                        music1.getAverageListeningMinutes(),
                        music2.getAverageListeningMinutes()
                );


        double daysScore =
                numberSimilarityCalculator.calculateSimilarity(
                        music1.getListeningDaysPerWeek(),
                        music2.getListeningDaysPerWeek()
                );


        double savedTracksScore =
                numberSimilarityCalculator.calculateSimilarity(
                        music1.getTotalSavedTracks(),
                        music2.getTotalSavedTracks()
                );


        double playlistScore =
                numberSimilarityCalculator.calculateSimilarity(
                        music1.getPlaylistCount(),
                        music2.getPlaylistCount()
                );



        double average =
                (
                        listeningTimeScore
                                + daysScore
                                + savedTracksScore
                                + playlistScore
                ) / 4;



        return average * (WEIGHT / 100);
    }
}