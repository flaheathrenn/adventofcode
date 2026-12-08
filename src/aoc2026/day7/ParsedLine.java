package aoc2026.day7;

import java.util.*;
import java.util.stream.Collectors;

public class ParsedLine {

    record Coordinate(int x, int y) {}

    interface Relationship {
        Set<String> links();
        boolean fix(Map<String, Coordinate> existingValues);

        /**
         * If this relationship and the parameter relationship together imply that two labels have the
         * same coordinates, return both labels; otherwise return the empty set.
         */
        Set<String> duplicates(Relationship relationship);

        /**
         * Return a new relationship that uses the name newLabel in place of the name oldLabel,
         * or an empty optional if this wouldn't change anything.
         */
        Optional<Relationship> replaceLabel(String oldLabel, String newLabel);
    }

    record IsAtRelationship(String label, Coordinate value) implements Relationship {
        @Override
        public Set<String> links() {
            return Set.of(label);
        }

        @Override
        public boolean fix(Map<String, Coordinate> existingValues) {
            existingValues.put(label, value);
            return true;
        }

        @Override
        public Set<String> duplicates(Relationship relationship) {
            return Collections.emptySet();
        }

        @Override
        public Optional<Relationship> replaceLabel(String oldLabel, String newLabel) {
            if (label.equals(oldLabel)) {
                return Optional.of(new IsAtRelationship(newLabel, value));
            }
            return Optional.empty();
        }

    }

    record IsFromRelationship(String label, int xOffset, int yOffset, String relativeTo) implements Relationship {
        @Override
        public Set<String> links() {
            return Set.of(label, relativeTo);
        }

        @Override
        public boolean fix(Map<String, Coordinate> existingValues) {
            if (existingValues.containsKey(relativeTo)) {
                Coordinate startCoordinate = existingValues.get(relativeTo);
                existingValues.put(label, new Coordinate(startCoordinate.x() + xOffset, startCoordinate.y() + yOffset()));
                return true;
            }
            if (existingValues.containsKey(label)) {
                Coordinate startCoordinate = existingValues.get(label);
                existingValues.put(relativeTo, new Coordinate(startCoordinate.x() - xOffset, startCoordinate.y() - yOffset()));
                return true;
            }
            return false;
        }

        @Override
        public Set<String> duplicates(Relationship other) {
            if (other instanceof IsFromRelationship(String label1, int offset, int yOffset1, String relative)) {
                if (offset == this.xOffset() && yOffset1 == this.yOffset()
                    && relative.equals(this.relativeTo())) {
                    return Set.of(label1, this.label());
                }
                if (offset == this.xOffset() && yOffset1 == this.yOffset()
                        && label1.equals(this.label())) {
                    return Set.of(relative, this.relativeTo());
                }
            }
            return Collections.emptySet();
        }

        @Override
        public Optional<Relationship> replaceLabel(String oldLabel, String newLabel) {
            if (oldLabel.equals(label)) {
                return Optional.of(new IsFromRelationship(newLabel, xOffset, yOffset, relativeTo));
            }
            if (oldLabel.equals(relativeTo)) {
                return Optional.of(new IsFromRelationship(label, xOffset, yOffset, newLabel));
            }
            return Optional.empty();
        }
    }

    record IsBetweenRelationship(String midpointLabel, Set<String> ends) implements Relationship {
        @Override
        public Set<String> links() {
            var result = new HashSet<>(ends);
            result.add(midpointLabel);
            return result;
        }

        @Override
        public boolean fix(Map<String, Coordinate> existingValues) {
            if (ends.stream().allMatch(existingValues::containsKey)) {
                Set<Coordinate> endCoordinates = ends.stream().map(existingValues::get).collect(Collectors.toSet());
                Coordinate midpointCoordinate = new Coordinate(
                        endCoordinates.stream().map(Coordinate::x).reduce(Integer::sum).orElse(0) / 2,
                        endCoordinates.stream().map(Coordinate::y).reduce(Integer::sum).orElse(0) / 2
                );
                existingValues.put(midpointLabel, midpointCoordinate);
                return true;
            }
            if (existingValues.containsKey(midpointLabel)) {
                String anchorLabel;
                String targetLabel;
                String oneEnd = ends.stream().findAny().orElseThrow();
                String otherEnd = ends.stream().filter(x -> !x.equals(oneEnd)).findAny().orElseThrow();
                if (existingValues.containsKey(oneEnd)) {
                    anchorLabel = oneEnd;
                    targetLabel = otherEnd;
                } else if (existingValues.containsKey(otherEnd)) {
                    anchorLabel = otherEnd;
                    targetLabel = oneEnd;
                } else {
                    return false;
                }
                Coordinate midpointCoordinate = existingValues.get(midpointLabel);
                Coordinate anchorCoordinate = existingValues.get(anchorLabel);
                Coordinate targetCoordinate = new Coordinate(
                        2 * midpointCoordinate.x() - anchorCoordinate.x(),
                        2 * midpointCoordinate.y() - anchorCoordinate.y()
                );
                existingValues.put(targetLabel, targetCoordinate);
                return true;
            }
            return false;
        }

        @Override
        public Set<String> duplicates(Relationship other) {
            if (other instanceof IsBetweenRelationship(String label, Set<String> ends2)) {
                if (ends2.equals(ends)) {
                    return Set.of(label, this.midpointLabel());
                }

                if (label.equals(this.midpointLabel)) {
                    Set<String> myEnds = new HashSet<>(ends);
                    myEnds.retainAll(ends2);
                    if (myEnds.size() == 1) {
                        return Set.of(
                          ends.stream().filter(x -> !x.equals(myEnds.stream().findFirst().orElseThrow())).findFirst().orElseThrow(),
                          ends2.stream().filter(x -> !x.equals(myEnds.stream().findFirst().orElseThrow())).findFirst().orElseThrow()
                        );
                    }
                }
            }
            return Collections.emptySet();
        }

        @Override
        public Optional<Relationship> replaceLabel(String oldLabel, String newLabel) {
            if (oldLabel.equals(midpointLabel)) {
                return Optional.of(new IsBetweenRelationship(newLabel, ends));
            }
            if (ends.contains(oldLabel)) {
                Set<String> newEnds = new HashSet<>(ends);
                newEnds.remove(oldLabel);
                newEnds.add(newLabel);
                return Optional.of(new IsBetweenRelationship(midpointLabel, Collections.unmodifiableSet(newEnds)));
            }
            return Optional.empty();
        }
    }

    // State
    Relationship relationship;

    // Parsing
    public ParsedLine(String line) {
        String[] split = line.split(" is ");
        String label = split[0];
        if (split[1].startsWith("at ")) {
            String[] coordsSplit = split[1].substring("at ".length()).split(",");
            relationship = new IsAtRelationship(label, new Coordinate(Integer.parseInt(coordsSplit[0]), Integer.parseInt(coordsSplit[1])));
            return;
        }
        if (split[1].startsWith("between ")) {
            String[] labelsSplit = split[1].substring("between ".length()).split(" and ");
            relationship = new IsBetweenRelationship(label, Set.of(labelsSplit[0], labelsSplit[1]));
            return;
        }
        // else: from case
        String[] fromSplit = split[1].split(",| from ");
        relationship = new IsFromRelationship(label, Integer.parseInt(fromSplit[0]), Integer.parseInt(fromSplit[1]), fromSplit[2]);
    }

}