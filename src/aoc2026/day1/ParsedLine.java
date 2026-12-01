package aoc2026.day1;

public class ParsedLine {

    // State
    Long id;

    // Parsing
    public ParsedLine(String line) {
        this.id = Long.parseLong(line);
    }

}