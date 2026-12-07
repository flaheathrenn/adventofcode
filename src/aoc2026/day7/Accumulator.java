package aoc2026.day7;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Accumulator {
    // State
    Map<String, Set<ParsedLine.Definition>> labelDefs = new HashMap<>();

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        for (ParsedLine.Definition def : parsedLine.definitions) {
            if (!labelDefs.containsKey(def.getLabel())) {
                labelDefs.put(def.getLabel(), new HashSet<>());
            }
            labelDefs.get(def.getLabel()).add(def);
        }
        return this;
    }

    // Extract solution
    public String star1() {
        return String.valueOf(labelDefs.get("SHOVEL").iterator().next().eval(labelDefs, Set.of("SHOVEL")));
    }

    public String star2() {
        return String.valueOf(labelDefs.get("X").iterator().next().eval(labelDefs, Set.of("X")));
    }
}
