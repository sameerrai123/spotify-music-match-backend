package spotify.music.match.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import spotify.music.match.dto.NearbyUserResponse;
import spotify.music.match.dto.UserProfileResponse;
import spotify.music.match.dto.UserUpdateRequest;
import spotify.music.match.entity.User;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.exception.UserNotFoundException;
import spotify.music.match.repository.UserMusicRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.MatchExplanationGenerator;
import spotify.music.match.service.MatchService;
import spotify.music.match.service.UserService;
import spotify.music.match.util.DistanceCalculator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    private DistanceCalculator distanceCalculator;

    @Autowired(required = false)
    private MatchService matchService;

    @Autowired
    private UserMusicRepository userMusicRepository;

    @Autowired
    private MatchExplanationGenerator matchExplanationGenerator;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<User> getUserBySpotifyId(String spotifyId) {
        return userRepository.findBySpotifyId(spotifyId);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }

    @Override
    public UserProfileResponse getCurrentUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return mapToProfileResponse(user);
    }

    @Override
    public UserProfileResponse updateUserProfile(String email, UserUpdateRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        if (request.getDisplayName() != null && !request.getDisplayName().isBlank()) {
            user.setDisplayName(request.getDisplayName());
        }
        if (request.getCountry() != null) {
            user.setCountry(request.getCountry());
        }
        if (request.getImageUrl() != null) {
            user.setImageUrl(request.getImageUrl());
        }
        if (request.getLatitude() != null) {
            user.setLatitude(request.getLatitude());
        }
        if (request.getLongitude() != null) {
            user.setLongitude(request.getLongitude());
        }

        User updated = userRepository.save(user);
        return mapToProfileResponse(updated);
    }

    @Override
    public UserProfileResponse getUserProfileById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));
        return mapToProfileResponse(user);
    }

    @Override
    public List<UserProfileResponse> searchUsers(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String q = query.trim();
        List<User> users = userRepository.findByDisplayNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q);
        return users.stream().map(this::mapToProfileResponse).toList();
    }

    @Override
    public List<NearbyUserResponse> findNearbyUsers(String email, Double lat, Double lng, Double radiusKm) {
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        // Use provided lat/lng or fall back to current user's saved location
        double currentLat = (lat != null) ? lat : (currentUser.getLatitude() != null ? currentUser.getLatitude() : 0.0);
        double currentLng = (lng != null) ? lng : (currentUser.getLongitude() != null ? currentUser.getLongitude() : 0.0);
        double maxRadius = (radiusKm != null && radiusKm > 0) ? radiusKm : 50.0; // default 50km

        // Also update currentUser's location if provided explicitly
        if (lat != null && lng != null) {
            currentUser.setLatitude(lat);
            currentUser.setLongitude(lng);
            userRepository.save(currentUser);
        }

        UserMusic currentUserMusic = userMusicRepository.findByUserId(currentUser.getId()).orElse(null);
        List<User> allUsers = userRepository.findAll();
        List<NearbyUserResponse> nearbyUsers = new ArrayList<>();

        for (User otherUser : allUsers) {
            if (otherUser.getId().equals(currentUser.getId())) {
                continue;
            }
            if (otherUser.getLatitude() == null || otherUser.getLongitude() == null) {
                continue;
            }

            double distance = distanceCalculator.calculateDistance(
                    currentLat, currentLng,
                    otherUser.getLatitude(), otherUser.getLongitude()
            );

            if (distance <= maxRadius) {
                double matchScore = 0.0;
                List<String> reasons = new ArrayList<>();

                UserMusic otherUserMusic = userMusicRepository.findByUserId(otherUser.getId()).orElse(null);
                if (currentUserMusic != null && otherUserMusic != null) {
                    if (matchService != null) {
                        try {
                            matchScore = matchService.calculateMatchScore(currentUser.getId(), otherUser.getId());
                        } catch (Exception ignored) {}
                    }
                    if (matchExplanationGenerator != null) {
                        reasons = matchExplanationGenerator.generateReasons(currentUserMusic, otherUserMusic);
                    }
                }

                nearbyUsers.add(NearbyUserResponse.builder()
                        .userId(otherUser.getId())
                        .displayName(otherUser.getDisplayName())
                        .imageUrl(otherUser.getImageUrl())
                        .country(otherUser.getCountry())
                        .latitude(otherUser.getLatitude())
                        .longitude(otherUser.getLongitude())
                        .distanceKm(Math.round(distance * 10.0) / 10.0)
                        .matchPercentage(Math.round(matchScore * 10.0) / 10.0)
                        .sharedReasons(reasons)
                        .build());
            }
        }

        nearbyUsers.sort(Comparator.comparingDouble(NearbyUserResponse::getDistanceKm));
        return nearbyUsers;
    }

    private UserProfileResponse mapToProfileResponse(User user) {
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