package aoc2026.day8;

public class ParsedLine {

    // State
    String seed;
    int passwordStart;
    int passwordLength;


    // Parsing
    public ParsedLine(String line) {
        if (line.startsWith("Seed: ")) {
            seed = line.substring("Seed: ".length());
            return;
        }
        if (line.startsWith("Password start: ")) {
            passwordStart = Integer.parseInt(line.substring("Password start: ".length()));
            return;
        }
        if (line.startsWith("Password length: ")) {
            passwordLength = Integer.parseInt(line.substring("Password length: ".length()));
            return;
        }
    }

}