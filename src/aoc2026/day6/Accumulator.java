package aoc2026.day6;

import java.util.*;
import java.util.stream.Collectors;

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

    // The centre node is the only node that's within a certain Manhattan distance of all four corners.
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
        return String.valueOf(reachableFromAllCorners.iterator().next());
    }

    // Number all nodes in the grid using an arbitrary coordinate system, by picking an edge to be the (0,n) line
    // and working from there.
    // Then calculate the distance from nodes (1,2,3) to the target node using that coordinate system.
    // Then the position that is that same distance from those same nodes in the desired coordinate system
    // is the position of the target node.
    public String star2() {
        Set<Integer> cornerNodes = new HashSet<>();
        for (var nodeAndConnections : connections.entrySet()) {
            if (nodeAndConnections.getValue().size() == 2) {
                cornerNodes.add(nodeAndConnections.getKey());
            }
        }
        Map<Integer, Coordinate> nodeCoordinates = new HashMap<>();

        // Assign a top edge
        var arbitrary00Point = cornerNodes.iterator().next();
        nodeCoordinates.put(arbitrary00Point, new Coordinate(0,0));
        var arbitrary01Point = connections.get(arbitrary00Point).iterator().next();
        nodeCoordinates.put(arbitrary01Point, new Coordinate(0, 1));
        var alongEdge = arbitrary01Point;
        int currentDistance = 1;
        while (!cornerNodes.contains(alongEdge)) {
            Set<Integer> possibleNextNodes = new HashSet<>(connections.get(alongEdge));
            possibleNextNodes.removeAll(nodeCoordinates.keySet());
            possibleNextNodes.removeIf(n -> connections.get(n).size() == 4);
            if (possibleNextNodes.size() > 1) {
                throw new IllegalStateException();
            }
            alongEdge = possibleNextNodes.iterator().next();
            nodeCoordinates.put(alongEdge, new Coordinate(0, ++currentDistance));
        }

        // Assign coordinates to every node
        // System.out.println(nodeCoordinates);
        int gridWidth = nodeCoordinates.size();
        for (int x = 1; x < gridWidth; x++) {
            // System.out.println("Trying to fill row " + x);
            int finalX = x;
            Set<Integer> previousRow = nodeCoordinates.entrySet().stream().filter((e -> e.getValue().x == finalX - 1)).map(Map.Entry::getKey).collect(Collectors.toSet());
            for (var nodeAbove : previousRow) {
                // System.out.println("Considering node " + nodeAbove);
                Set<Integer> possibleNextRowNodes = new HashSet<>(connections.get(nodeAbove));
                possibleNextRowNodes.removeAll(nodeCoordinates.keySet());
                if (possibleNextRowNodes.size() > 1) {
                    throw new IllegalStateException();
                }
                var nextNodeDown = possibleNextRowNodes.iterator().next();
                nodeCoordinates.put(nextNodeDown, new Coordinate(x, nodeCoordinates.get(nodeAbove).y()));
            }
            // System.out.println(nodeCoordinates);
        }

        // Calculate internodal distances
//        for (int i = 1; i <= 3; i++) {
//            System.out.println("Node " + i + " is at coordinate " + nodeCoordinates.get(i));
//        }

        var targetNode = 2026; // 7 for testinput
        // System.out.println("Node " + targetNode + " is at coordinate " + nodeCoordinates.get(targetNode));

        double distanceBetweenNode1AndTargetNode = distanceBetween(nodeCoordinates.get(1), nodeCoordinates.get(targetNode));
        double distanceBetweenNode2AndTargetNode = distanceBetween(nodeCoordinates.get(2), nodeCoordinates.get(targetNode));
        double distanceBetweenNode3AndTargetNode = distanceBetween(nodeCoordinates.get(3), nodeCoordinates.get(targetNode));

        // testinput values
//        Coordinate node1ShouldBeAt = new Coordinate(11, 20);
//        Coordinate node2ShouldBeAt = new Coordinate(10, 22);
//        Coordinate node3ShouldBeAt = new Coordinate(12, 20);

        // real input values
        Coordinate node1ShouldBeAt = new Coordinate(47, 30);
        Coordinate node2ShouldBeAt = new Coordinate(29, 59);
        Coordinate node3ShouldBeAt = new Coordinate(56, 35);

        // There must be a way to do this analytically, but assuming the answer has integer coordinates
        // there aren't THAT many integer pairs so just going to brute force it

        // limits are arbitrary guesses but they work
        double epsilon = 0.000001d;
        for (int x = 0; x < 1000; x++) {
            for (int y = 0; y < 1000; y++) {
                var considering = new Coordinate(x, y);
                var distanceFromNode1 = distanceBetween(node1ShouldBeAt, considering);
                if (Math.abs(distanceBetweenNode1AndTargetNode - distanceFromNode1) > epsilon) {
                    continue;
                }
                var distanceFromNode2 = distanceBetween(node2ShouldBeAt, considering);
                if (Math.abs(distanceBetweenNode2AndTargetNode - distanceFromNode2) > epsilon) {
                    continue;
                }
                var distanceFromNode3 = distanceBetween(node3ShouldBeAt, considering);
                if (Math.abs(distanceBetweenNode3AndTargetNode - distanceFromNode3) > epsilon) {
                    continue;
                }
                return(x + "," + y);
            }
        }

        return "failed to find node";
    }

    private double distanceBetween(Coordinate a, Coordinate b) {
        return Math.sqrt(Math.powExact(a.x - b.x, 2) + Math.powExact(a.y - b.y, 2));
    }

    record Coordinate(int x, int y) {}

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
