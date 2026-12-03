package aoc.days;

import aoc.Day;

import java.util.List;

public class Day03 implements Day {

    @Override
    public Object part1(String input) {
        List<String> inputGrid = input.lines().filter(line -> !line.isBlank()).toList();
        int gridSize = inputGrid.size();
        int squareCount = 0;

        for (int boxSize = gridSize; boxSize >= 2; boxSize--) {
            int positions = gridSize - boxSize + 1;

            for (int topRow = 0; topRow < positions; topRow++) {
                for (int leftCol = 0; leftCol < positions; leftCol++) {
                    if (isSquare(inputGrid, topRow, leftCol, boxSize)) {
                        squareCount++;
                    }
                }
            }
        }

        return squareCount;
    }

    @Override
    public Object part2(String input) {
        List<String> inputGrid = input.lines().filter(line -> !line.isBlank()).toList();
        int gridSize = inputGrid.size();
        int squareCount = 0;

        for (int boxSize = gridSize; boxSize >= 2; boxSize--) {
            int positions = gridSize - boxSize + 1;

            for (int topRow = 0; topRow < positions; topRow++) {
                for (int leftCol = 0; leftCol < positions; leftCol++) {
                    squareCount += countInscribedSquares(inputGrid, topRow, leftCol, boxSize);
                }
            }
        }

        return squareCount;
    }

    private static boolean isTree(List<String> grid, int row, int col) {
        return grid.get(row).charAt(col) == '#';
    }

    private static boolean isSquare(List<String> grid, int topRow, int leftCol, int size) {
        int rightCol = leftCol + size - 1;
        int bottomRow = topRow + size - 1;

        return isTree(grid, topRow, leftCol)
                && isTree(grid, topRow, rightCol)
                && isTree(grid, bottomRow, leftCol)
                && isTree(grid, bottomRow, rightCol);
    }

    private static int countInscribedSquares(List<String> grid, int topRow, int leftCol, int boxSize) {
        int span = boxSize - 1;
        int rightCol = leftCol + span;
        int bottomRow = topRow + span;
        int count = 0;

        for (int offset = 0; offset < span; offset++) {
            if (isTree(grid, topRow, leftCol + offset)
                    && isTree(grid, topRow + offset, rightCol)
                    && isTree(grid, bottomRow, rightCol - offset)
                    && isTree(grid, bottomRow - offset, leftCol)) {
                count++;
            }
        }

        return count;
    }
}
