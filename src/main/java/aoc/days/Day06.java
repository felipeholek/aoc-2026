package aoc.days;

import aoc.Day;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Day06 implements Day {
    // this one was brutal for a Sunday morning tbh

    private static final int INNER_LIGHT_CONNECTIONS = 4;
    private static final int CORNER_LIGHT_CONNECTIONS = 2;
    private static final String LIGHT_SEPARATOR = "-";
    private static final String CONNECTION_SEPARATOR = ",";

    private static final Map<Integer, Coordinate> ANCHOR_LIGHTS = Map.of(
            1, new Coordinate(47, 30),
            2, new Coordinate(29, 59),
            3, new Coordinate(56, 35));
    private static final int TARGET_LIGHT = 2026;

    private record Coordinate(long x, long y) {
    }

    private record GridPosition(int row, int column) {
    }

    @Override
    public Object part1(String input) {
        Map<Integer, Set<Integer>> connections = parseConnections(input);

        while (connections.size() > 1) {
            Set<Integer> outerRing = findOuterRing(connections);
            removeLights(connections, outerRing);
        }

        return connections.keySet().iterator().next();
    }

    @Override
    public Object part2(String input) {
        Map<Integer, Coordinate> coordinates = computeCoordinates(input);
        Coordinate targetCoordinate = coordinates.get(TARGET_LIGHT);

        return targetCoordinate.x() + "," + targetCoordinate.y();
    }

    static Map<Integer, Coordinate> computeCoordinates(String input) {
        int[][] grid = buildGrid(parseConnections(input));
        Map<Integer, GridPosition> positions = findGridPositions(grid);

        GridPosition position1 = positions.get(1);
        GridPosition position2 = positions.get(2);
        GridPosition position3 = positions.get(3);
        Coordinate anchor1 = ANCHOR_LIGHTS.get(1);

        long rowsTo2 = position2.row() - position1.row();
        long columnsTo2 = position2.column() - position1.column();
        long rowsTo3 = position3.row() - position1.row();
        long columnsTo3 = position3.column() - position1.column();
        Coordinate offsetTo2 = difference(ANCHOR_LIGHTS.get(2), anchor1);
        Coordinate offsetTo3 = difference(ANCHOR_LIGHTS.get(3), anchor1);

        long determinant = rowsTo2 * columnsTo3 - columnsTo2 * rowsTo3;
        Coordinate rowStep = divide(
                difference(scale(offsetTo2, columnsTo3), scale(offsetTo3, columnsTo2)), determinant);
        Coordinate columnStep = divide(
                difference(scale(offsetTo3, rowsTo2), scale(offsetTo2, rowsTo3)), determinant);

        Map<Integer, Coordinate> coordinates = new HashMap<>();
        for (Map.Entry<Integer, GridPosition> entry : positions.entrySet()) {
            GridPosition position = entry.getValue();
            Coordinate rowOffset = scale(rowStep, position.row() - position1.row());
            Coordinate columnOffset = scale(columnStep, position.column() - position1.column());
            coordinates.put(entry.getKey(), sum(anchor1, sum(rowOffset, columnOffset)));
        }

        return coordinates;
    }

    private static int[][] buildGrid(Map<Integer, Set<Integer>> connections) {
        int size = (int) Math.round(Math.sqrt(connections.size()));
        int[][] grid = new int[size][size];
        Set<Integer> placedLights = new HashSet<>();

        int corner = findCorner(connections);
        grid[0][0] = corner;
        grid[0][1] = connections.get(corner).iterator().next();
        placedLights.add(grid[0][0]);
        placedLights.add(grid[0][1]);

        // first row
        for (int column = 2; column < size; column++) {
            grid[0][column] = findUnplacedNeighbor(connections, grid[0][column - 1], placedLights, true);
            placedLights.add(grid[0][column]);
        }

        // other rows
        for (int row = 1; row < size; row++) {
            for (int column = 0; column < size; column++) {
                grid[row][column] = findUnplacedNeighbor(connections, grid[row - 1][column], placedLights, false);
                placedLights.add(grid[row][column]);
            }
        }

        return grid;
    }

    private static int findCorner(Map<Integer, Set<Integer>> connections) {
        for (Map.Entry<Integer, Set<Integer>> entry : connections.entrySet()) {
            if (entry.getValue().size() == CORNER_LIGHT_CONNECTIONS) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("No corner light found");
    }

    private static int findUnplacedNeighbor(Map<Integer, Set<Integer>> connections, int light,
                                            Set<Integer> placedLights, boolean onBorder) {
        for (int neighbor : connections.get(light)) {
            boolean neighborOnBorder = connections.get(neighbor).size() < INNER_LIGHT_CONNECTIONS;
            if (!placedLights.contains(neighbor) && (!onBorder || neighborOnBorder)) {
                return neighbor;
            }
        }
        throw new IllegalStateException("No unplaced neighbor found for light " + light);
    }

    private static Map<Integer, GridPosition> findGridPositions(int[][] grid) {
        Map<Integer, GridPosition> positions = new HashMap<>();

        for (int row = 0; row < grid.length; row++) {
            for (int column = 0; column < grid[row].length; column++) {
                positions.put(grid[row][column], new GridPosition(row, column));
            }
        }

        return positions;
    }

    private static Coordinate sum(Coordinate first, Coordinate second) {
        return new Coordinate(first.x() + second.x(), first.y() + second.y());
    }

    private static Coordinate difference(Coordinate first, Coordinate second) {
        return new Coordinate(first.x() - second.x(), first.y() - second.y());
    }

    private static Coordinate scale(Coordinate coordinate, long factor) {
        return new Coordinate(coordinate.x() * factor, coordinate.y() * factor);
    }

    private static Coordinate divide(Coordinate coordinate, long divisor) {
        if (coordinate.x() % divisor != 0 || coordinate.y() % divisor != 0) {
            throw new IllegalStateException("Grid step is not a whole number: " + coordinate + " / " + divisor);
        }
        return new Coordinate(coordinate.x() / divisor, coordinate.y() / divisor);
    }

    private static Map<Integer, Set<Integer>> parseConnections(String input) {
        Map<Integer, Set<Integer>> connections = new HashMap<>();
        List<String> lines = input.lines().filter(line -> !line.isBlank()).toList();

        for (String line : lines) {
            String[] parts = line.trim().split(LIGHT_SEPARATOR);
            int light = Integer.parseInt(parts[0]);

            for (String neighbor : parts[1].split(CONNECTION_SEPARATOR)) {
                connect(connections, light, Integer.parseInt(neighbor));
            }
        }

        return connections;
    }

    private static void connect(Map<Integer, Set<Integer>> connections, int light, int neighbor) {
        connections.computeIfAbsent(light, _ -> new HashSet<>()).add(neighbor);
        connections.computeIfAbsent(neighbor, _ -> new HashSet<>()).add(light);
    }

    private static Set<Integer> findOuterRing(Map<Integer, Set<Integer>> connections) {
        Set<Integer> outerRing = new HashSet<>();

        for (Map.Entry<Integer, Set<Integer>> entry : connections.entrySet()) {
            if (entry.getValue().size() < INNER_LIGHT_CONNECTIONS) {
                outerRing.add(entry.getKey());
            }
        }

        return outerRing;
    }

    private static void removeLights(Map<Integer, Set<Integer>> connections, Set<Integer> lightsToRemove) {
        for (int light : lightsToRemove) {
            connections.remove(light);
        }

        for (Set<Integer> neighbors : connections.values()) {
            neighbors.removeAll(lightsToRemove);
        }
    }
}
