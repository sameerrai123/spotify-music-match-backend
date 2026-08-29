package spotify.music.match.dto;

import lombok.Data;

import java.util.List;

@Data
public class SpotifyArtistResponse {

    private String id;

    private String name;

    private List<String> genres;

    private List<SpotifyImage> images;


}