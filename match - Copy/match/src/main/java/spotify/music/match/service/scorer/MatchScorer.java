package spotify.music.match.service.scorer;

import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;

public interface MatchScorer {

    double calculateScore(
            User user1,
            User user2,
            UserMusic music1,
            UserMusic music2
    );

}


/*
We created MatchScorer interface so that every scorer follows the same contract.

Without it:

ArtistScorer
    calculateArtistScore()

MoodScorer
    calculateMoodScore()

GenreScorer
    calculateGenreScore()

Every class would have different method names.

With MatchScorer:

public interface MatchScorer {

    double calculateScore(
        User user1,
        User user2,
        UserMusic music1,
        UserMusic music2
    );
}

Now every scorer uses the same method:

artistScorer.calculateScore()
genreScorer.calculateScore()
moodScorer.calculateScore()

Benefits:

Consistency → All scorers work the same way.
Easy addition → Tomorrow if we add LanguageScorer or ActivityScorer, just implement MatchScorer.
Cleaner MatchService → It doesn't care how scoring happens internally, it only calls calculateScore().
Polymorphism → Spring can treat all scorers as the same type.

Basically:

MatchService
      |
      |
  MatchScorer
      |
 ----------------------
 |        |           |
Artist  Genre       Mood
 */