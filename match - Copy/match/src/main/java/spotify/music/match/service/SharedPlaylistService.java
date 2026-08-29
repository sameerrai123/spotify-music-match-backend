package spotify.music.match.service;

import spotify.music.match.dto.*;

import java.util.List;

public interface SharedPlaylistService {

    SharedPlaylistResponse createPlaylist(String userEmail, SharedPlaylistRequest request);

    List<SharedPlaylistResponse> getUserPlaylists(String userEmail);

    SharedPlaylistResponse getPlaylistById(String userEmail, String playlistId);

    SharedPlaylistResponse addCollaborator(String userEmail, String playlistId, InviteCollaboratorRequest request);

    SharedPlaylistResponse addTracks(String userEmail, String playlistId, AddTracksRequest request);

    SharedPlaylistResponse removeTrack(String userEmail, String playlistId, String trackName);

    void deletePlaylist(String userEmail, String playlistId);
}
