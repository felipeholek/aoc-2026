package aoc.days;

import aoc.Day;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Day09 implements Day {

    private static final char DAMAGED = '.';
    private static final String OBSTRUCTION = "#";
    private static final String TRACES = "|-F7LJ";

    private static final Map<Character, Integer> PRINT_TIMES = Map.of(
            '|', 2,
            '-', 3,
            'F', 5,
            '7', 7,
            'L', 11,
            'J', 13);
    private static final int COLUMN_FACTOR = 1000;

    private record GridPosition(int row, int column) {
    }

    private enum Direction {
        UP(-1, 0, "|LJ"),
        DOWN(1, 0, "|F7"),
        LEFT(0, -1, "-7J"),
        RIGHT(0, 1, "-FL");

        private final int rowStep;
        private final int columnStep;
        private final String connectingTraces;

        Direction(int rowStep, int columnStep, String connectingTraces) {
            this.rowStep = rowStep;
            this.columnStep = columnStep;
            this.connectingTraces = connectingTraces;
        }

        private boolean isConnectedBy(char tile) {
            return connectingTraces.indexOf(tile) >= 0;
        }

        private Direction opposite() {
            return switch (this) {
                case UP -> DOWN;
                case DOWN -> UP;
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
            };
        }
    }

    @Override
    public Object part1(String input) {
        String[][] possibleTiles = parsePossibleTiles(input);

        deduceTraces(possibleTiles);

        return sumPrintTimes(possibleTiles);
    }

    @Override
    public Object part2(String input) {
        String[][] possibleTiles = parsePossibleTiles(input);

        deduceTraces(possibleTiles);
        repairAsSingleLoop(possibleTiles);

        return sumPrintTimes(possibleTiles);
    }

    private static void deduceTraces(String[][] possibleTiles) {
        List<GridPosition> positions = new ArrayList<>();
        for (int row = 0; row < possibleTiles.length; row++) {
            for (int column = 0; column < possibleTiles[row].length; column++) {
                positions.add(new GridPosition(row, column));
            }
        }

        if (!narrowDown(possibleTiles, positions)) {
            throw new IllegalStateException("The traces on the board contradict each other");
        }
    }

    // false when some position runs out of tiles
    private static boolean narrowDown(String[][] possibleTiles, List<GridPosition> startPositions) {
        Queue<GridPosition> positionsToCheck = new ArrayDeque<>(startPositions);

        while (!positionsToCheck.isEmpty()) {
            GridPosition position = positionsToCheck.remove();
            int row = position.row();
            int column = position.column();
            if (isOutside(possibleTiles, row, column)) {
                continue;
            }

            String fittingTiles = findFittingTiles(possibleTiles, row, column);
            if (fittingTiles.isEmpty()) {
                return false;
            }
            if (!fittingTiles.equals(possibleTiles[row][column])) {
                possibleTiles[row][column] = fittingTiles;
                positionsToCheck.addAll(findNeighbors(row, column));
            }
        }

        return true;
    }

    private static List<GridPosition> findNeighbors(int row, int column) {
        List<GridPosition> neighbors = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            neighbors.add(new GridPosition(row + direction.rowStep, column + direction.columnStep));
        }
        return neighbors;
    }

    private static String findFittingTiles(String[][] possibleTiles, int row, int column) {
        StringBuilder fittingTiles = new StringBuilder();

        for (char tile : possibleTiles[row][column].toCharArray()) {
            if (fitsAllNeighbors(possibleTiles, row, column, tile)) {
                fittingTiles.append(tile);
            }
        }

        return fittingTiles.toString();
    }

    private static boolean fitsAllNeighbors(String[][] possibleTiles, int row, int column, char tile) {
        for (Direction direction : Direction.values()) {
            String neighborTiles = findPossibleTiles(
                    possibleTiles, row + direction.rowStep, column + direction.columnStep);
            if (!fitsNeighbor(tile, direction, neighborTiles)) {
                return false;
            }
        }
        return true;
    }

    private static boolean fitsNeighbor(char tile, Direction direction, String neighborTiles) {
        // both sides connect or neither does
        boolean connects = direction.isConnectedBy(tile);

        for (char neighborTile : neighborTiles.toCharArray()) {
            if (direction.opposite().isConnectedBy(neighborTile) == connects) {
                return true;
            }
        }
        return false;
    }

    private static String findPossibleTiles(String[][] possibleTiles, int row, int column) {
        // nothing connects past the edge just as an obstruction
        if (isOutside(possibleTiles, row, column)) {
            return OBSTRUCTION;
        }
        return possibleTiles[row][column];
    }

    private static boolean isOutside(String[][] possibleTiles, int row, int column) {
        return row < 0 || row >= possibleTiles.length || column < 0 || column >= possibleTiles[row].length;
    }

    private static long sumPrintTimes(String[][] possibleTiles) {
        long printTimeSum = 0;

        for (int row = 0; row < possibleTiles.length; row++) {
            for (int column = 0; column < possibleTiles[row].length; column++) {
                String tiles = possibleTiles[row][column];
                if (tiles.length() == 1 && !tiles.equals(OBSTRUCTION)) {
                    long positionFactor = 1 + row + (long) COLUMN_FACTOR * column;
                    printTimeSum += PRINT_TIMES.get(tiles.charAt(0)) * positionFactor;
                }
            }
        }

        return printTimeSum;
    }

    private static void repairAsSingleLoop(String[][] possibleTiles) {
        int traceCount = countTraces(possibleTiles);
        boolean changed = true;

        while (changed) {
            changed = false;

            for (int row = 0; row < possibleTiles.length; row++) {
                for (int column = 0; column < possibleTiles[row].length; column++) {
                    if (removeImpossibleTraces(possibleTiles, row, column, traceCount)) {
                        changed = true;
                    }
                }
            }
        }

        if (!isFullyRepaired(possibleTiles)) {
            throw new IllegalStateException("Some damaged traces could not be deduced");
        }
    }

    private static boolean removeImpossibleTraces(String[][] possibleTiles, int row, int column, int traceCount) {
        String tiles = possibleTiles[row][column];
        if (tiles.length() == 1) {
            return false;
        }

        StringBuilder workingTraces = new StringBuilder();
        for (char trace : tiles.toCharArray()) {
            if (canPlaceTrace(possibleTiles, row, column, trace, traceCount)) {
                workingTraces.append(trace);
            }
        }
        if (workingTraces.length() == tiles.length()) {
            return false;
        }

        possibleTiles[row][column] = workingTraces.toString();
        if (workingTraces.isEmpty() || !narrowDown(possibleTiles, findNeighbors(row, column))) {
            throw new IllegalStateException("No trace works at row " + row + ", column " + column);
        }
        return true;
    }

    private static boolean canPlaceTrace(String[][] possibleTiles, int row, int column, char trace, int traceCount) {
        // try it on a copy and see if anything breaks
        String[][] attempt = copyTiles(possibleTiles);
        attempt[row][column] = String.valueOf(trace);

        return narrowDown(attempt, findNeighbors(row, column))
                && !closesSmallLoop(attempt, row, column, traceCount);
    }

    private static String[][] copyTiles(String[][] possibleTiles) {
        String[][] copy = new String[possibleTiles.length][];
        for (int row = 0; row < possibleTiles.length; row++) {
            copy[row] = possibleTiles[row].clone();
        }
        return copy;
    }

    private static boolean closesSmallLoop(String[][] possibleTiles, int startRow, int startColumn,
                                           int traceCount) {
        Direction direction = findExit(possibleTiles[startRow][startColumn].charAt(0), null);
        int row = startRow + direction.rowStep;
        int column = startColumn + direction.columnStep;
        int loopLength = 1;

        while (row != startRow || column != startColumn) {
            String tiles = possibleTiles[row][column];
            if (tiles.length() > 1) {
                return false;
            }

            direction = findExit(tiles.charAt(0), direction.opposite());
            row += direction.rowStep;
            column += direction.columnStep;
            loopLength++;
        }

        return loopLength < traceCount;
    }

    private static Direction findExit(char trace, Direction entry) {
        for (Direction direction : Direction.values()) {
            if (direction != entry && direction.isConnectedBy(trace)) {
                return direction;
            }
        }
        throw new IllegalStateException("No exit for trace " + trace);
    }

    private static int countTraces(String[][] possibleTiles) {
        int traceCount = 0;

        for (String[] row : possibleTiles) {
            for (String tiles : row) {
                if (!tiles.equals(OBSTRUCTION)) {
                    traceCount++;
                }
            }
        }

        return traceCount;
    }

    private static boolean isFullyRepaired(String[][] possibleTiles) {
        for (String[] row : possibleTiles) {
            for (String tiles : row) {
                if (tiles.length() > 1) {
                    return false;
                }
            }
        }
        return true;
    }

    private static String[][] parsePossibleTiles(String input) {
        List<String> lines = input.lines().filter(line -> !line.isBlank()).toList();
        String[][] possibleTiles = new String[lines.size()][];

        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row).trim();
            possibleTiles[row] = new String[line.length()];

            for (int column = 0; column < line.length(); column++) {
                char tile = line.charAt(column);
                possibleTiles[row][column] = tile == DAMAGED ? TRACES : String.valueOf(tile);
            }
        }

        return possibleTiles;
    }
}
