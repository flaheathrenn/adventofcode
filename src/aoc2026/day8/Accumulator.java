package aoc2026.day8;

public class Accumulator {
    // State
    String seed;
    long passwordStart;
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
        return calculatePassword();
    }

    public String star2() {
        passwordStart += 100000000000000L;
        return calculatePassword();
    }

    private String calculatePassword() {
        StringBuilder password = new StringBuilder();
        for (long x = passwordStart; x < passwordStart + passwordLength; x++) {
            long characterPosition = x;
            long s = seed.length();
            while (characterPosition > s) {
                characterPosition = reduceIndex(characterPosition, s);
            }
            password.append(seed.charAt((int) characterPosition - 1));
        }
        return password.toString();
    }

    /**
     * Step n adds n characters to end of string.
     * So by end of step n we have added Tn characters to end of string.
     * So by end of step n string is s+Tn characters long, where s is seed length.
     * So character at position x was added during step n where Tn is the smallest triangle number
     *      greater than or equal to (x-s).
     * When precisely during that step? It was added as the pth character of that step, where p is
     *      the difference between (x-s) and T(n-1).
     * e.g. if seed length is 5, character 9 was added during step 3 (as T3 = 6 is the smallest
     *      triangle number greater than or equal to 4), and it was the 3rd character written
     *      during that step (as 3 = 6-3).
     * Thus, character x is a copy of character (2 * n) - p.
     * Thus, character 9 is a copy of character 2 * 3 - 3 = 3.
     * So character 9 is a copy of character 3.
     * And character 60 was added during step... 10, because T(10) is 55, and it was the
     *      last (10th) character added during that step, i.e. p is 10 (55-45).
     *      That makes it a copy of character (2 * 10) - 10 = 10.
     * Character 10 was added during step 3, because T(3) is 6, and p = 5-3 = 2.
     *      So it's a copy of character (2 * 3) - 2 = 4. Which means it's a d. Which is correct.
     */

    private long reduceIndex(long x, long s) {
        long n = lowestNSuchThatTnIsAtLeastX(x-s);
        long tnMinusOne = t(n-1);
        long p = (x-s) - tnMinusOne;
        return (2 * n) - p;
    }

    private long t(long n) {
        return (n * (n+1)) / 2;
    }

    private long lowestNSuchThatTnIsAtLeastX(long x) {
        return ((long) (Math.ceil((Math.sqrt(8.0d * x + 1) - 1) / 2L)));
    }
}
