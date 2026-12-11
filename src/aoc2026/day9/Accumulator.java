package aoc2026.day9;

import global.GridUtils.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static global.GridUtils.Direction.*;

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
        determineUnambiguousTraces(grid);
        long cost = calculateCost(grid);
        return Long.toString(cost);
    }

    public String star2() {
        char[][] grid = rows.toArray(new char[0][0]);
        determineUnambiguousTraces(grid);

        int numberOfNonObstructions = 0;
        for (char[] chars : grid) {
            for (char aChar : chars) {
                if (aChar != '#') {
                    numberOfNonObstructions++;
                }
            }
        }

        GridCoordinate startCoordinate = new GridCoordinate(1, 4); // needs to be a non-. non-#

        char[][] completedGrid = traverse(grid, startCoordinate, Direction.UP, 0, startCoordinate, numberOfNonObstructions);
        if (completedGrid == null) {
            throw new IllegalStateException();
        }

        return Long.toString(calculateCost(completedGrid));
    }

    private void determineUnambiguousTraces(char[][] grid) {
        boolean changes;
        do {
            changes = false;
            for (int row = 0; row < grid.length; row++) {
                for (int column = 0; column < grid[row].length; column++) {
                    changes |= determine(grid, row, column);
                }
            }
        } while (changes);
    }

    char[][] traverse(char[][] grid, GridCoordinate position, Direction entryDirection,
                      int distanceTraversed, GridCoordinate startPosition, int numberOfNonObstructions) {
//        GridUtils.prettyPrint(grid);
//        System.out.println(distanceTraversed);
//        System.out.println(position);
        // move
        Direction directionToMove = switch (position.read(grid)) {
            case '-' -> entryDirection == LEFT ? LEFT : RIGHT;
            case '|' -> entryDirection == UP ? UP : DOWN;
            case 'F' -> entryDirection == UP ? RIGHT : DOWN;
            case 'J' -> entryDirection == DOWN ? LEFT : UP;
            case '7' -> entryDirection == UP ? LEFT : DOWN;
            case 'L' -> entryDirection == DOWN ? RIGHT : UP;
            default -> throw new IllegalStateException();
        };
        GridCoordinate newPosition = position.step(directionToMove);
        distanceTraversed++;
        if (newPosition.equals(startPosition)) { // we've returned to start
            if (distanceTraversed == numberOfNonObstructions) {
                // we've crossed every square so this must be a complete loop
                return grid; // wahoo!
            } else {
                return null; // not wahoo
            }
        }
        // otherwise
        char charAt = newPosition.read(grid);
        if (charAt != '.') {
            // just continue
            return traverse(grid, newPosition, directionToMove, distanceTraversed, startPosition, numberOfNonObstructions);
        }
        // fill and continue
        byte possibilities = getPossibilities(grid, newPosition.i(), newPosition.j());
        if (possibilities == 0b0) {
            // no possible characters go here
            return null;
        }
        char[] possibilitiesArray = translatePossibilities(possibilities);
        // System.out.println("Possibilities for " + newPosition + ": " + Arrays.toString(possibilitiesArray));
        for (char possibility : translatePossibilities(possibilities)) {
            char[][] newGrid = copy(grid);
            newPosition.write(newGrid, possibility);
            // GridUtils.prettyPrint(newGrid);
            char[][] result = traverse(newGrid, newPosition, directionToMove, distanceTraversed, startPosition, numberOfNonObstructions);
            if (result != null) {
                return result;
            }
            // System.out.println("Reached a null condition, unwinding...");
        }
        return null;
    }

    private char[][] copy(char[][] original) {
        char[][] result = new char[original.length][];
        for (int i = 0; i < original.length; i++) {
            result[i] = Arrays.copyOf(original[i], original[i].length);
        }
        return result;
    }

    private char[] translatePossibilities(byte possibilities) {
        char[] result = new char[6];
        int i = 0;
        if ((possibilities & 0b100000) == 0b100000) {
            result[i] = '-';
            i++;
        }
        if ((possibilities & 0b010000) == 0b010000) {
            result[i] = '|';
            i++;
        }
        if ((possibilities & 0b001000) == 0b001000) {
            result[i] = 'F';
            i++;
        }
        if ((possibilities & 0b000100) == 0b000100) {
            result[i] = 'J';
            i++;
        }
        if ((possibilities & 0b000010) == 0b000010) {
            result[i] = 'L';
            i++;
        }
        if ((possibilities & 0b000001) == 0b000001) {
            result[i] = '7';
            i++;
        }
        return Arrays.copyOf(result, i);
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
        byte possibilities = getPossibilities(grid, row, column);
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

    private byte getPossibilities(char[][] grid, int row, int column) {
        char above = read(grid, row - 1, column);
        char below = read(grid, row + 1, column);
        char left = read(grid, row, column - 1);
        char right = read(grid, row, column + 1);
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
        return possibilities;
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