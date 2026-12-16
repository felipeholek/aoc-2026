package aoc.days;

import aoc.Day;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Day11 implements Day {

    private static final long PI_ITEM_NUMBER = 2026;
    private static final String CONDITION_SEPARATOR = " if acc ";
    private static final String WORD_SEPARATOR = " ";
    private static final String ADD_PREFIX = "acc = acc + ";

    private enum Operation {
        ADD,
        SUBTRACT_FROM
    }

    private enum Comparison {
        LESS_THAN,
        GREATER_THAN,
        ALWAYS
    }

    private record Instruction(Operation operation, long value, Comparison comparison, long limit) {
    }

    // every accumulator value in it comes from locationCount location IDs
    private record AccumulatorRange(long lowest, long highest, long locationCount) {
    }

    @Override
    public Object part1(String input) {
        List<Instruction> program = parseProgram(input);

        return run(program);
    }

    @Override
    public Object part2(String input) {
        List<Instruction> program = parseProgram(input);
        long maxLocation = findMaxLocation(program);
        List<AccumulatorRange> ranges = List.of(new AccumulatorRange(-maxLocation, maxLocation, 1));

        for (Instruction instruction : program) {
            ranges = mergeOverlaps(runOnRanges(instruction, ranges));
        }

        return countLocationsReaching(ranges);
    }

    private static long run(List<Instruction> program) {
        long accumulator = Day11.PI_ITEM_NUMBER;

        for (Instruction instruction : program) {
            if (meetsCondition(instruction, accumulator)) {
                accumulator = execute(instruction, accumulator);
            }
        }

        return accumulator;
    }

    private static boolean meetsCondition(Instruction instruction, long accumulator) {
        return switch (instruction.comparison()) {
            case LESS_THAN -> accumulator < instruction.limit();
            case GREATER_THAN -> accumulator > instruction.limit();
            case ALWAYS -> true;
        };
    }

    private static long execute(Instruction instruction, long accumulator) {
        return switch (instruction.operation()) {
            case ADD -> accumulator + instruction.value();
            case SUBTRACT_FROM -> instruction.value() - accumulator;
        };
    }

    private static long findMaxLocation(List<Instruction> program) {
        // each instruction moves acc at most |value| closer to zero
        long maxLocation = Math.abs(Day11.PI_ITEM_NUMBER);

        for (Instruction instruction : program) {
            maxLocation += Math.abs(instruction.value());
        }

        return maxLocation;
    }

    private static List<AccumulatorRange> runOnRanges(Instruction instruction, List<AccumulatorRange> ranges) {
        List<AccumulatorRange> nextRanges = new ArrayList<>();

        for (AccumulatorRange range : ranges) {
            for (AccumulatorRange piece : splitByCondition(instruction, range)) {
                if (meetsCondition(instruction, piece.lowest())) {
                    nextRanges.add(executeOnRange(instruction, piece));
                } else {
                    nextRanges.add(piece);
                }
            }
        }

        return nextRanges;
    }

    private static List<AccumulatorRange> splitByCondition(Instruction instruction, AccumulatorRange range) {
        // first value of the upper piece
        long splitAt = switch (instruction.comparison()) {
            case LESS_THAN -> instruction.limit();
            case GREATER_THAN -> instruction.limit() + 1;
            case ALWAYS -> range.lowest();
        };

        if (splitAt <= range.lowest() || splitAt > range.highest()) {
            return List.of(range);
        }
        return List.of(
                new AccumulatorRange(range.lowest(), splitAt - 1, range.locationCount()),
                new AccumulatorRange(splitAt, range.highest(), range.locationCount()));
    }

    private static AccumulatorRange executeOnRange(Instruction instruction, AccumulatorRange range) {
        // both operations keep the range in one piece, subtracting flips it
        long first = execute(instruction, range.lowest());
        long last = execute(instruction, range.highest());
        return new AccumulatorRange(Math.min(first, last), Math.max(first, last), range.locationCount());
    }

    private static List<AccumulatorRange> mergeOverlaps(List<AccumulatorRange> ranges) {
        // without this the ranges double on every condition
        TreeMap<Long, Long> countChanges = new TreeMap<>();
        for (AccumulatorRange range : ranges) {
            countChanges.merge(range.lowest(), range.locationCount(), Long::sum);
            countChanges.merge(range.highest() + 1, -range.locationCount(), Long::sum);
        }

        List<AccumulatorRange> mergedRanges = new ArrayList<>();
        long locationCount = 0;
        Long rangeStart = null;

        for (Map.Entry<Long, Long> change : countChanges.entrySet()) {
            if (rangeStart != null && locationCount > 0) {
                mergedRanges.add(new AccumulatorRange(rangeStart, change.getKey() - 1, locationCount));
            }
            locationCount += change.getValue();
            rangeStart = change.getKey();
        }

        return mergedRanges;
    }

    private static long countLocationsReaching(List<AccumulatorRange> ranges) {
        long count = 0;

        for (AccumulatorRange range : ranges) {
            if (range.lowest() <= Day11.PI_ITEM_NUMBER && Day11.PI_ITEM_NUMBER <= range.highest()) {
                count += range.locationCount();
            }
        }

        return count;
    }

    private static List<Instruction> parseProgram(String input) {
        List<Instruction> program = new ArrayList<>();
        List<String> lines = input.lines().filter(line -> !line.isBlank()).toList();

        for (String line : lines) {
            program.add(parseInstruction(line.trim()));
        }

        return program;
    }

    private static Instruction parseInstruction(String line) {
        // "acc = acc + 5 if acc < 10" / "acc = 93 - acc"
        String[] parts = line.split(CONDITION_SEPARATOR);
        String action = parts[0];

        Operation operation;
        long value;
        if (action.startsWith(ADD_PREFIX)) {
            operation = Operation.ADD;
            value = Long.parseLong(action.substring(ADD_PREFIX.length()));
        } else {
            operation = Operation.SUBTRACT_FROM;
            value = Long.parseLong(action.split(WORD_SEPARATOR)[2]);
        }

        if (parts.length == 1) {
            return new Instruction(operation, value, Comparison.ALWAYS, 0);
        }

        String[] condition = parts[1].split(WORD_SEPARATOR);
        Comparison comparison = condition[0].equals("<") ? Comparison.LESS_THAN : Comparison.GREATER_THAN;
        return new Instruction(operation, value, comparison, Long.parseLong(condition[1]));
    }
}
