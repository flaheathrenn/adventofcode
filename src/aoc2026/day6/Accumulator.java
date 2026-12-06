package aoc2026.day6;

import java.util.*;

public class Accumulator {
    // State
    Map<Integer, Set<Integer>> connections = new HashMap<>();

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        for (ParsedLine.Connection c : parsedLine.connections) {
            if (!connections.containsKey(c.a())) {
                connections.put(c.a(), new HashSet<>());
            }
            connections.get(c.a()).add(c.b());
        }
        return this;
    }

    // Extract solution
    public String star1() {
        int[] nodesWithXConnections = new int[5]; // can be at most 4 connections
        Set<Integer> cornerNodes = new HashSet<>();
        for (var nodeAndConnections : connections.entrySet()) {
            int directConnections = nodeAndConnections.getValue().size();
            nodesWithXConnections[directConnections]++;
            if (directConnections == 2) {
                cornerNodes.add(nodeAndConnections.getKey());
            }
        }
        int gridWidth = 2 + (nodesWithXConnections[3] / 4);
        Set<Integer> reachableFromAllCorners = new HashSet<>(connections.keySet());
        for (var cornerNode : cornerNodes) {
            Set<Integer> reachableFromThisCorner = nodesReachableFrom(Set.of(cornerNode), gridWidth - 1);
            reachableFromAllCorners.retainAll(reachableFromThisCorner);
        }
        reachableFromAllCorners.removeIf(n -> connections.get(n).size() != 4);
        return String.valueOf(reachableFromAllCorners);
    }

    private Set<Integer> nodesReachableFrom(Set<Integer> nodes, int distance) {
        var result = new HashSet<>(nodes);
        if (distance == 0) {
            return result;
        }
        for (var node : nodes) {
            result.addAll(connections.get(node));
        }
        return nodesReachableFrom(result, distance - 1);
    }
}
