package spotify.music.match.service.impl;

import org.springframework.stereotype.Service;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.repository.UserMusicRepository;
import spotify.music.match.service.UserMusicService;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserMusicServiceImpl implements UserMusicService {

    private final UserMusicRepository userMusicRepository;

    public UserMusicServiceImpl(UserMusicRepository userMusicRepository) {
        this.userMusicRepository = userMusicRepository;
    }

    @Override
    public UserMusic saveUserMusic(UserMusic userMusic) {
        userMusic.setLastSyncedAt(LocalDateTime.now());
        return userMusicRepository.save(userMusic);
    }

    @Override
    public Optional<UserMusic> getUserMusicByUserId(String userId) {
        return userMusicRepository.findByUserId(userId);
    }

    @Override
    public UserMusic updateUserMusic(UserMusic userMusic) {
        userMusic.setLastSyncedAt(LocalDateTime.now());
        return userMusicRepository.save(userMusic);
    }

    @Override
    public void deleteUserMusic(String userId) {

        Optional<UserMusic> music =
                userMusicRepository.findByUserId(userId);

        music.ifPresent(userMusicRepository::delete);
    }
}