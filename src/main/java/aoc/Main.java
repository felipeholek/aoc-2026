package aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

/**
 * Runner. {@code ./gradlew run --args="5"} runs day 5; with no arguments it runs every day
 * (1 to 12) that has an input in {@code inputs/dayNN.txt}.
 */
public class Main {
    static final int DAYS = 12;

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            for (int d = 1; d <= DAYS; d++) runDay(d);
            return;
        }
        for (String arg : args) {
            Integer n = parseDay(arg);
            if (n == null) {
                System.out.printf("Invalid day: %s (use a number from 1 to %d)%n", arg, DAYS);
            } else {
                runDay(n);
            }
        }
    }

    static Integer parseDay(String arg) {
        try {
            int n = Integer.parseInt(arg.trim());
            return n >= 1 && n <= DAYS ? n : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static Path inputPath(int n) {
        return Path.of("inputs/day%02d.txt".formatted(n));
    }

    static void runDay(int n) throws IOException {
        Path path = inputPath(n);
        if (!Files.exists(path)) {
            System.out.printf("Day %02d: input not found (%s)%n", n, path);
            return;
        }
        Day day = loadDay(n);
        if (day == null) {
            System.out.printf("Day %02d: class aoc.days.Day%02d not found%n", n, n);
            return;
        }
        String input = Files.readString(path);

        System.out.printf("== Day %02d ==%n", n);
        run("Part 1", () -> day.part1(input));
        run("Part 2", () -> day.part2(input));
    }

    static Day loadDay(int n) {
        try {
            return (Day) Class.forName("aoc.days.Day%02d".formatted(n))
                    .getDeclaredConstructor()
                    .newInstance();
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    static void run(String label, Supplier<Object> part) {
        long start = System.nanoTime();
        try {
            Object result = part.get();
            long ms = (System.nanoTime() - start) / 1_000_000;
            System.out.printf("%s: %s (%d ms)%n", label, result, ms);
        } catch (UnsupportedOperationException e) {
            System.out.printf("%s: not implemented%n", label);
        }
    }
}
