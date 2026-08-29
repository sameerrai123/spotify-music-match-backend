package spotify.music.match.service;


import spotify.music.match.entity.UserMusic;

import java.util.List;


public interface MatchExplanationGenerator {


    List<String> generateReasons(
            UserMusic music1,
            UserMusic music2
    );

}
