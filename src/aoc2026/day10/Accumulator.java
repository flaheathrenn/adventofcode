package aoc2026.day10;

import java.util.*;
import java.util.stream.Collectors;

public class Accumulator {
    // State
    Region currentRegion = new Region();
    int currentRow = 0;
    long star1value = 1L;
    long star2value = 1L;

    record Coordinate(int row, int column) {
        Set<Coordinate> adjacencies() {
            return new HashSet<>(Set.of(new Coordinate(row - 1, column),
                    new Coordinate(row + 1, column),
                    new Coordinate(row, column - 1),
                    new Coordinate(row, column + 1)));
        }

        Coordinate apply(Direction d) {
            return switch (d) {
                case UP -> new Coordinate(row - 1, column);
                case DOWN -> new Coordinate(row + 1, column);
                case LEFT -> new Coordinate(row, column - 1);
                case RIGHT -> new Coordinate(row, column + 1);
            };
        }
    }

    enum Direction {
        UP, DOWN, LEFT, RIGHT;
    }

    static class Region {
        Set<Coordinate> robotPositions = new HashSet<>();
        Set<Coordinate> dotPositions = new HashSet<>();
        Set<Coordinate> shelterPositions = new HashSet<>();

        int star2value() {
            Set<Coordinate> allValidPositions = new HashSet<>(dotPositions);
            allValidPositions.addAll(robotPositions);
            allValidPositions.addAll(shelterPositions);
            return star2value(robotPositions, allValidPositions, shelterPositions);
        }

        private int star2value(Set<Coordinate> startPositions, Set<Coordinate> allValidPositions, Set<Coordinate> shelterPositions) {
            Set<Set<Coordinate>> possibilityHorizon = new HashSet<>();
            Set<Set<Coordinate>> allPreviousPositions = new HashSet<>();
            possibilityHorizon.add(startPositions);
            allPreviousPositions.add(startPositions);
            for (int i = 1; i < Integer.MAX_VALUE; i++) {
                possibilityHorizon = possibilityHorizon.stream()
                        .flatMap(ps -> positionsReachableInOneStep(ps, allValidPositions).stream())
                        .collect(Collectors.toSet());
                possibilityHorizon.removeAll(allPreviousPositions);
                System.out.println(i + "," + possibilityHorizon.size());
                allPreviousPositions.addAll(possibilityHorizon);
                if (possibilityHorizon.contains(shelterPositions)) {
                    return i;
                }
            }
            throw new IllegalStateException();
        }

        Set<Set<Coordinate>> positionsReachableInOneStep(Set<Coordinate> currentPositions, Set<Coordinate> allValidPositions) {
            Set<Set<Coordinate>> result = new HashSet<>();
            for (Direction d : Direction.values()) {
                Set<Coordinate> newPositions = currentPositions.stream().map(p -> {
                    Coordinate newPosition = p.apply(d);
                    return allValidPositions.contains(newPosition) ? newPosition : p;
                }).collect(Collectors.toSet());
                result.add(newPositions);
            }
            return result;
        }

        int star1value() {
            int totalValue = 0;
            for (Coordinate robot : robotPositions) {
                totalValue += calculateDistanceToS(robot, dotPositions, shelterPositions);
                // System.out.println("totalValue: " + totalValue);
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
            // star 1
            star1value *= currentRegion.star1value();

            // star2
            star2value *= currentRegion.star2value();
            System.out.println("Current value: " + star2value);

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
        return Long.toString(star1value);
    }

    public String star2() {
        return Long.toString(star2value);
    }
}
