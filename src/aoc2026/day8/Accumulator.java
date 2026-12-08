package aoc2026.day8;

public class Accumulator {
    // State
    String seed;
    int passwordStart;
    int passwordLength;

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        if (parsedLine.seed != null) {
            seed = parsedLine.seed;
        }
        if (parsedLine.passwordStart != 0) {
            passwordStart = parsedLine.passwordStart;
        }
        if (parsedLine.passwordLength != 0) {
            passwordLength = parsedLine.passwordLength;
        }
        return this;
    }

    // Extract solution
    public String star1() {
        StringBuilder extendedSeed = new StringBuilder(seed);
        int n = 0;
        while (extendedSeed.length() <= passwordStart + passwordLength) {
            int stringIndex = 2 * n;
            for (int i = stringIndex; i >= n; i--) {
                extendedSeed.append(extendedSeed.charAt(i));
            }
            n++;
        }
        return extendedSeed.substring(passwordStart - 1, passwordStart + passwordLength - 1);
    }
}
