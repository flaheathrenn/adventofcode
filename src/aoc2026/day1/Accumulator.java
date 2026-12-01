package aoc2026.day1;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class Accumulator {
    // State
    Map<Long, Integer> frequencyMap = new HashMap<>();

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        if (frequencyMap.containsKey(parsedLine.id)) {
            frequencyMap.put(parsedLine.id, frequencyMap.get(parsedLine.id) + 1);
        } else {
            frequencyMap.put(parsedLine.id, 1);
        }
        return this;
    }

    // Extract solution
    public String star1() {
        return frequencyMap.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .limit(3L)
                .peek(e -> System.out.println(e.getKey() + ": " + e.getValue()))
                .map(Map.Entry::getKey)
                .reduce(1L, Math::multiplyExact)
                .toString();
    }

    public String star2() {
        return frequencyMap.entrySet().stream()
                .sorted(Comparator.comparingInt(Map.Entry::getValue))
                .limit(3L)
                .peek(e -> System.out.println(e.getKey() + ": " + e.getValue()))
                .map(Map.Entry::getKey)
                .reduce(1L, Math::multiplyExact)
                .toString();
    }
}
