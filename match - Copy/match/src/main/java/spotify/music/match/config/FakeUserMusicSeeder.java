package spotify.music.match.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.repository.UserMusicRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FakeUserMusicSeeder implements CommandLineRunner {

    private final UserMusicRepository userMusicRepository;

    @Override
    public void run(String... args) {

        // Replace these with actual User IDs from MongoDB
        String user1Id = "6a7ffdd83aed4e2daa66085e";
        String user2Id = "6a7ffdb13aed4e2daa66085d";

        createUserMusic(
                user1Id,
                List.of("Arijit Singh", "The Weeknd", "Coldplay"),
                List.of("Arijit Singh", "The Weeknd"),
                List.of(
                        "Tum Hi Ho",
                        "Blinding Lights",
                        "Perfect"
                ),
                List.of("Bollywood", "Pop", "Indie"),
                0.78,
                0.82,
                0.65,
                0.40,
                0.10,
                0.12,
                105.0,
                120,
                6,
                85,
                12,
                340,
                List.of("Hindi", "English"),
                "2010s",
                List.of("Chill Vibes", "Late Night", "Favorites")
        );

        createUserMusic(
                user2Id,
                List.of("Arijit Singh", "The Weeknd", "Ed Sheeran"),
                List.of("Arijit Singh", "The Weeknd"),
                List.of(
                        "Tum Hi Ho",
                        "Blinding Lights",
                        "Shape of You"
                ),
                List.of("Bollywood", "Pop", "Romance"),
                0.75,
                0.80,
                0.70,
                0.38,
                0.08,
                0.10,
                108.0,
                115,
                5,
                72,
                10,
                290,
                List.of("Hindi", "English"),
                "2010s",
                List.of("Chill Vibes", "Romantic", "Favorites")
        );
    }

    private void createUserMusic(
            String userId,
            List<String> topArtists,
            List<String> favouriteArtists,
            List<String> topTracks,
            List<String> genres,
            Double danceability,
            Double energy,
            Double valence,
            Double acousticness,
            Double instrumentalness,
            Double speechiness,
            Double tempo,
            Integer averageListeningMinutes,
            Integer listeningDaysPerWeek,
            Integer totalSavedTracks,
            Integer playlistCount,
            Integer followerCount,
            List<String> preferredLanguages,
            String favouriteEra,
            List<String> playlists
    ) {

        if (userMusicRepository.findByUserId(userId).isPresent()) {
            return;
        }

        UserMusic userMusic = UserMusic.builder()
                .userId(userId)

                .topArtists(topArtists)
                .favouriteArtists(favouriteArtists)
                .topTracks(topTracks)
                .genres(genres)

                .danceability(danceability)
                .energy(energy)
                .valence(valence)
                .acousticness(acousticness)
                .instrumentalness(instrumentalness)
                .speechiness(speechiness)
                .tempo(tempo)

                .averageListeningMinutes(averageListeningMinutes)
                .listeningDaysPerWeek(listeningDaysPerWeek)
                .totalSavedTracks(totalSavedTracks)
                .playlistCount(playlistCount)
                .followerCount(followerCount)

                .preferredLanguages(preferredLanguages)
                .favouriteEra(favouriteEra)
                .playlists(playlists)

                .build();

        userMusicRepository.save(userMusic);

        System.out.println(
                "Fake UserMusic created for user: " + userId
        );
    }
}