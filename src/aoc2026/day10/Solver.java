package aoc2026.day10;

import global.InputProcessor;

public class Solver {
    
    public static void main(String[] args) {
        // Set up any initial state

        // Process the input line-by-line
        // NOTE: add two blank lines to the end of the input
        InputProcessor processor = new InputProcessor("src/aoc2026/day10/input.txt");
        Accumulator result = processor.processLines(ParsedLine::new, (parsedLine, accumulator) -> {
            // Update accumulator using parsed line object
            return accumulator.update(parsedLine);
        }, new Accumulator());
        System.out.println("Star 1 solution: " + result.star1());
        System.out.println("Star 2 solution: " + result.star2());
    }
}
