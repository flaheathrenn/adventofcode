package aoc2026.day4;

public class Accumulator {
    // State
    long star1cost = 0L;
    StringBuilder giantBarcode = new StringBuilder();

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        String barcode = parsedLine.line;
        giantBarcode.append(barcode);
        star1cost += calculatePatternLength(barcode);
        return this;
    }

    private long calculatePatternLength(String barcode) {
        segmentLength: for (int segmentLength = 1; segmentLength <= barcode.length(); segmentLength++) {
            char[] pattern = new char[segmentLength];
            for (int i = 0; i < barcode.length(); i++) {
                char charOfTarget = barcode.charAt(i);
                int slot = i % segmentLength;
                if (pattern[slot] == 0 || pattern[slot] == '?') {
                    // no definite character for this slot yet
                    pattern[slot] = charOfTarget;
                } else if (charOfTarget != '?' && pattern[slot] != charOfTarget) {
                    // mismatch
                    continue segmentLength;
                }
            }
            // read the whole barcode without breaking so we must be okay
            // System.out.printf("Can print barcode %s with pattern %s at cost %d%n", barcode, new String(pattern), pattern.length);
            return pattern.length;
        }
        throw new IllegalStateException();
    }

    // Extract solution
    public String star1() {
        return Long.toString(star1cost);
    }

    public String star2() {
        return Long.toString(calculatePatternLength(giantBarcode.toString()));
    }
}
