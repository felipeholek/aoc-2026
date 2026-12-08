package aoc.days;

import aoc.Day;

import java.util.List;

public class Day08 implements Day {

    private static final String PARAMETER_SEPARATOR = ": ";
    private static final long PASSWORD_START_OFFSET = 100_000_000_000_000L;

    private record PasswordParameters(String seed, int passwordStart, int passwordLength) {
    }

    @Override
    public Object part1(String input) {
        PasswordParameters parameters = parseParameters(input);
        int passwordEnd = parameters.passwordStart() - 1 + parameters.passwordLength();

        String extended = extendUntilLength(parameters.seed(), passwordEnd);

        return extended.substring(parameters.passwordStart() - 1, passwordEnd);
    }

    @Override
    public Object part2(String input) {
        PasswordParameters parameters = parseParameters(input);
        long passwordStart = parameters.passwordStart() + PASSWORD_START_OFFSET;
        long passwordEnd = passwordStart - 1 + parameters.passwordLength();

        StringBuilder password = new StringBuilder();
        for (long index = passwordStart - 1; index < passwordEnd; index++) {
            password.append(findLetterAt(parameters.seed(), index));
        }

        return password.toString();
    }

    private static String extendUntilLength(String seed, int minimumLength) {
        StringBuilder letters = new StringBuilder(seed);
        int step = 1;

        while (letters.length() < minimumLength) {
            extendOnce(letters, step);
            step++;
        }

        return letters.toString();
    }

    private static void extendOnce(StringBuilder letters, int step) {
        int firstCopiedIndex = step - 1;
        String copied = letters.substring(firstCopiedIndex, firstCopiedIndex + step);
        letters.append(new StringBuilder(copied).reverse());
    }

    private static char findLetterAt(String seed, long index) {
        long currentIndex = index;

        while (currentIndex >= seed.length()) {
            currentIndex = findCopiedFromIndex(seed.length(), currentIndex);
        }

        return seed.charAt((int) currentIndex);
    }

    private static long findCopiedFromIndex(int seedLength, long index) {
        long step = 1;
        long firstAppendedIndex = seedLength;

        while (index >= firstAppendedIndex + step) {
            firstAppendedIndex += step;
            step++;
        }

        // appended in reverse
        long firstCopiedIndex = step - 1;
        long lastCopiedIndex = firstCopiedIndex + step - 1;
        return lastCopiedIndex - (index - firstAppendedIndex);
    }

    private static PasswordParameters parseParameters(String input) {
        List<String> lines = input.lines().filter(line -> !line.isBlank()).toList();

        String seed = readValue(lines.get(0));
        int passwordStart = Integer.parseInt(readValue(lines.get(1)));
        int passwordLength = Integer.parseInt(readValue(lines.get(2)));

        return new PasswordParameters(seed, passwordStart, passwordLength);
    }

    private static String readValue(String line) {
        return line.split(PARAMETER_SEPARATOR)[1].trim();
    }
}
