package spotify.music.match.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import spotify.music.match.dto.IcebreakerResponse;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.repository.UserMusicRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.impl.IcebreakerServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class IcebreakerServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMusicRepository userMusicRepository;

    @InjectMocks
    private IcebreakerServiceImpl icebreakerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGenerateIcebreakerSharedArtists() {
        User u1 = User.builder().id("u1").displayName("Alice").email("alice@test.com").build();
        User u2 = User.builder().id("u2").displayName("Bob").email("bob@test.com").build();

        UserMusic m1 = UserMusic.builder().userId("u1").topArtists(List.of("Coldplay", "Drake")).build();
        UserMusic m2 = UserMusic.builder().userId("u2").topArtists(List.of("Coldplay", "Adele")).build();

        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(u1));
        when(userRepository.findById("u2")).thenReturn(Optional.of(u2));
        when(userMusicRepository.findByUserId("u1")).thenReturn(Optional.of(m1));
        when(userMusicRepository.findByUserId("u2")).thenReturn(Optional.of(m2));

        IcebreakerResponse response = icebreakerService.generateIcebreaker("alice@test.com", "u2");

        assertNotNull(response);
        assertEquals("u2", response.getTargetUserId());
        assertTrue(response.getSharedArtists().contains("Coldplay"));
        assertTrue(response.getIcebreaker().contains("Coldplay"));
    }
}
