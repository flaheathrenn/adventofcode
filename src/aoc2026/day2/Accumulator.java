package aoc2026.day2;

public class Accumulator {
    // State
    long distanceTravelled = 0L;
    Waypoint currentWaypoint = Waypoint.r;
    int[] freq = new int[6];

    // Update state from parsed line
    public Accumulator update(ParsedLine parsedLine) {
        for (String s : parsedLine.splitLine) {
            Waypoint newWaypoint = Waypoint.valueOf(s);
            distanceTravelled += currentWaypoint.distanceTo(newWaypoint);
            currentWaypoint = newWaypoint;
            freq[(6 - newWaypoint.val) % 6]++; // for star 2 we want array order to be [R, V, B, G, Y, O]
        }
        return this;
    }

    // Extract solution
    public String star1() {
        return String.valueOf(distanceTravelled);
    }

    public String star2() {
        long maxDist = 0;
        long correction = 0; // no correction needed for first R
        // 'sort' waypoints in order [R, V, B, G, Y, O] then consider batches per letter
        for (int wpFreq : freq) {
            if (wpFreq == 0) {
                correction++; // if we skip a letter, the distance to the first waypoint of the next letter will
                              // be 1 less than if we didn't
            } else {
                maxDist += wpFreq * 6L; // distance between each waypoint in the batch is 6
                maxDist -= correction; // but distance to the first waypoint in each batch (except the first R)
                                       // is slightly less, e.g. last R to first V is only 5 distance
                correction = 1; // reset correction to 1 because we've dealt w/ any skipped letters so far
            }
        }
        return String.valueOf(maxDist);
    }

    public enum Waypoint {
        r(0), o(1), y(2), g(3), b(4), v(5);

        final int val;
        Waypoint(int val) {
            this.val = val;
        }

        int distanceTo(Waypoint newWaypoint) {
            int d = (6 + newWaypoint.val - val) % 6; // java a % b can be negative so need to add 6 to correct
            return d == 0 ? 6 : d;
        }
    }
}
