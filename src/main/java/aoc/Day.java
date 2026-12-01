package aoc;

/** Contract for each day. Takes the raw input, which makes testing with the puzzle example easy. */
public interface Day {
    Object part1(String input);

    Object part2(String input);
}
