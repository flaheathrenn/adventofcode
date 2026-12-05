package aoc2026.day5;

import java.awt.*;
import java.util.HashSet;
import java.util.Set;
import java.util.function.LongFunction;

public class ParsedLine {

    // State
    Set<LongFunction<Long>> buttons = new HashSet<>();

    // Parsing
    public ParsedLine(String line) {
        String[] buttonSpecs = line.split(" ");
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
    }

}