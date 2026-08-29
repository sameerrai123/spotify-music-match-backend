package spotify.music.match.service.impl;


import org.springframework.stereotype.Service;
import spotify.music.match.entity.UserMusic;
import spotify.music.match.service.MatchExplanationGenerator;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;



@Service
public class MatchExplanationGeneratorImpl
        implements MatchExplanationGenerator {



    @Override
    public List<String> generateReasons(
            UserMusic music1,
            UserMusic music2) {


        List<String> reasons = new ArrayList<>();


        Set<String> artists =
                new HashSet<>(music1.getTopArtists());


        artists.retainAll(
                music2.getTopArtists()
        );


        if(!artists.isEmpty()){

            reasons.add(
                    "You both love "
                            + artists
            );

        }



        Set<String> genres =
                new HashSet<>(music1.getGenres());


        genres.retainAll(
                music2.getGenres()
        );


        if(!genres.isEmpty()){

            reasons.add(
                    "You both enjoy "
                            + genres
                            + " music"
            );

        }



        return reasons;
    }
}