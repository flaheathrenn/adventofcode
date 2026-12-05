package aoc2026.day5;

import java.util.HashSet;
import java.util.Set;
import java.util.function.LongFunction;

public class Accumulator {
    // State
    Set<LongFunction<Long>> buttons;

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        buttons = parsedLine.buttons;
        return this;
    }

    private void expandSet(Set<Long> longs, Set<LongFunction<Long>> buttons) {
        Set<Long> newLongs = new HashSet<>();
        for (long l : longs) {
            for (var button : buttons) {
                newLongs.add(button.apply(l));
            }
        }
        longs.addAll(newLongs);
    }

    // Extract solution
    public String star1() {
        Set<Long> start = new HashSet<>();
        start.add(0L);
        expandSet(start, buttons);
        expandSet(start, buttons);
        expandSet(start, buttons);
        return start.stream().reduce(Long::sum).map(String::valueOf).orElse("***ERROR***");
    }
}
