package aoc2026.day5;

import java.util.HashSet;
import java.util.Set;
import java.util.function.LongFunction;

public class Accumulator {
    // State
    Set<LongFunction<Long>> buttons;

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        buttons = parseButtons(parsedLine.buttonSpecs);
        return this;
    }

    private Set<LongFunction<Long>> parseButtons(String[] buttonSpecs) {
        Set<LongFunction<Long>> buttons = new HashSet<>();
        for (String buttonSpec : buttonSpecs) {
            if (buttonSpec.length() == 3) {
                // [A] case
                buttons.add(x -> x * 10L + Integer.parseInt(buttonSpec.substring(1, 2)));
                continue;
            }
            if (buttonSpec.charAt(1) == '*') {
                // [*A] case
                buttons.add(x -> x * Integer.parseInt(buttonSpec.substring(2, 3)));
                continue;
            }
            if (buttonSpec.charAt(1) == '/') {
                // [/A] case
                buttons.add(x -> Math.floorDiv(x, Integer.parseInt(buttonSpec.substring(2, 3))));
                continue;
            }
            if (buttonSpec.charAt(2) == '-') {
                // [A->B] case
                buttons.add(x -> Long.parseLong(Long.toString(x).replaceAll(buttonSpec.substring(1,2), buttonSpec.substring(4,5))));
                continue;
            }
            if (buttonSpec.charAt(1) == 'o') {
                // [oct] case
                buttons.add(x -> Long.parseLong(Long.toString(x, 8)));
                continue;
            }
            if (buttonSpec.charAt(1) == 'b') {
                // [bksp] case
                buttons.add(x -> x / 10);
                continue;
            }
            throw new IllegalStateException("Unrecognised button specification: " + buttonSpec);
        }
        return buttons;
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

    private Set<Long> newLongs(Set<Long> longs, Set<LongFunction<Long>> buttons) {
        Set<Long> newLongs = new HashSet<>();
        for (long l : longs) {
            for (var button : buttons) {
                newLongs.add(fancyGuard(l, button));
            }
        }
        return newLongs;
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
        Set<Long> allLongs = new HashSet<>();
        allLongs.add(0L);
        Set<Long> newLongs = newLongs(allLongs, buttons);
        newLongs.removeAll(allLongs);
        while (!newLongs.isEmpty()) {
            allLongs.addAll(newLongs);
            newLongs = newLongs(newLongs, buttons);
            newLongs.removeAll(allLongs);
        }
        return allLongs.stream().reduce(Long::sum).map(String::valueOf).orElse("***ERROR***");
    }
}
