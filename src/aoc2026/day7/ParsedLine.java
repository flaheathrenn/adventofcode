package aoc2026.day7;

import java.util.*;

public class ParsedLine {

    record Coordinate(int x, int y) {}

    interface Definition {
        String getLabel();
        Coordinate eval(Map<String, Set<Definition>> definitionMap, Set<String> unknownLabels);
    }

    static class IsAtDefinition implements Definition {
        private final String label;
        private final Coordinate value;
        IsAtDefinition(String label, Coordinate value) {
            this.label = label;
            this.value = value;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public Coordinate eval(Map<String, Set<Definition>> definitionMap, Set<String> unknownLabels) {
            // System.out.printf("%s: is at %d,%d%n", this.label, this.value.x(), this.value.y());
            return this.value;
        }

        @Override
        public String toString() {
            return label + " - IsAt: " + value;
        }
    }

    static class IsFromDefinition implements Definition {
        private final String label;
        private final int xOffset;
        private final int yOffset;
        private final String relativeTo;
        IsFromDefinition(String label, int xOffset, int yOffset, String relativeTo) {
            this.label = label;
            this.xOffset = xOffset;
            this.yOffset = yOffset;
            this.relativeTo = relativeTo;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public Coordinate eval(Map<String, Set<Definition>> definitionMap, Set<String> unknownLabels) {
            if (unknownLabels.contains(relativeTo)) {
                throw new IllegalStateException("Circular definition");
            }
            if (!definitionMap.containsKey(relativeTo)) {
                throw new IllegalStateException("Key %s could not be found".formatted(relativeTo));
            }
            var newUnknownLabels = new HashSet<>(unknownLabels);
            newUnknownLabels.add(this.label);
            for (Definition candidateDefinition : definitionMap.get(relativeTo)) {
                try {
                    Coordinate startCoordinate = candidateDefinition.eval(definitionMap, newUnknownLabels);
                    // System.out.printf("%s: is %d,%d from %d,%d%n", this.label, this.xOffset, this.yOffset, startCoordinate.x(), startCoordinate.y());
                    return new Coordinate(startCoordinate.x() + xOffset, startCoordinate.y() + yOffset);
                } catch (IllegalStateException e) {
                    // try next defn
                }
            }
            throw new IllegalStateException("No valid definition found for " + relativeTo);
        }

        @Override
        public String toString() {
            return "%s - IsFrom: %d,%d from %s%n".formatted(label, xOffset, yOffset, relativeTo);
        }
    }

    static class IsBetweenDefinition implements Definition {
        private final String label;
        private final String labelOne;
        private final String labelTwo;
        IsBetweenDefinition(String label, String labelOne, String labelTwo) {
            this.label = label;
            this.labelOne = labelOne;
            this.labelTwo = labelTwo;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public Coordinate eval(Map<String, Set<Definition>> definitionMap, Set<String> unknownLabels) {
            if (unknownLabels.contains(labelOne) || unknownLabels.contains(labelTwo)) {
                throw new IllegalStateException("Circular definition");
            }
            if (!definitionMap.containsKey(labelOne)) {
                throw new IllegalStateException("Key %s could not be found".formatted(labelOne));
            }
            if (!definitionMap.containsKey(labelTwo)) {
                throw new IllegalStateException("Key %s could not be found".formatted(labelTwo));
            }

            var newUnknownLabels = new HashSet<>(unknownLabels);
            newUnknownLabels.add(this.label);
            Coordinate labelOneCoordinate = null;
            for (Definition candidateDefinition : definitionMap.get(labelOne)) {
                try {
                    labelOneCoordinate = candidateDefinition.eval(definitionMap, newUnknownLabels);
                } catch (IllegalStateException e) {
                    // try next defn
                }
            }
            if (labelOneCoordinate == null) {
                throw new IllegalStateException("No valid definition found for " + labelOne);
            }
            Coordinate labelTwoCoordinate = null;
            for (Definition candidateDefinition : definitionMap.get(labelTwo)) {
                try {
                    labelTwoCoordinate = candidateDefinition.eval(definitionMap, newUnknownLabels);
                } catch (IllegalStateException e) {
                    // try next defn
                }
            }
            if (labelTwoCoordinate == null) {
                throw new IllegalStateException("No valid definition found for " + labelTwo);
            }

//            System.out.printf("%s: is between %d,%d and %d,%d%n", this.label,
//                    labelOneCoordinate.x(), labelOneCoordinate.y(),
//                    labelTwoCoordinate.x(), labelTwoCoordinate.y());
            return new Coordinate(
                    (labelOneCoordinate.x() + labelTwoCoordinate.x()) / 2,
                    (labelOneCoordinate.y() + labelTwoCoordinate.y()) / 2
            );
        }

        @Override
        public String toString() {
            return "%s - IsBetween: %s and %s%n".formatted(label, labelOne, labelTwo);
        }
    }

    static class IsBeyondDefinition implements Definition {
        private final String label;
        private final String anchorLabel;
        private final String midpointLabel;
        IsBeyondDefinition(String label, String anchorLabel, String midpointLabel) {
            this.label = label;
            this.anchorLabel = anchorLabel;
            this.midpointLabel = midpointLabel;
        }

        @Override
        public String getLabel() {
            return label;
        }

        @Override
        public Coordinate eval(Map<String, Set<Definition>> definitionMap, Set<String> unknownLabels) {
            if (unknownLabels.contains(anchorLabel) || unknownLabels.contains(midpointLabel)) {
                throw new IllegalStateException("Circular definition");
            }
            if (!definitionMap.containsKey(anchorLabel)) {
                throw new IllegalStateException("Key %s could not be found".formatted(anchorLabel));
            }
            if (!definitionMap.containsKey(midpointLabel)) {
                throw new IllegalStateException("Key %s could not be found".formatted(midpointLabel));
            }
            var newUnknownLabels = new HashSet<>(unknownLabels);
            newUnknownLabels.add(this.label);

            Coordinate anchorLabelCoordinate = null;
            for (Definition candidateDefinition : definitionMap.get(anchorLabel)) {
                try {
                    anchorLabelCoordinate = candidateDefinition.eval(definitionMap, newUnknownLabels);
                } catch (IllegalStateException e) {
                    // try next defn
                }
            }
            if (anchorLabelCoordinate == null) {
                throw new IllegalStateException("No valid definition found for " + anchorLabel);
            }
            Coordinate midpointLabelCoordinate = null;
            for (Definition candidateDefinition : definitionMap.get(midpointLabel)) {
                try {
                    midpointLabelCoordinate = candidateDefinition.eval(definitionMap, newUnknownLabels);
                } catch (IllegalStateException e) {
                    // try next defn
                }
            }
            if (midpointLabelCoordinate == null) {
                throw new IllegalStateException("No valid definition found for " + midpointLabel);
            }

            return new Coordinate(
                    2 * midpointLabelCoordinate.x() - anchorLabelCoordinate.x(),
                    2 * midpointLabelCoordinate.y() - anchorLabelCoordinate.y()
            );
        }

        @Override
        public String toString() {
            return "%s - IsBeyond: %s and %s%n".formatted(label, anchorLabel, midpointLabel);
        }
    }



    // State
    Set<Definition> definitions = new HashSet<>();

    // Parsing
    public ParsedLine(String line) {
        String[] split = line.split(" is ");
        String label = split[0];
        if (split[1].startsWith("at ")) {
            String[] coordsSplit = split[1].substring("at ".length()).split(",");
            definitions.add(new IsAtDefinition(label, new Coordinate(Integer.parseInt(coordsSplit[0]), Integer.parseInt(coordsSplit[1]))));
            return;
        }
        if (split[1].startsWith("between ")) {
            String[] labelsSplit = split[1].substring("between ".length()).split(" and ");
            definitions.add(new IsBetweenDefinition(label, labelsSplit[0], labelsSplit[1]));
            definitions.add(new IsBeyondDefinition(labelsSplit[0], labelsSplit[1], label));
            definitions.add(new IsBeyondDefinition(labelsSplit[1], labelsSplit[0], label));
            return;
        }
        // else: from case
        String[] fromSplit = split[1].split(",| from ");
        definitions.add(new IsFromDefinition(label, Integer.parseInt(fromSplit[0]), Integer.parseInt(fromSplit[1]), fromSplit[2]));
        definitions.add(new IsFromDefinition(fromSplit[2], -Integer.parseInt(fromSplit[0]), -Integer.parseInt(fromSplit[1]), label));
    }

    private static Iterable<? extends Definition> randomise(Set<Definition> definitions) {
        if (definitions.size() < 2) {
            return definitions;
        }
        var list = new ArrayList<>(definitions);
        Collections.shuffle(list);
        return list;
    }

}