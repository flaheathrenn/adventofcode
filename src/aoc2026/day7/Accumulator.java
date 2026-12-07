package aoc2026.day7;

import java.util.HashMap;
import java.util.Map;

public class Accumulator {
    // State
    Map<String, ParsedLine.Definition> labelDefs = new HashMap<>();

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        labelDefs.put(parsedLine.label, parsedLine.definition);
        return this;
    }

    // Extract solution
    public String star1() {
        return String.valueOf(labelDefs.get("SHOVEL").eval(labelDefs));
    }

    public String star2() {
        return String.valueOf(labelDefs.get("X").eval(labelDefs));
    }
}
