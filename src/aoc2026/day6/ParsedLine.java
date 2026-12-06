package aoc2026.day6;

import java.util.HashSet;
import java.util.Set;

public class ParsedLine {

    record Connection(int a, int b) { }

    // State
    Set<Connection> connections = new HashSet<>();

    // Parsing
    public ParsedLine(String line) {
        String[] splits = line.split("[-,]");
        int leadInt = Integer.parseInt(splits[0]);
        for (int i = 1; i < splits.length; i++) {
            int followingInt = Integer.parseInt(splits[i]);
            connections.add(new Connection(leadInt, followingInt));
            connections.add(new Connection(followingInt, leadInt));
        }
    }

}