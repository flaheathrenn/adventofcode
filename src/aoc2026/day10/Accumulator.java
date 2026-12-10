package aoc2026.day10;

import java.util.HashSet;
import java.util.Set;

public class Accumulator {
    // State
    Region currentRegion = new Region();
    int currentRow = 0;
    long value = 1L;

    record Coordinate(int row, int column) {
        Set<Coordinate> adjacencies() {
            return new HashSet<>(Set.of(new Coordinate(row - 1, column),
                    new Coordinate(row + 1, column),
                    new Coordinate(row, column - 1),
                    new Coordinate(row, column + 1)));
        }
    }

    class Region {
        Set<Coordinate> robotPositions = new HashSet<>();
        Set<Coordinate> dotPositions = new HashSet<>();
        Set<Coordinate> shelterPositions = new HashSet<>();

        int value() {
            int totalValue = 0;
            for (Coordinate robot : robotPositions) {
                totalValue += calculateDistanceToS(robot, dotPositions, shelterPositions);
                System.out.println("totalValue: " + totalValue);
            }
            return totalValue;
        }

        private int calculateDistanceToS(Coordinate robot, Set<Coordinate> dotPositions, Set<Coordinate> shelterPositions) {
            return calculateDistanceToS(robot, dotPositions, shelterPositions, Integer.MAX_VALUE, new HashSet<>());
        }

        private int calculateDistanceToS(Coordinate start, Set<Coordinate> dotPositions, Set<Coordinate> shelterPositions,
                                         int currentMinDistance, Set<Coordinate> pathUpToHere) {
            var currentPath = new HashSet<>(pathUpToHere);
            currentPath.add(start);
            if (currentPath.size() == currentMinDistance) {
                return currentMinDistance;
            }
            Set<Coordinate> adjacentShelters = start.adjacencies();
            adjacentShelters.retainAll(shelterPositions);
            if (!adjacentShelters.isEmpty()) {
                return pathUpToHere.size() + 1;
            }
            Set<Coordinate> nextSteps = start.adjacencies();
            nextSteps.retainAll(dotPositions);
            nextSteps.removeAll(currentPath); // no backtracking
            if (nextSteps.isEmpty()) {
                return currentMinDistance; // dead end
            }
            for (Coordinate nextStep : nextSteps) {
                int distanceVia = calculateDistanceToS(nextStep, dotPositions, shelterPositions, currentMinDistance, currentPath);
                currentMinDistance = Math.min(currentMinDistance, distanceVia);
            }
            return currentMinDistance;
        }
    }

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        if (parsedLine.isBlank) {
            // finish old region
            value *= currentRegion.value();
            System.out.println("Current value: " + value);

            // start new region
            currentRegion = new Region();
            currentRow = 0;
        } else {
            for (int i = 0; i < parsedLine.splitLine.length; i++) {
                switch (parsedLine.splitLine[i]) {
                    case "@" -> currentRegion.robotPositions.add(new Coordinate(currentRow, i));
                    case "." -> currentRegion.dotPositions.add(new Coordinate(currentRow, i));
                    case "S" -> currentRegion.shelterPositions.add(new Coordinate(currentRow, i));
                    default -> {} // no op
                }
            }
            currentRow++;
        }
        return this;
    }

    // Extract solution
    public String star1() {
        return Long.toString(value);
    }
}
