package aoc.days;

import aoc.Day;
import aoc.util.Input;

import java.util.HashMap;
import java.util.Map;

public class Day01 implements Day {

    @Override
    public Object part1(String input) {
        Map<Integer, Integer> counts = counts(input);

        return counts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .limit(3)
                .mapToLong(Map.Entry::getKey)
                .reduce(1L, (a, b) -> a * b);
    }

    @Override
    public Object part2(String input) {
        Map<Integer, Integer> counts = counts(input);

        return counts.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(3)
                .mapToLong(Map.Entry::getKey)
                .reduce(1L, (a, b) -> a * b);
    }

    private static Map<Integer, Integer> counts(String input) {
        Map<Integer, Integer> counts = new HashMap<>();
        for (int n : Input.toIntList(input)) {
            counts.merge(n, 1, Integer::sum);
        }
        return counts;
    }
}
