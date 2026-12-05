package aoc2026.day5;

public class ParsedLine {

    // State
    String[] buttonSpecs;

    // Parsing
    public ParsedLine(String line) {
        buttonSpecs = line.split(" ");
    }

}