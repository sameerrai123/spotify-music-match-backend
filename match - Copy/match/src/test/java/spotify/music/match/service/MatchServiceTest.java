package spotify.music.match.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import spotify.music.match.dto.MatchDetailResponse;
import spotify.music.match.dto.MatchRecommendationResponse;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.repository.UserMusicRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.impl.MatchServiceImpl;
import spotify.music.match.service.scorer.Impl.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class MatchServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMusicRepository userMusicRepository;

    @Mock
    private ArtistScorer artistScorer;

    @Mock
    private TrackScorer trackScorer;

    @Mock
    private GenreScorer genreScorer;

    @Mock
    private MoodScorer moodScorer;

    @Mock
    private HabitScorer habitScorer;

    @Mock
    private LocationScorer locationScorer;

    @Mock
    private ConcertScorer concertScorer;

    @Mock
    private CommunityScorer communityScorer;

    @Mock
    private PlaylistScorer playlistScorer;

    @Mock
    private MatchExplanationGenerator matchExplanationGenerator;

    @InjectMocks
    private MatchServiceImpl matchService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCalculateMatchScore() {
        User user1 = User.builder().id("user1").email("u1@test.com").build();
        User user2 = User.builder().id("user2").email("u2@test.com").build();
        UserMusic music1 = UserMusic.builder().userId("user1").topArtists(List.of("Artist A")).build();
        UserMusic music2 = UserMusic.builder().userId("user2").topArtists(List.of("Artist A")).build();

        when(userRepository.findById("user1")).thenReturn(Optional.of(user1));
        when(userRepository.findById("user2")).thenReturn(Optional.of(user2));
        when(userMusicRepository.findByUserId("user1")).thenReturn(Optional.of(music1));
        when(userMusicRepository.findByUserId("user2")).thenReturn(Optional.of(music2));

        when(artistScorer.calculateScore(any(), any(), any(), any())).thenReturn(20.0);
        when(trackScorer.calculateScore(any(), any(), any(), any())).thenReturn(15.0);
        when(genreScorer.calculateScore(any(), any(), any(), any())).thenReturn(15.0);

        double score = matchService.calculateMatchScore("user1", "user2");
        assertEquals(50.0, score);
    }

    @Test
    void testGetMatchDetails() {
        User user1 = User.builder().id("u1").displayName("User 1").email("u1@test.com").build();
        User user2 = User.builder().id("u2").displayName("User 2").email("u2@test.com").build();
        UserMusic m1 = UserMusic.builder().userId("u1").topArtists(List.of("Band X")).genres(List.of("Rock")).build();
        UserMusic m2 = UserMusic.builder().userId("u2").topArtists(List.of("Band X")).genres(List.of("Rock")).build();

        when(userRepository.findById("u1")).thenReturn(Optional.of(user1));
        when(userRepository.findById("u2")).thenReturn(Optional.of(user2));
        when(userMusicRepository.findByUserId("u1")).thenReturn(Optional.of(m1));
        when(userMusicRepository.findByUserId("u2")).thenReturn(Optional.of(m2));

        when(artistScorer.calculateScore(any(), any(), any(), any())).thenReturn(20.0);
        when(matchExplanationGenerator.generateReasons(any(), any())).thenReturn(List.of("You both love Band X"));

        MatchDetailResponse details = matchService.getMatchDetails("u1", "u2");

        assertNotNull(details);
        assertEquals("u2", details.getTargetUserId());
        assertEquals("User 2", details.getDisplayName());
        assertTrue(details.getSharedArtists().contains("Band X"));
        assertTrue(details.getSharedGenres().contains("Rock"));
    }
}
