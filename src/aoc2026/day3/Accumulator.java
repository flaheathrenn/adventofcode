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
            return Comparator.comparingInt(TreePosition::j).thenComparingInt(TreePosition::i).compare(this, o);
        }
    }

    // Extract solution
    public String star1() {

        // Find trees
        Set<TreePosition> trees = new HashSet<>();
        Map<Integer, SortedSet<TreePosition>> treesByRow = new HashMap<>();

        for (int i = 0; i < lines.size(); i++) {
            String currentLine = lines.get(i);
            SortedSet<TreePosition> treesThisRow = new TreeSet<>();
            for (int j = 0; j < currentLine.length(); j++) {
                if (currentLine.charAt(j) == '#') {
                    TreePosition newTree = new TreePosition(i, j);
                    trees.add(newTree);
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
}
