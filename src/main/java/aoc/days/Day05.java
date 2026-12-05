package aoc.days;

import aoc.Day;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day05 implements Day {

    private static final int MAX_PRESSES = 3;
    private static final long MAX_SCREEN_VALUE = 9999;
    private static final String REPLACE_SEPARATOR = "->";

    @Override
    public Object part1(String input) {
        List<String> buttons = parseButtons(input);
        Set<Long> currentValues = Set.of(0L);
        Set<Long> reachableValues = new HashSet<>(currentValues);

        for (int press = 1; press <= MAX_PRESSES; press++) {
            Set<Long> nextValues = new HashSet<>();

            for (long value : currentValues) {
                for (String button : buttons) {
                    nextValues.add(pressButton(value, button));
                }
            }

            reachableValues.addAll(nextValues);
            currentValues = nextValues;
        }

        return sumValues(reachableValues);
    }

    @Override
    public Object part2(String input) {
        List<String> buttons = parseButtons(input);
        Set<Long> currentValues = Set.of(0L);
        Set<Long> reachableValues = new HashSet<>(currentValues);

        while (!currentValues.isEmpty()) {
            Set<Long> newValues = new HashSet<>();

            for (long value : currentValues) {
                for (String button : buttons) {
                    long nextValue = pressButtonOnLimitedScreen(value, button);
                    if (reachableValues.add(nextValue)) {
                        newValues.add(nextValue);
                    }
                }
            }

            currentValues = newValues;
        }

        return sumValues(reachableValues);
    }

    private static long sumValues(Set<Long> values) {
        long sum = 0;
        for (long value : values) {
            sum += value;
        }
        return sum;
    }

    private static long pressButtonOnLimitedScreen(long value, String button) {
        long nextValue = pressButton(value, button);
        if (nextValue > MAX_SCREEN_VALUE) {
            return value;
        }
        return nextValue;
    }

    private static List<String> parseButtons(String input) {
        return List.of(input.replace("[", "").replace("]", "").trim().split("\\s+"));
    }

    private static long pressButton(long value, String button) {
        if (button.equals("oct")) {
            return toOctal(value);
        }
        if (button.equals("bksp")) {
            return backspace(value);
        }
        if (button.startsWith("*")) {
            return value * Long.parseLong(button.substring(1));
        }
        if (button.startsWith("/")) {
            return value / Long.parseLong(button.substring(1));
        }
        if (button.contains(REPLACE_SEPARATOR)) {
            String[] fromTo = button.split(REPLACE_SEPARATOR);
            return replaceDigits(value, fromTo[0], fromTo[1]);
        }
        return append(value, button);
    }

    private static long append(long value, String digits) {
        if (value == 0) {
            return Long.parseLong(digits);
        }
        return Long.parseLong(value + digits);
    }

    private static long replaceDigits(long value, String from, String to) {
        return Long.parseLong(String.valueOf(value).replace(from, to));
    }

    private static long toOctal(long value) {
        return Long.parseLong(Long.toOctalString(value));
    }

    private static long backspace(long value) {
        String digits = String.valueOf(value);
        if (digits.length() == 1) {
            return 0;
        }
        return Long.parseLong(digits.substring(0, digits.length() - 1));
    }
}
