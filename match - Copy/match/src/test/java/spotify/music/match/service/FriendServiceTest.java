package spotify.music.match.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import spotify.music.match.dto.Friend.FriendRequestCreateRequest;
import spotify.music.match.dto.Friend.FriendRequestResponse;
import spotify.music.match.entity.FriendRequest;
import spotify.music.match.entity.User;
import spotify.music.match.enums.FriendRequestStatus;
import spotify.music.match.repository.FriendRequestRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.impl.FriendServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class FriendServiceTest {

    @Mock
    private FriendRequestRepository friendRequestRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private FriendServiceImpl friendService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSendRequestSuccess() {
        User sender = User.builder().id("s1").email("sender@test.com").displayName("Sender").build();
        User receiver = User.builder().id("r1").email("receiver@test.com").displayName("Receiver").build();

        when(userRepository.findByEmail("sender@test.com")).thenReturn(Optional.of(sender));
        when(userRepository.findById("r1")).thenReturn(Optional.of(receiver));
        when(friendRequestRepository.findBySenderIdAndReceiverId("s1", "r1")).thenReturn(Optional.empty());

        FriendRequest saved = FriendRequest.builder()
                .id("fr1")
                .senderId("s1")
                .receiverId("r1")
                .status(FriendRequestStatus.PENDING)
                .build();
        when(friendRequestRepository.save(any())).thenReturn(saved);

        FriendRequestCreateRequest req = new FriendRequestCreateRequest();
        req.setReceiverId("r1");

        FriendRequestResponse response = friendService.sendRequest("sender@test.com", req);
        assertNotNull(response);
        assertEquals("s1", response.getSenderId());
        assertEquals("r1", response.getReceiverId());
        assertEquals(FriendRequestStatus.PENDING, response.getStatus());
    }

    @Test
    void testAcceptRequestSuccess() {
        User receiver = User.builder().id("r1").email("receiver@test.com").build();
        FriendRequest existing = FriendRequest.builder()
                .id("fr1")
                .senderId("s1")
                .receiverId("r1")
                .status(FriendRequestStatus.PENDING)
                .build();

        when(userRepository.findByEmail("receiver@test.com")).thenReturn(Optional.of(receiver));
        when(friendRequestRepository.findById("fr1")).thenReturn(Optional.of(existing));
        when(friendRequestRepository.save(any())).thenReturn(existing);

        FriendRequestResponse response = friendService.acceptRequest("receiver@test.com", "fr1");
        assertNotNull(response);
        assertEquals(FriendRequestStatus.ACCEPTED, response.getStatus());
    }
}
