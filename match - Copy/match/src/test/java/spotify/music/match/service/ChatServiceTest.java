package spotify.music.match.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import spotify.music.match.dto.Friend.MessageResponse;
import spotify.music.match.dto.Friend.MessageSendRequest;
import spotify.music.match.entity.Message;
import spotify.music.match.entity.User;
import spotify.music.match.repository.MessageRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.impl.ChatServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ChatServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ChatServiceImpl chatService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSendMessageSuccess() {
        User sender = User.builder().id("s1").email("sender@test.com").displayName("Sender").build();
        User receiver = User.builder().id("r1").email("receiver@test.com").displayName("Receiver").build();

        when(userRepository.findByEmail("sender@test.com")).thenReturn(Optional.of(sender));
        when(userRepository.findById("r1")).thenReturn(Optional.of(receiver));

        Message savedMessage = Message.builder()
                .id("m1")
                .senderId("s1")
                .receiverId("r1")
                .content("Hello World")
                .read(false)
                .build();
        when(messageRepository.save(any())).thenReturn(savedMessage);

        MessageSendRequest request = new MessageSendRequest();
        request.setReceiverId("r1");
        request.setContent("Hello World");

        MessageResponse response = chatService.sendMessage("sender@test.com", request);

        assertNotNull(response);
        assertEquals("m1", response.getId());
        assertEquals("s1", response.getSenderId());
        assertEquals("r1", response.getReceiverId());
        assertEquals("Hello World", response.getContent());
    }

    @Test
    void testGetUnreadCount() {
        User user = User.builder().id("u1").email("user@test.com").build();
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(messageRepository.countByReceiverIdAndReadFalse("u1")).thenReturn(5L);

        long unreadCount = chatService.getUnreadCount("user@test.com");
        assertEquals(5L, unreadCount);
    }
}
