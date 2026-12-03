package aoc2026.day3;

import java.util.*;

public class Accumulator {
    // State
    List<String> lines = new ArrayList<>();

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        lines.add(parsedLine.line);
        return this;
    }

    record TreePosition(int i, int j) implements Comparable<TreePosition> {

        @Override
        public int compareTo(TreePosition o) {
            return Comparator.comparingInt(TreePosition::i).thenComparingInt(TreePosition::j).compare(this, o);
        }
    }

    record Vector(int i, int j) {
        public static Vector between(TreePosition t1, TreePosition t2) {
            return new Vector(t2.i() - t1.i(), t2.j() - t1.j());
        }

        public TreePosition addTo(TreePosition t) {
            return new TreePosition(t.i() + i, t.j() + j);
        }

        /**
         * @return this vector rotated 90 degrees clockwise
         */
        public Vector rotate() {
            return new Vector(j, -i);
        }
    }

    // Extract solution
    public String star1() {

        // Find trees
        Map<Integer, SortedSet<TreePosition>> treesByRow = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            String currentLine = lines.get(i);
            SortedSet<TreePosition> treesThisRow = new TreeSet<>();
            for (int j = 0; j < currentLine.length(); j++) {
                if (currentLine.charAt(j) == '#') {
                    TreePosition newTree = new TreePosition(i, j);
                    treesThisRow.add(newTree);
                }
            }
            treesByRow.put(i, treesThisRow);
        }

        int squaresFound = 0;
        for (int row = 0; row < treesByRow.size(); row++) {
            SortedSet<TreePosition> treesThisRow = treesByRow.get(row);
            while (!treesThisRow.isEmpty()) {
                TreePosition potentialTopLeft = treesThisRow.removeFirst();
                for (TreePosition potentialTopRight : treesThisRow) {
                    int distance = potentialTopRight.j() - potentialTopLeft.j();
                    int potentialBottom = potentialTopLeft.i() + distance;
                    if (!treesByRow.containsKey(potentialBottom)) {
                        break;
                    }
                    Set<TreePosition> treesThatRow = treesByRow.get(potentialBottom);
                    if (treesThatRow.contains(new TreePosition(potentialBottom, potentialTopLeft.j()))
                    && treesThatRow.contains(new TreePosition(potentialBottom, potentialTopRight.j()))) {
                        squaresFound++;
                    }
                }
            }
        }

        return Integer.toString(squaresFound);
    }

    // Extract solution
    public String star2() {

        // Find trees
        SortedSet<TreePosition> trees = new TreeSet<>();

        for (int i = 0; i < lines.size(); i++) {
            String currentLine = lines.get(i);
            for (int j = 0; j < currentLine.length(); j++) {
                if (currentLine.charAt(j) == '#') {
                    TreePosition newTree = new TreePosition(i, j);
                    trees.add(newTree);
                }
            }
        }

        int squaresFound = 0;

        while (!trees.isEmpty()) {
            TreePosition considerTree = trees.removeFirst();
            Set<TreePosition> treesToRightAndBelow = new HashSet<>(trees);
            // to avoid double-counting, only find squares running 'clockwise' from here
            // so next point must be to the right and below (but not directly below)
            treesToRightAndBelow.removeIf(t -> t.j() <= considerTree.j());
            for (TreePosition potentialNextTree : treesToRightAndBelow) {
                // if we make a square with these two points as the 'top' edge, do other points exist?
                Vector v = Vector.between(considerTree, potentialNextTree);
                TreePosition potentialThirdTree = v.rotate().addTo(potentialNextTree);
                TreePosition potentialFourthTree = v.rotate().rotate().addTo(potentialThirdTree);
                if (trees.contains(potentialThirdTree) && trees.contains(potentialFourthTree)) {
                    squaresFound++;
                }
            }
        }

        return Integer.toString(squaresFound);
    }
}
