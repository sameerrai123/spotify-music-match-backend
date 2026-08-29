package spotify.music.match.util;

import org.springframework.stereotype.Component;

@Component
public class NumberSimilarityCalculator {


    public double calculateSimilarity(
            Integer value1,
            Integer value2
    ) {

        if(value1 == null || value2 == null){
            return 0;
        }


        int max = Math.max(value1, value2);

        if(max == 0){
            return 100;
        }


        double difference = Math.abs(value1 - value2);


        return (1 - (difference / max)) * 100;
    }
}