package spotify.music.match.service;

import spotify.music.match.entity.User;

import java.util.Optional;

//extends used for inheriatnce

//while for inheriting or extending  interface class  we use implements not extends

public interface UserService {
//interface because we will only declare methods without body so
    User saveUser(User user);

    Optional<User> getUserById(String id);

    Optional<User> getUserBySpotifyId(String spotifyId);

    Optional<User> getUserByEmail(String email);

    User updateUser(User user);

    void deleteUser(String id);

    spotify.music.match.dto.UserProfileResponse getCurrentUserProfile(String email);

    spotify.music.match.dto.UserProfileResponse updateUserProfile(String email, spotify.music.match.dto.UserUpdateRequest request);

    spotify.music.match.dto.UserProfileResponse getUserProfileById(String id);

    java.util.List<spotify.music.match.dto.UserProfileResponse> searchUsers(String query);

    java.util.List<spotify.music.match.dto.NearbyUserResponse> findNearbyUsers(String email, Double lat, Double lng, Double radiusKm);
}

/*
 Remember, this contains what operations our application supports,
 not how they are implemented.

 and their implemntation is done yani this userservice methods are implemented
 or derived in userserviceimpl

 yani userservice only methode declare (yani what operations are avilable)
 userserviceimpl method derived their implemnttion codes ( how those operations work)

 makes code look cleaner
 */