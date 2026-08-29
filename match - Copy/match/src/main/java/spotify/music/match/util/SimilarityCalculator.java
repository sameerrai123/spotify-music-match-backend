package spotify.music.match.util;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class SimilarityCalculator {

    public double calculateSimilarity(List<String> list1,
                                      List<String> list2) {

        if (list1 == null || list2 == null) {
            return 0;
        }

        if (list1.isEmpty() || list2.isEmpty()) {
            return 0;
        }

        Set<String> firstSet = new HashSet<>(list1);

        int common = 0;

        for (String item : list2) {

            if (firstSet.contains(item)) {
                common++;
            }

        }

        int max = Math.max(list1.size(), list2.size());

        return ((double) common / max) * 100;
    }
}