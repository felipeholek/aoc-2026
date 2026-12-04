package aoc.days;

import aoc.Day;

import java.util.List;

public class Day04 implements Day {

    private static final char UNKNOWN = '?';
    private static final char EMPTY = '\0';

    @Override
    public Object part1(String input) {
        List<String> barcodes = input.lines().filter(line -> !line.isBlank()).toList();
        int instructionSum = 0;

        for (String barcode : barcodes) {
            instructionSum += findShortestInstruction(barcode);
        }

        return instructionSum;
    }

    @Override
    public Object part2(String input) {
        String barcode = String.join("", input.lines().toList());

        return findShortestInstruction(barcode);
    }

    private static int findShortestInstruction(String barcode) {
        int barcodeLength = barcode.length();

        for (int instructionLength = 1; instructionLength < barcodeLength; instructionLength++) {
            if (canPrint(barcode, instructionLength)) {
                return instructionLength;
            }
        }

        return barcodeLength;
    }

    private static boolean canPrint(String barcode, int instructionLength) {
        char[] instruction = new char[instructionLength];

        for (int i = 0; i < barcode.length(); i++) {
            char color = barcode.charAt(i);
            if (color == UNKNOWN) {
                continue;
            }

            int slot = i % instructionLength;
            if (instruction[slot] == EMPTY) {
                instruction[slot] = color;
            } else if (instruction[slot] != color) {
                return false;
            }
        }

        return true;
    }
}
