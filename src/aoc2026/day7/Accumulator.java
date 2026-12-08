package aoc2026.day7;

import java.util.*;
import java.util.stream.Collectors;

public class Accumulator {
    // State
    Map<String, ParsedLine.Coordinate> labelDefs = new HashMap<>();
    Set<ParsedLine.Relationship> relationships = new HashSet<>();

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        relationships.add(parsedLine.relationship);
        return this;
    }

    // Extract solution
    public String star1() {
        System.out.println("size: " + relationships.size());
        while (deduplicate()) {
            System.out.println("size: " + relationships.size());
        }

        Set<Set<String>> linkedLabels = new HashSet<>();
        Set<String> definedLabels = new HashSet<>();
        Set<ParsedLine.IsBetweenRelationship> isBetweenRelationships = new HashSet<>();

        for (var relationship : relationships) {
            switch (relationship) {
                case ParsedLine.IsAtRelationship iar -> {
                    definedLabels.add(iar.label());
                }
                case ParsedLine.IsFromRelationship ifr -> {
                    linkLabels(ifr.label(), ifr.relativeTo(), linkedLabels);
                }
                case ParsedLine.IsBetweenRelationship ibr -> {
                    isBetweenRelationships.add(ibr);
                }
                default -> {
                    // nothing here
                }
            }
        }

        for (var ibr1 : isBetweenRelationships) {
            for (var ibr2 : isBetweenRelationships) {
                if (ibr1 == ibr2) {
                    continue;
                }
                Set<Set<String>> linkedGroupsContainingEndsOfIBR1 =
                        linkedLabels.stream().filter(g -> ibr1.ends().stream().anyMatch(g::contains)).collect(Collectors.toSet());
                Set<Set<String>> linkedGroupsContainingEndsOfIBR2 =
                        linkedLabels.stream().filter(g -> ibr2.ends().stream().anyMatch(g::contains)).collect(Collectors.toSet());
                if (linkedGroupsContainingEndsOfIBR1.equals(linkedGroupsContainingEndsOfIBR2)) {
                    System.out.println("Can link " + ibr1.midpointLabel() + " and " + ibr2.midpointLabel());
                    linkLabels(ibr1.midpointLabel(), ibr2.midpointLabel(), linkedLabels);
                }
            }
        }

        System.out.printf("There are %d separate linked groups%n", linkedLabels.size());
        for (var group : linkedLabels) {
            System.out.println(group);
        }

        for (var group : linkedLabels) {
            if (group.contains("X")) {
                for (var label : group) {
                    if (definedLabels.contains(label)) {
                        System.out.println("Can link X to defined label " + label + ", hooray!");
                    }
                }
            }
        }

        while (!labelDefs.containsKey("SHOVEL")) {
            Set<ParsedLine.Relationship> toRemove = new HashSet<>();
            for (ParsedLine.Relationship relationship : relationships) {
                if (relationship.fix(labelDefs)) {
                    toRemove.add(relationship);
                }
            }
            relationships.removeAll(toRemove);
            System.out.println("Unfixed relationship count: " + relationships.size());
        }
        return String.valueOf(labelDefs.get("SHOVEL"));
    }

    private static void linkLabels(String label1, String label2, Set<Set<String>> linkedLabels) {
        var label1group = linkedLabels.stream().filter(g -> g.contains(label1)).findFirst();
        var label2group = linkedLabels.stream().filter(g -> g.contains(label2)).findFirst();
        if (label1group.isEmpty() && label2group.isEmpty()) {
            linkedLabels.add(new HashSet<>(Set.of(label1, label2)));
        } else if (label1group.isPresent() && label2group.isEmpty()) {
            label1group.get().add(label2);
        } else if (label2group.isPresent() && label1group.isEmpty()) {
            label2group.get().add(label1);
        } else {
            if (label1group.equals(label2group)) {
                return; // do nothing, already linked
            }
            label1group.get().addAll(label2group.get());
            linkedLabels.remove(label2group.get());
        }
    }

    public String star2() {

        System.out.println("size: " + relationships.size());
        while (deduplicate()) {
            System.out.println("size: " + relationships.size());
        }

        String star2target = "X"; // "X";
        while (!labelDefs.containsKey(star2target)) {
            Set<ParsedLine.Relationship> toRemove = new HashSet<>();
            for (ParsedLine.Relationship relationship : relationships) {
                if (relationship.fix(labelDefs)) {
                    toRemove.add(relationship);
                }
            }
            relationships.removeAll(toRemove);
            System.out.println("Unfixed relationship count: " + relationships.size());
            if (toRemove.isEmpty()) {
                break;
            }
        }

        Map<String, Set<ParsedLine.Relationship>> relationshipsForLabel = new HashMap<>();

        for (var relationship : relationships) {
            for (var label : relationship.links()) {
                if (!relationshipsForLabel.containsKey(label)) {
                    relationshipsForLabel.put(label, new HashSet<>());
                }
                relationshipsForLabel.get(label).add(relationship);
            }
        }

        Set<String> printedLabels = new HashSet<>();
        Set<String> lookingForLabels = new HashSet<>();
        Set<ParsedLine.Relationship> relationshipsToRemove = new HashSet<>();
        lookingForLabels.add(star2target);
        while (!lookingForLabels.isEmpty()) {
            var newLookingForLabels = new HashSet<String>();
            for (var label : lookingForLabels) {
                if (labelDefs.containsKey(label)) {
                    System.out.println(label + " is fixed: " + labelDefs.get(label));
                    continue;
                }
                for (var relationship : relationships) {
                    if (relationship.links().contains(label)) {
                        System.out.println(label + " depends on: " + relationship.links());
                        printedLabels.add(label);
                        newLookingForLabels.addAll(relationship.links());
                        relationshipsToRemove.add(relationship);
                    }
                }
            }
            newLookingForLabels.removeAll(printedLabels);
            lookingForLabels = newLookingForLabels;
            relationships.removeAll(relationshipsToRemove);
        }

        return String.valueOf(labelDefs.get(star2target));
    }

    private boolean deduplicate() {
        int oldSize = relationships.size();
        Set<Set<String>> equivalences = new HashSet<>();
        for (var relationship : relationships) {
            for (var otherRelationship : relationships) {
                if (relationship == otherRelationship) {
                    continue;
                }
                var equivalentLabels = relationship.duplicates(otherRelationship);
                if (!equivalentLabels.isEmpty()) {
                    // System.out.println("Equivalent labels: " + equivalentLabels);
                    equivalences.add(equivalentLabels);
                }
            }
        }

        for (var equivalence : equivalences) {
            var iter = equivalence.iterator();
            String oldLabel = iter.next();
            String newLabel = iter.next();
            Set<ParsedLine.Relationship> relationshipsToAdd = new HashSet<>();
            Set<ParsedLine.Relationship> relationshipsToRemove = new HashSet<>();
            for (var relationship : relationships) {
                relationship.replaceLabel(oldLabel, newLabel).ifPresent(newRelationship -> {
                    relationshipsToAdd.add(newRelationship);
                    relationshipsToRemove.add(relationship);
                });
            }
            relationships.addAll(relationshipsToAdd);
            relationships.removeAll(relationshipsToRemove);
        }
        return oldSize > relationships.size();
    }
}
