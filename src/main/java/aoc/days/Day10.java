package aoc.days;

import aoc.Day;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

public class Day10 implements Day {

    private static final char CRYSTAL = '#';
    private static final char ROBOT = '@';
    private static final char SHELTER = 'S';
    private static final String REGION_SEPARATOR = "\n\n";
    private static final int UNREACHABLE = Integer.MAX_VALUE;

    private enum Direction {
        UP(-1, 0),
        DOWN(1, 0),
        LEFT(0, -1),
        RIGHT(0, 1);

        private final int rowStep;
        private final int columnStep;

        Direction(int rowStep, int columnStep) {
            this.rowStep = rowStep;
            this.columnStep = columnStep;
        }
    }

    private record GridPosition(int row, int column) {
    }

    private record BroadcastState(List<GridPosition> robots, int instructions, int estimatedTotal) {
    }

    @Override
    public Object part1(String input) {
        List<List<String>> regions = parseRegions(input);
        long instructionProduct = 1;

        for (List<String> region : regions) {
            instructionProduct *= findFewestInstructions(region);
        }

        return instructionProduct;
    }

    @Override
    public Object part2(String input) {
        List<List<String>> regions = parseRegions(input);
        long instructionProduct = 1;

        for (List<String> region : regions) {
            instructionProduct *= findFewestBroadcasts(region);
        }

        return instructionProduct;
    }

    private static int findFewestInstructions(List<String> region) {
        // robots blocking each other can just swap shelters, so only distances matter
        List<GridPosition> shelters = findPositions(region, SHELTER);
        List<int[]> shelterDistancesByRobot = new ArrayList<>();

        for (GridPosition robot : findPositions(region, ROBOT)) {
            shelterDistancesByRobot.add(findShelterDistances(region, robot, shelters));
        }

        return assignShelters(shelterDistancesByRobot, shelters.size());
    }

    private static int[] findShelterDistances(List<String> region, GridPosition robot, List<GridPosition> shelters) {
        Map<GridPosition, Integer> distances = findDistances(region, List.of(robot));
        int[] shelterDistances = new int[shelters.size()];

        for (int shelter = 0; shelter < shelters.size(); shelter++) {
            shelterDistances[shelter] = distances.getOrDefault(shelters.get(shelter), UNREACHABLE);
        }

        return shelterDistances;
    }

    private static Map<GridPosition, Integer> findDistances(List<String> region, List<GridPosition> starts) {
        Map<GridPosition, Integer> distances = new HashMap<>();
        Queue<GridPosition> positionsToVisit = new ArrayDeque<>(starts);
        for (GridPosition start : starts) {
            distances.put(start, 0);
        }

        while (!positionsToVisit.isEmpty()) {
            GridPosition position = positionsToVisit.remove();

            for (Direction direction : Direction.values()) {
                GridPosition neighbor = findNeighbor(position, direction);
                if (!isCrystal(region, neighbor) && !distances.containsKey(neighbor)) {
                    distances.put(neighbor, distances.get(position) + 1);
                    positionsToVisit.add(neighbor);
                }
            }
        }

        return distances;
    }

    private static GridPosition findNeighbor(GridPosition position, Direction direction) {
        return new GridPosition(position.row() + direction.rowStep, position.column() + direction.columnStep);
    }

    private static boolean isCrystal(List<String> region, GridPosition position) {
        return region.get(position.row()).charAt(position.column()) == CRYSTAL;
    }

    private static int assignShelters(List<int[]> shelterDistancesByRobot, int shelterCount) {
        // each bit of usedShelters is a taken shelter
        int[] fewestInstructions = new int[1 << shelterCount];
        Arrays.fill(fewestInstructions, UNREACHABLE);
        fewestInstructions[0] = 0;
        int best = UNREACHABLE;

        for (int usedShelters = 0; usedShelters < fewestInstructions.length; usedShelters++) {
            int instructions = fewestInstructions[usedShelters];
            if (instructions == UNREACHABLE) {
                continue;
            }

            int nextRobot = Integer.bitCount(usedShelters);
            if (nextRobot == shelterDistancesByRobot.size()) {
                best = Math.min(best, instructions);
                continue;
            }

            int[] shelterDistances = shelterDistancesByRobot.get(nextRobot);
            for (int shelter = 0; shelter < shelterCount; shelter++) {
                boolean isUsed = (usedShelters & (1 << shelter)) != 0;
                if (isUsed || shelterDistances[shelter] == UNREACHABLE) {
                    continue;
                }

                int nextUsedShelters = usedShelters | (1 << shelter);
                fewestInstructions[nextUsedShelters] = Math.min(
                        fewestInstructions[nextUsedShelters], instructions + shelterDistances[shelter]);
            }
        }

        if (best == UNREACHABLE) {
            throw new IllegalStateException("Not every robot can reach a shelter");
        }
        return best;
    }

    private static int findFewestBroadcasts(List<String> region) {
        List<GridPosition> startRobots = findPositions(region, ROBOT);
        requireSeparateMazes(region, startRobots);

        Map<GridPosition, Integer> shelterDistances = findDistances(region, findPositions(region, SHELTER));
        Map<List<GridPosition>, Integer> fewestInstructions = new HashMap<>();
        Queue<BroadcastState> statesToVisit = new PriorityQueue<>(
                Comparator.comparingInt(BroadcastState::estimatedTotal));

        fewestInstructions.put(startRobots, 0);
        statesToVisit.add(new BroadcastState(startRobots, 0, findFarthestDistance(startRobots, shelterDistances)));

        while (!statesToVisit.isEmpty()) {
            BroadcastState state = statesToVisit.remove();
            if (findFarthestDistance(state.robots(), shelterDistances) == 0) {
                return state.instructions();
            }
            if (state.instructions() > fewestInstructions.get(state.robots())) {
                continue;
            }

            int nextInstructions = state.instructions() + 1;
            for (Direction direction : Direction.values()) {
                List<GridPosition> nextRobots = moveRobots(region, state.robots(), direction);
                if (nextInstructions < fewestInstructions.getOrDefault(nextRobots, UNREACHABLE)) {
                    fewestInstructions.put(nextRobots, nextInstructions);
                    int estimatedTotal = nextInstructions + findFarthestDistance(nextRobots, shelterDistances);
                    statesToVisit.add(new BroadcastState(nextRobots, nextInstructions, estimatedTotal));
                }
            }
        }

        throw new IllegalStateException("No broadcast sequence moves every robot into a shelter");
    }

    private static void requireSeparateMazes(List<String> region, List<GridPosition> robots) {
        // each robot walks alone in its own maze, so they never bump into each other
        for (GridPosition robot : robots) {
            Map<GridPosition, Integer> distances = findDistances(region, List.of(robot));
            for (GridPosition otherRobot : robots) {
                if (!otherRobot.equals(robot) && distances.containsKey(otherRobot)) {
                    throw new IllegalStateException("Robots share a maze: " + robot + " and " + otherRobot);
                }
            }
        }
    }

    private static int findFarthestDistance(List<GridPosition> robots, Map<GridPosition, Integer> shelterDistances) {
        // the farthest robot needs at least this many instructions
        int farthestDistance = 0;

        for (GridPosition robot : robots) {
            Integer distance = shelterDistances.get(robot);
            if (distance == null) {
                throw new IllegalStateException("No shelter within reach of " + robot);
            }
            farthestDistance = Math.max(farthestDistance, distance);
        }

        return farthestDistance;
    }

    private static List<GridPosition> moveRobots(List<String> region, List<GridPosition> robots, Direction direction) {
        List<GridPosition> movedRobots = new ArrayList<>();

        for (GridPosition robot : robots) {
            GridPosition neighbor = findNeighbor(robot, direction);
            movedRobots.add(isCrystal(region, neighbor) ? robot : neighbor);
        }

        return movedRobots;
    }

    private static List<GridPosition> findPositions(List<String> region, char tile) {
        List<GridPosition> positions = new ArrayList<>();

        for (int row = 0; row < region.size(); row++) {
            for (int column = 0; column < region.get(row).length(); column++) {
                if (region.get(row).charAt(column) == tile) {
                    positions.add(new GridPosition(row, column));
                }
            }
        }

        return positions;
    }

    private static List<List<String>> parseRegions(String input) {
        List<List<String>> regions = new ArrayList<>();

        for (String region : input.trim().split(REGION_SEPARATOR)) {
            regions.add(region.lines().toList());
        }

        return regions;
    }
}
