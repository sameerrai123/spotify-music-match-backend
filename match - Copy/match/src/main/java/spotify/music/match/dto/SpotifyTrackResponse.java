package spotify.music.match.dto;

import lombok.Data;

import java.util.List;

@Data
public class SpotifyTrackResponse {

    private String id;

    private String name;

    private List<SpotifyArtistResponse> artists;
}