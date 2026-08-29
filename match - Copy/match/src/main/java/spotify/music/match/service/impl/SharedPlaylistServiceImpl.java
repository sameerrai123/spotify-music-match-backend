package spotify.music.match.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import spotify.music.match.dto.*;
import spotify.music.match.entity.SharedPlaylist;
import spotify.music.match.entity.User;
import spotify.music.match.exception.UserNotFoundException;
import spotify.music.match.repository.SharedPlaylistRepository;
import spotify.music.match.repository.UserRepository;
import spotify.music.match.service.SharedPlaylistService;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SharedPlaylistServiceImpl implements SharedPlaylistService {

    private final SharedPlaylistRepository playlistRepository;
    private final UserRepository userRepository;

    @Override
    public SharedPlaylistResponse createPlaylist(String userEmail, SharedPlaylistRequest request) {
        User user = getRequiredUser(userEmail);

        SharedPlaylist playlist = SharedPlaylist.builder()
                .name(request.getName())
                .description(request.getDescription())
                .ownerId(user.getId())
                .collaboratorIds(new ArrayList<>())
                .tracks(new ArrayList<>())
                .build();

        SharedPlaylist saved = playlistRepository.save(playlist);
        return mapToResponse(saved);
    }

    @Override
    public List<SharedPlaylistResponse> getUserPlaylists(String userEmail) {
        User user = getRequiredUser(userEmail);
        List<SharedPlaylist> playlists = playlistRepository.findByOwnerIdOrCollaboratorIdsContaining(user.getId(), user.getId());
        return playlists.stream().map(this::mapToResponse).toList();
    }

    @Override
    public SharedPlaylistResponse getPlaylistById(String userEmail, String playlistId) {
        User user = getRequiredUser(userEmail);
        SharedPlaylist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist not found: " + playlistId));

        verifyAccess(user.getId(), playlist);
        return mapToResponse(playlist);
    }

    @Override
    public SharedPlaylistResponse addCollaborator(String userEmail, String playlistId, InviteCollaboratorRequest request) {
        User user = getRequiredUser(userEmail);
        SharedPlaylist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist not found: " + playlistId));

        if (!playlist.getOwnerId().equals(user.getId())) {
            throw new IllegalStateException("Only the playlist owner can invite collaborators");
        }

        String collaboratorId = request.getCollaboratorIdentifier();
        User collaborator = userRepository.findById(collaboratorId)
                .or(() -> userRepository.findByEmail(collaboratorId))
                .orElseThrow(() -> new UserNotFoundException("Collaborator user not found: " + collaboratorId));

        if (!playlist.getCollaboratorIds().contains(collaborator.getId()) && !playlist.getOwnerId().equals(collaborator.getId())) {
            playlist.getCollaboratorIds().add(collaborator.getId());
            playlistRepository.save(playlist);
        }

        return mapToResponse(playlist);
    }

    @Override
    public SharedPlaylistResponse addTracks(String userEmail, String playlistId, AddTracksRequest request) {
        User user = getRequiredUser(userEmail);
        SharedPlaylist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist not found: " + playlistId));

        verifyAccess(user.getId(), playlist);

        if (request.getTracks() != null) {
            for (String track : request.getTracks()) {
                if (!playlist.getTracks().contains(track)) {
                    playlist.getTracks().add(track);
                }
            }
            playlistRepository.save(playlist);
        }

        return mapToResponse(playlist);
    }

    @Override
    public SharedPlaylistResponse removeTrack(String userEmail, String playlistId, String trackName) {
        User user = getRequiredUser(userEmail);
        SharedPlaylist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist not found: " + playlistId));

        verifyAccess(user.getId(), playlist);

        playlist.getTracks().remove(trackName);
        playlistRepository.save(playlist);
        return mapToResponse(playlist);
    }

    @Override
    public void deletePlaylist(String userEmail, String playlistId) {
        User user = getRequiredUser(userEmail);
        SharedPlaylist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist not found: " + playlistId));

        if (!playlist.getOwnerId().equals(user.getId())) {
            throw new IllegalStateException("Only the owner can delete this playlist");
        }

        playlistRepository.delete(playlist);
    }

    private User getRequiredUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
    }

    private void verifyAccess(String userId, SharedPlaylist playlist) {
        boolean isOwner = playlist.getOwnerId().equals(userId);
        boolean isCollaborator = playlist.getCollaboratorIds() != null && playlist.getCollaboratorIds().contains(userId);
        if (!isOwner && !isCollaborator) {
            throw new IllegalStateException("You are not authorized to access or modify this playlist");
        }
    }

    private SharedPlaylistResponse mapToResponse(SharedPlaylist playlist) {
        String ownerDisplayName = userRepository.findById(playlist.getOwnerId())
                .map(User::getDisplayName)
                .orElse(null);

        return SharedPlaylistResponse.builder()
                .id(playlist.getId())
                .name(playlist.getName())
                .description(playlist.getDescription())
                .ownerId(playlist.getOwnerId())
                .ownerDisplayName(ownerDisplayName)
                .collaboratorIds(playlist.getCollaboratorIds())
                .tracks(playlist.getTracks())
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .build();
    }
}
