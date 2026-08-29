package spotify.music.match.service.scorer.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.service.scorer.MatchScorer;
import spotify.music.match.util.SimilarityCalculator;

@Component
public class TrackScorer implements MatchScorer {

    private static final double WEIGHT = 15.0;

    @Autowired
    private SimilarityCalculator similarityCalculator;

    @Override
    public double calculateScore(User user1,
                                 User user2,
                                 UserMusic music1,
                                 UserMusic music2) {

        double similarity = similarityCalculator.calculateSimilarity(
                music1.getTopTracks(),
                music2.getTopTracks()
        );

        return similarity * (WEIGHT / 100);
    }
}