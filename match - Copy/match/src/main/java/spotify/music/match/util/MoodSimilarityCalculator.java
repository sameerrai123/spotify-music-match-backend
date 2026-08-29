package spotify.music.match.util;

import org.springframework.stereotype.Component;

@Component
public class MoodSimilarityCalculator {


    public double calculateSimilarity(Double value1, Double value2) {


        if(value1 == null || value2 == null){
            return 0;
        }


        double difference = Math.abs(value1 - value2);


        return (1 - difference) * 100;
    }
}
