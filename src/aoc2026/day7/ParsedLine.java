package aoc2026.day7;

import java.util.Map;

public class ParsedLine {

    record Coordinate(int x, int y) {}

    interface Definition {
        Coordinate eval(Map<String, Definition> definitionMap);
    }

    static class IsAtDefinition implements Definition {
        private final String label;
        private final Coordinate value;
        IsAtDefinition(String label, Coordinate value) {
            this.label = label;
            this.value = value;
        }

        @Override
        public Coordinate eval(Map<String, Definition> definitionMap) {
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
        public Coordinate eval(Map<String, Definition> definitionMap) {
            if (!definitionMap.containsKey(relativeTo)) {
                throw new IllegalStateException("Key %s could not be found".formatted(relativeTo));
            }
            Coordinate startCoordinate = definitionMap.get(relativeTo).eval(definitionMap);
            // System.out.printf("%s: is %d,%d from %d,%d%n", this.label, this.xOffset, this.yOffset, startCoordinate.x(), startCoordinate.y());
            return new Coordinate(startCoordinate.x() + xOffset, startCoordinate.y() + yOffset);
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
        public Coordinate eval(Map<String, Definition> definitionMap) {
            if (!definitionMap.containsKey(labelOne)) {
                throw new IllegalStateException("Key %s could not be found".formatted(labelOne));
            }
            if (!definitionMap.containsKey(labelTwo)) {
                throw new IllegalStateException("Key %s could not be found".formatted(labelTwo));
            }
            Coordinate labelOneCoordinate = definitionMap.get(labelOne).eval(definitionMap);
            Coordinate labelTwoCoordinate = definitionMap.get(labelTwo).eval(definitionMap);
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



    // State
    String label;
    Definition definition;

    // Parsing
    public ParsedLine(String line) {
        String[] split = line.split(" is ");
        label = split[0];
        if (split[1].startsWith("at ")) {
            String[] coordsSplit = split[1].substring("at ".length()).split(",");
            definition = new IsAtDefinition(label, new Coordinate(Integer.parseInt(coordsSplit[0]), Integer.parseInt(coordsSplit[1])));
            return;
        }
        if (split[1].startsWith("between ")) {
            String[] labelsSplit = split[1].substring("between ".length()).split(" and ");
            definition = new IsBetweenDefinition(label, labelsSplit[0], labelsSplit[1]);
            return;
        }
        // else: from case
        String[] fromSplit = split[1].split(",| from ");
        definition = new IsFromDefinition(label, Integer.parseInt(fromSplit[0]), Integer.parseInt(fromSplit[1]), fromSplit[2]);
    }

}