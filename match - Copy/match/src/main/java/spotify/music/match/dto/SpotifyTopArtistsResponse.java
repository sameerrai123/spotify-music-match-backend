package spotify.music.match.dto;

import lombok.Data;

import java.util.List;

@Data
public class SpotifyTopArtistsResponse {

    private List<SpotifyArtistResponse> items;
}

/*
this is wrapper bcoz spotifyartistresponse return json noy list so convert into list using this class as mapper

 SpotifyTopArtistsResponse → represents the whole API response
SpotifyArtistResponse → represents one artist
 */