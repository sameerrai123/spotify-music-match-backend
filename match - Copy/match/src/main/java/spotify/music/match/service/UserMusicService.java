package spotify.music.match.service;

import spotify.music.match.entity.UserMusic;

import java.util.Optional;

public interface UserMusicService {

    UserMusic saveUserMusic(UserMusic userMusic);

    Optional<UserMusic> getUserMusicByUserId(String userId);

    UserMusic updateUserMusic(UserMusic userMusic);

    void deleteUserMusic(String userId);
}