package aoc2026.day9;

import global.GridUtils;

import java.util.ArrayList;
import java.util.List;

public class Accumulator {
    // State
    List<char[]> rows = new ArrayList<>();

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        rows.add(parsedLine.chars);
        return this;
    }

    // Extract solution
    public String star1() {
        char[][] grid = rows.toArray(new char[0][0]);

        boolean changes;
        do {
            changes = false;
            for (int row = 0; row < grid.length; row++) {
                for (int column = 0; column < grid[row].length; column++) {
                    changes |= determine(grid, row, column);
                }
            }
        } while (changes);

        long cost = calculateCost(grid);

        long numDots = 0L;
        for (char[] row : grid) {
            for (char item : row) {
                System.out.print(item);
                if (item == '.') {
                    numDots++;
                }
            }
            System.out.println();
        }

        System.out.println(numDots);
        return Long.toString(cost);
    }

    private boolean isBlockedAbove(char above) {
        return above == '#' || above == '-' || above == 'L' || above == 'J';
    }

    private boolean isBoundAbove(char above) {
        return above == '|' || above == 'F' || above == '7';
    }

    private boolean isBlockedBelow(char below) {
        return below == '#' || below == '-' || below == 'F' || below == '7';
    }

    private boolean isBoundBelow(char below) {
        return below == '|' || below == 'L' || below == 'J';
    }

    private boolean isBlockedLeft(char left) {
        return left == '#' || left == '|' || left == '7' || left == 'J';
    }

    private boolean isBoundLeft(char left) {
        return left == '-' || left == 'F' || left == 'L';
    }

    private boolean isBlockedRight(char right) {
        return right == '#' || right == '|' || right == 'L' || right == 'F';
    }

    private boolean isBoundRight(char right) {
        return right == '-' || right == '7' || right == 'J';
    }

    private boolean determine(char[][] grid, int row, int column) {
        char content = read(grid, row, column);
        if (content != '.') {
            return false; // not a damaged trace, no change to make
        }
        char above = read(grid, row-1, column);
        char below = read(grid, row+1, column);
        char left = read(grid, row, column-1);
        char right = read(grid, row, column+1);
        byte possibilities = 0b111111; // -|FJL7
        if (isBlockedAbove(above)) {
            possibilities &= 0b101001;
        }
        if (isBoundAbove(above)) {
            possibilities &= 0b010110;
        }
        if (isBlockedBelow(below)) {
            possibilities &= 0b100110;
        }
        if (isBoundBelow(below)) {
            possibilities &= 0b011001;
        }
        if (isBlockedLeft(left)) {
            possibilities &= 0b011010;
        }
        if (isBoundLeft(left)) {
            possibilities &= 0b100101;
        }
        if (isBlockedRight(right)) {
            possibilities &= 0b010101;
        }
        if (isBoundRight(right)) {
            possibilities &= 0b101010;
        }
        char onlyPossibility = switch (possibilities) {
            case 0b100000 -> '-';
            case 0b010000 -> '|';
            case 0b001000 -> 'F';
            case 0b000100 -> 'J';
            case 0b000010 -> 'L';
            case 0b000001 -> '7';
            default -> '.';
        };
        if (onlyPossibility == '.') {
            return false; // could not determine new value
        }
        grid[row][column] = onlyPossibility;
        return true;
    }

    private char read(char[][] grid, int row, int column) {
        if (row < 0 || row >= grid.length) {
            return '#';
        }
        if (column < 0 || column >= grid[row].length) {
            return '#';
        }
        return grid[row][column];
    }

    private long calculateCost(char[][] grid) {
        long runningTotal = 0L;
        for (int row = 0; row < grid.length; row++) {
            for (int column = 0; column < grid[row].length; column++) {
                int positionFactor = 1 + row + (column * 1000);
                runningTotal += positionFactor * costOfTrace(grid[row][column]);
            }
        }
        return runningTotal;
    }

    private long costOfTrace(char trace) {
        return switch (trace) {
            case '|' -> 2L;
            case '-' -> 3L;
            case 'F' -> 5L;
            case '7' -> 7L;
            case 'L' -> 11L;
            case 'J' -> 13L;
            default -> 0L;
        };
    }
}
