package spotify.music.match.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import spotify.music.match.dto.IcebreakerResponse;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.exception.UserNotFoundException;
import spotify.music.match.repository.UserMusicRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.IcebreakerService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class IcebreakerServiceImpl implements IcebreakerService {

    private final UserRepository userRepository;
    private final UserMusicRepository userMusicRepository;
    private final Random random = new Random();

    @Override
    public IcebreakerResponse generateIcebreaker(String userEmail, String targetUserId) {
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userEmail));

        User targetUser = userRepository.findById(targetUserId)
                .or(() -> userRepository.findByEmail(targetUserId))
                .orElseThrow(() -> new UserNotFoundException("Target user not found: " + targetUserId));

        UserMusic music1 = userMusicRepository.findByUserId(currentUser.getId()).orElse(null);
        UserMusic music2 = userMusicRepository.findByUserId(targetUser.getId()).orElse(null);

        List<String> sharedArtists = new ArrayList<>();
        List<String> sharedGenres = new ArrayList<>();
        List<String> sharedTracks = new ArrayList<>();

        if (music1 != null && music2 != null) {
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

        String icebreaker = generateStarter(currentUser.getDisplayName(), targetUser.getDisplayName(), sharedArtists, sharedGenres, sharedTracks);

        return IcebreakerResponse.builder()
                .targetUserId(targetUser.getId())
                .icebreaker(icebreaker)
                .sharedArtists(sharedArtists)
                .sharedGenres(sharedGenres)
                .sharedTracks(sharedTracks)
                .build();
    }

    private String generateStarter(String user1Name, String user2Name, List<String> sharedArtists, List<String> sharedGenres, List<String> sharedTracks) {
        if (!sharedArtists.isEmpty()) {
            String artist = sharedArtists.get(random.nextInt(sharedArtists.size()));
            String[] templates = {
                    "Hey! I noticed you both listen to " + artist + " — what's your favorite song or album by them?",
                    "You and " + user2Name + " both love " + artist + "! Have you ever seen them perform live?",
                    "Bond over " + artist + "! Which track got you into their music first?"
            };
            return templates[random.nextInt(templates.length)];
        }

        if (!sharedTracks.isEmpty()) {
            String track = sharedTracks.get(random.nextInt(sharedTracks.size()));
            return "You both have '" + track + "' in your top tracks! What a great song — what vibe does it give you?";
        }

        if (!sharedGenres.isEmpty()) {
            String genre = sharedGenres.get(random.nextInt(sharedGenres.size()));
            return "Looks like you both vibe to " + genre + " music! Got any recent song recommendations in this genre?";
        }

        return "Hey! You two matched based on your music taste — what song are you currently playing on loop?";
    }
}
