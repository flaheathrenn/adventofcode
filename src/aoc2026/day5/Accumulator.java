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
                newLongs.add(fancyGuard(l, button));
            }
        }
        longs.addAll(newLongs);
    }

    private long fancyGuard(long l, LongFunction<Long> function) {
        long putativeResult = function.apply(l);
        return putativeResult > 9999 ? l : putativeResult;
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

    public String star2() {
        Set<Long> start = new HashSet<>();
        start.add(0L);
        int currentSetSize = start.size();
        while (true) {
            expandSet(start, buttons);
            if (start.size() == currentSetSize) {
                break;
            }
            currentSetSize = start.size();
        }
        return start.stream().reduce(Long::sum).map(String::valueOf).orElse("***ERROR***");
    }
}
