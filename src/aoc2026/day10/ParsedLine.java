package aoc2026.day10;

public class ParsedLine {

    // State
    boolean isBlank = false;
    String[] splitLine;

    // Parsing
    public ParsedLine(String line) {
        if (line.isBlank()) {
            isBlank = true;
        } else {
            splitLine = line.split("");
        }
    }

}