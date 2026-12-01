package aoc.util;

import java.util.List;

public final class Input {

    private Input() {
    }

    public static List<Integer> toIntList(String input) {
        return input.lines()
                .filter(line -> !line.isBlank())
                .map(Integer::parseInt)
                .toList();
    }
}
