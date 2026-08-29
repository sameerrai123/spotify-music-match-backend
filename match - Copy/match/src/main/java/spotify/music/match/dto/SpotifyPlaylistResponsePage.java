package spotify.music.match.dto;

import lombok.Data;

import java.util.List;

@Data
public class SpotifyPlaylistResponsePage {

    private List<SpotifyPlaylistResponse> items;

    private Integer total;

    private String next;  //for pagination , it tell wether next page exists
}