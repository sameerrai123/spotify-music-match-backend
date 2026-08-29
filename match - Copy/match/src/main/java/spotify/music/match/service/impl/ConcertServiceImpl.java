package spotify.music.match.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import spotify.music.match.dto.ConcertBuddyResponse;
import spotify.music.match.dto.ConcertRequest;
import spotify.music.match.dto.ConcertResponse;
import spotify.music.match.dto.UserProfileResponse;
import spotify.music.match.entity.Concert;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserConcert;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.exception.UserNotFoundException;
import spotify.music.match.repository.ConcertRepository;
import spotify.music.match.repository.UserConcertRepository;
import spotify.music.match.repository.UserMusicRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.ConcertService;
import spotify.music.match.service.MatchExplanationGenerator;
import spotify.music.match.service.MatchService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConcertServiceImpl implements ConcertService {

    private final ConcertRepository concertRepository;
    private final UserConcertRepository userConcertRepository;
    private final UserRepository userRepository;
    private final UserMusicRepository userMusicRepository;
    private final MatchService matchService;
    private final MatchExplanationGenerator matchExplanationGenerator;

    @Override
    public ConcertResponse createConcert(ConcertRequest request) {
        Concert concert = Concert.builder()
                .concertName(request.getConcertName())
                .artistName(request.getArtistName())
                .venue(request.getVenue())
                .city(request.getCity())
                .eventDate(request.getEventDate())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();

        Concert saved = concertRepository.save(concert);
        return mapToResponse(saved, null);
    }

    @Override
    public List<ConcertResponse> getAllConcerts(String search, String userEmail) {
        List<Concert> concerts;
        if (search != null && !search.isBlank()) {
            String q = search.trim();
            concerts = concertRepository
                    .findByCityContainingIgnoreCaseOrArtistNameContainingIgnoreCaseOrConcertNameContainingIgnoreCase(q, q, q);
        } else {
            concerts = concertRepository.findAll();
        }

        String userId = null;
        if (userEmail != null) {
            userId = userRepository.findByEmail(userEmail).map(User::getId).orElse(null);
        }

        final String currentUserId = userId;
        return concerts.stream()
                .map(c -> mapToResponse(c, currentUserId))
                .toList();
    }

    @Override
    public ConcertResponse getConcertById(String concertId, String userEmail) {
        Concert concert = concertRepository.findById(concertId)
                .orElseThrow(() -> new RuntimeException("Concert not found with ID: " + concertId));

        String userId = null;
        if (userEmail != null) {
            userId = userRepository.findByEmail(userEmail).map(User::getId).orElse(null);
        }
        return mapToResponse(concert, userId);
    }

    @Override
    public void joinConcert(String userEmail, String concertId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userEmail));

        Concert concert = concertRepository.findById(concertId)
                .orElseThrow(() -> new RuntimeException("Concert not found: " + concertId));

        if (!userConcertRepository.existsByUserIdAndConcertId(user.getId(), concert.getId())) {
            UserConcert userConcert = UserConcert.builder()
                    .userId(user.getId())
                    .concertId(concert.getId())
                    .build();
            userConcertRepository.save(userConcert);
        }
    }

    @Override
    public void leaveConcert(String userEmail, String concertId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userEmail));

        userConcertRepository.findByUserIdAndConcertId(user.getId(), concertId)
                .ifPresent(userConcertRepository::delete);
    }

    @Override
    public List<UserProfileResponse> getConcertAttendees(String concertId) {
        List<UserConcert> userConcerts = userConcertRepository.findByConcertId(concertId);
        List<String> userIds = userConcerts.stream().map(UserConcert::getUserId).toList();
        List<User> attendees = userRepository.findAllById(userIds);

        return attendees.stream().map(this::mapToUserProfileResponse).toList();
    }

    @Override
    public List<ConcertBuddyResponse> getConcertBuddies(String userEmail, String concertId) {
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userEmail));

        List<UserConcert> userConcerts = userConcertRepository.findByConcertId(concertId);
        List<String> attendeeIds = userConcerts.stream()
                .map(UserConcert::getUserId)
                .filter(id -> !id.equals(currentUser.getId()))
                .toList();

        List<User> attendees = userRepository.findAllById(attendeeIds);
        UserMusic currentUserMusic = userMusicRepository.findByUserId(currentUser.getId()).orElse(null);

        List<ConcertBuddyResponse> buddies = new ArrayList<>();
        for (User attendee : attendees) {
            double matchScore = 0.0;
            List<String> reasons = new ArrayList<>();

            UserMusic attendeeMusic = userMusicRepository.findByUserId(attendee.getId()).orElse(null);
            if (currentUserMusic != null && attendeeMusic != null) {
                matchScore = matchService.calculateMatchScore(currentUser.getId(), attendee.getId());
                reasons = matchExplanationGenerator.generateReasons(currentUserMusic, attendeeMusic);
            }

            buddies.add(ConcertBuddyResponse.builder()
                    .userId(attendee.getId())
                    .displayName(attendee.getDisplayName())
                    .imageUrl(attendee.getImageUrl())
                    .country(attendee.getCountry())
                    .matchPercentage(Math.round(matchScore * 10.0) / 10.0)
                    .reasons(reasons)
                    .build());
        }

        buddies.sort(Comparator.comparingDouble(ConcertBuddyResponse::getMatchPercentage).reversed());
        return buddies;
    }

    private ConcertResponse mapToResponse(Concert concert, String currentUserId) {
        long attendeeCount = userConcertRepository.countByConcertId(concert.getId());
        boolean isAttending = currentUserId != null &&
                userConcertRepository.existsByUserIdAndConcertId(currentUserId, concert.getId());

        return ConcertResponse.builder()
                .id(concert.getId())
                .concertName(concert.getConcertName())
                .artistName(concert.getArtistName())
                .venue(concert.getVenue())
                .city(concert.getCity())
                .eventDate(concert.getEventDate())
                .latitude(concert.getLatitude())
                .longitude(concert.getLongitude())
                .attendeeCount(attendeeCount)
                .isAttending(isAttending)
                .build();
    }

    private UserProfileResponse mapToUserProfileResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .spotifyId(user.getSpotifyId())
                .displayName(user.getDisplayName())
                .email(user.getEmail())
                .country(user.getCountry())
                .imageUrl(user.getImageUrl())
                .latitude(user.getLatitude())
                .longitude(user.getLongitude())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
