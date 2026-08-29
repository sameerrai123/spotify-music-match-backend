package spotify.music.match.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import spotify.music.match.dto.MatchRecommendationResponse;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.repository.UserMusicRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.MatchExplanationGenerator;
import spotify.music.match.service.MatchService;
import spotify.music.match.service.scorer.Impl.ArtistScorer;
import spotify.music.match.service.scorer.Impl.CommunityScorer;
import spotify.music.match.service.scorer.Impl.ConcertScorer;
import spotify.music.match.service.scorer.Impl.GenreScorer;
import spotify.music.match.service.scorer.Impl.HabitScorer;
import spotify.music.match.service.scorer.Impl.LocationScorer;
import spotify.music.match.service.scorer.Impl.MoodScorer;
import spotify.music.match.service.scorer.Impl.PlaylistScorer;
import spotify.music.match.service.scorer.Impl.TrackScorer;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import java.util.ArrayList;
import java.util.List;

@Service
public class MatchServiceImpl implements MatchService {

    private static final int MAX_RECOMMENDATIONS = 20;
    private static final double MIN_MATCH_SCORE = 40.0;

    @Autowired
    private UserRepository userRepository;  //field injection

    /* constryctor injection

    Declare your dependency as private final and pass it through a public constructor. If your class has only one constructor, Spring Boot automatically injects the dependency—you do not even need the @Autowired annotation.java@RestController
public class MyController {

    private final MyService myService; // 1. Declare final field

    // 2. Spring automatically injects MyService here
    public MyController(MyService myService) {
        this.myService = myService;
    }
}
     */

    @Autowired
    private UserMusicRepository userMusicRepository;

    @Autowired
    private ArtistScorer artistScorer;

    @Autowired
    private TrackScorer trackScorer;

    @Autowired
    private GenreScorer genreScorer;

    @Autowired
    private MoodScorer moodScorer;

    @Autowired
    private HabitScorer habitScorer;

    @Autowired
    private LocationScorer locationScorer;

    @Autowired
    private ConcertScorer concertScorer;

    @Autowired
    private CommunityScorer communityScorer;

    @Autowired
    private PlaylistScorer playlistScorer;

    @Autowired
    private MatchExplanationGenerator matchExplanationGenerator;

    private User resolveUser(String identifier) {
        if (identifier == null) {
            throw new RuntimeException("User identifier cannot be null");
        }
        return userRepository.findById(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .orElseThrow(() -> new RuntimeException("User not found: " + identifier));
    }

    @Override
    public double calculateMatchScore(String userId1, String userId2) {

        User user1 = resolveUser(userId1);
        User user2 = resolveUser(userId2);

        UserMusic music1 = userMusicRepository
                .findByUserId(user1.getId())
                .orElseThrow(() -> new RuntimeException("Music profile not found for User 1"));

        UserMusic music2 = userMusicRepository
                .findByUserId(user2.getId())
                .orElseThrow(() -> new RuntimeException("Music profile not found for User 2"));

        return calculateMatchScore(
                user1,
                user2,
                music1,
                music2
        );
    }

    /**
     * Internal helper.
     * Used by Recommendation Engine so we don't fetch the same data again.
     */
    private double calculateMatchScore(
            User user1,
            User user2,
            UserMusic music1,
            UserMusic music2
    ) {

        double totalScore = 0;

        totalScore += artistScorer.calculateScore(user1, user2, music1, music2);
        totalScore += trackScorer.calculateScore(user1, user2, music1, music2);
        totalScore += genreScorer.calculateScore(user1, user2, music1, music2);
        totalScore += moodScorer.calculateScore(user1, user2, music1, music2);
        totalScore += habitScorer.calculateScore(user1, user2, music1, music2);
        totalScore += locationScorer.calculateScore(user1, user2, music1, music2);
        totalScore += concertScorer.calculateScore(user1, user2, music1, music2);
        totalScore += communityScorer.calculateScore(user1, user2, music1, music2);
        totalScore += playlistScorer.calculateScore(user1, user2, music1, music2);

        return totalScore;
    }

    @Override
    public List<MatchRecommendationResponse> getRecommendedMatches(String userId) {

        User currentUser = resolveUser(userId);

        UserMusic currentUserMusic = userMusicRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Current user's music not found"));

        List<User> allUsers = userRepository.findAll();

        List<UserMusic> allUserMusic = userMusicRepository.findAll();

        Map<String, UserMusic> musicMap =
                allUserMusic.stream()
                        .collect(Collectors.toMap(
                                UserMusic::getUserId,
                                Function.identity(),
                                (existing, replacement) -> existing
                        ));

        List<MatchRecommendationResponse> recommendations =
                new ArrayList<>();

        for (User user : allUsers) {

            // Skip self
            if (user.getId().equals(currentUser.getId())) {
                continue;
            }

            UserMusic matchedUserMusic = musicMap.get(user.getId());

            if (matchedUserMusic == null) {
                continue;
            }

            double totalScore = calculateMatchScore(
                    currentUser,
                    user,
                    currentUserMusic,
                    matchedUserMusic
            );

            // Skip weak matches
            if (totalScore < MIN_MATCH_SCORE) {
                continue;
            }

            List<String> reasons =
                    matchExplanationGenerator.generateReasons(
                            currentUserMusic,
                            matchedUserMusic
                    );

            MatchRecommendationResponse recommendation =
                    MatchRecommendationResponse.builder()
                            .userId(user.getId())
                            .displayName(user.getDisplayName())
                            .profileImage(user.getImageUrl())
                            .totalScore(Math.round(totalScore * 10.0) / 10.0)
                            .reasons(reasons)
                            .build();

            recommendations.add(recommendation);
        }

        recommendations.sort(
                (user1, user2) ->
                        Double.compare(
                                user2.getTotalScore(),
                                user1.getTotalScore()
                        )
        );

        if (recommendations.size() > MAX_RECOMMENDATIONS) {
            return recommendations.subList(0, MAX_RECOMMENDATIONS);
        }

        return recommendations;
    }

    @Override
    public spotify.music.match.dto.MatchDetailResponse getMatchDetails(String userIdentifier, String targetUserId) {
        User user1 = resolveUser(userIdentifier);
        User user2 = resolveUser(targetUserId);

        UserMusic music1 = userMusicRepository.findByUserId(user1.getId()).orElse(null);
        UserMusic music2 = userMusicRepository.findByUserId(user2.getId()).orElse(null);

        double score = 0.0;
        List<String> reasons = List.of();
        List<String> sharedArtists = List.of();
        List<String> sharedGenres = List.of();
        List<String> sharedTracks = List.of();

        if (music1 != null && music2 != null) {
            score = calculateMatchScore(user1, user2, music1, music2);
            reasons = matchExplanationGenerator.generateReasons(music1, music2);

            if (music1.getTopArtists() != null && music2.getTopArtists() != null) {
                sharedArtists = music1.getTopArtists().stream()
                        .filter(a -> music2.getTopArtists().contains(a))
                        .toList();
            }
            if (music1.getGenres() != null && music2.getGenres() != null) {
                sharedGenres = music1.getGenres().stream()
                        .filter(g -> music2.getGenres().contains(g))
                        .toList();
            }
            if (music1.getTopTracks() != null && music2.getTopTracks() != null) {
                sharedTracks = music1.getTopTracks().stream()
                        .filter(t -> music2.getTopTracks().contains(t))
                        .toList();
            }
        }

        return spotify.music.match.dto.MatchDetailResponse.builder()
                .targetUserId(user2.getId())
                .displayName(user2.getDisplayName())
                .profileImage(user2.getImageUrl())
                .matchPercentage(Math.round(score * 10.0) / 10.0)
                .reasons(reasons)
                .sharedArtists(sharedArtists)
                .sharedGenres(sharedGenres)
                .sharedTracks(sharedTracks)
                .build();
    }
}

/*
Recommended approach
@Autowired
private MatchExplanationGenerator matchExplanationGenerator;

Why?

MatchExplanationGenerator is the interface.
Spring automatically injects its implementation (MatchExplanationGeneratorImpl).
If tomorrow you create another implementation, such as:
AIExplanationGeneratorImpl
SimpleExplanationGeneratorImpl
You won't need to change MatchServiceImpl; you'll only change which implementation Spring injects.

So:

@Autowired MatchExplanationGeneratorImpl

= Tightly coupled to one implementation.

@Autowired MatchExplanationGenerator

= Loosely coupled and follows the Dependency Inversion Principle (a SOLID principle).

Short answer
Implementation injection: Works ✅
Interface injection: Better practice ✅ (recommended for production applications)

 */
/*
Since you're using Lombok:

@Getter

Lombok automatically generates:

public double getTotalScore() {
    return totalScore;
}

So you don't write getTotalScore() yourself. Lombok generates it during compilation. That's why:

user.getTotalScore()

works automatically.
 */
/*
We'll first create a generic helper method:

private double calculateSimilarity(
        List<String> list1,               //yani user 1 and user 2 ka sare artist , tracks and generes ka list pass karke compare karleneg in one time
        List<String> list2)

user 1 ka artist list banyenge and user 2 ka bi similarity check akrenge then uske basis pe calculte atristscore
same for tracks and then again same for genere
thats why we using helper method similarity
Why?

Instead of writing:

calculateArtistScore()

calculateTrackScore()

calculateGenreScore()

three times, we'll write one reusable method.

Because:

Artists are a list.
Tracks are a list.
Genres are a list.

The comparison logic is identical.

So instead of writing the same algorithm three times, we'll write it once and reuse it.

 Why private?

Will Controller ever call this?

matchService.calculateSimilarity(...)

❌ Never.

Only

calculateArtistScore()

calculateTrackScore()

calculateGenreScore()

will use it.

So it is an internal helper method.
 */




/*
Notice this line:

UserMusic currentUserMusic = userMusicRepository.findByUserId(userId)...

It runs inside the loop.

If there are 1,000 users:

Current user's music is fetched

↓

1000 times ❌

Instead, fetch it once before the loop:

UserMusic currentUserMusic = userMusicRepository
        .findByUserId(userId)
        .orElseThrow(...);

for (User user : allUsers) {

    ...

    UserMusic matchedUserMusic = ...

}

This avoids 999 unnecessary database queries.
 */