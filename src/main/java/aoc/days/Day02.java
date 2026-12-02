package aoc.days;

import aoc.Day;

import java.util.Comparator;
import java.util.stream.Collectors;

public class Day02 implements Day {

    private static final String SEQUENCE = "roygbv";
    private static final int SEQUENCE_LENGTH = SEQUENCE.length();

    @Override
    public Object part1(String input) {
        char from = SEQUENCE.charAt(0);
        int distanceSum = 0;

        for (char c : input.toCharArray()) {
            distanceSum += findDistance(from, c);
            from = c;
        }

        return distanceSum;
    }

    @Override
    public Object part2(String input) {
        String optimizedInput = optimizeDistance(input);
        char from = SEQUENCE.charAt(0);
        int distanceSum = 0;

        for (char c : optimizedInput.toCharArray()) {
            distanceSum += findDistance(from, c);
            from = c;
        }

        return distanceSum;
    }

    private static int findDistance(char from, char to) {
        int d = (SEQUENCE.indexOf(to) - SEQUENCE.indexOf(from) + SEQUENCE_LENGTH) % SEQUENCE_LENGTH;
        return d == 0 ? SEQUENCE_LENGTH : d;
    }

    private static String optimizeDistance(String input) {
        Comparator<Character> perDistance = (c1, c2) -> {
            int i1 = SEQUENCE.indexOf(c1);
            int i2 = SEQUENCE.indexOf(c2);

            if (i1 == -1 && i2 == -1) return 0;
            if (i1 == -1) return -1;
            if (i2 == -1) return 1;
            return Integer.compare((SEQUENCE_LENGTH - i1) % SEQUENCE_LENGTH, (SEQUENCE_LENGTH - i2) % SEQUENCE_LENGTH);
        };

        return input.chars()
                .mapToObj(c -> (char) c)
                .sorted(perDistance)
                .map(String::valueOf)
                .collect(Collectors.joining());
    }
}
