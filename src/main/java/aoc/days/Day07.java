package aoc.days;

import aoc.Day;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day07 implements Day {

    private static final String TARGET_LOCATION = "SHOVEL";
    private static final String BURIED_BARREL_LOCATION = "X";
    private static final String WORD_SEPARATOR = " ";
    private static final String COORDINATE_SEPARATOR = ",";
    private static final double ZERO_TOLERANCE = 1e-9;
    private static final double ROUNDING_TOLERANCE = 1e-6;

    private record Coordinate(long x, long y) {
    }

    private interface Instruction {
        String location();
    }

    private record FixedLocation(String location, Coordinate coordinate) implements Instruction {
    }

    private record OffsetFromLocation(String location, String referenceLocation, Coordinate offset)
            implements Instruction {
    }

    private record MidpointBetweenLocations(String location, String firstLocation, String secondLocation)
            implements Instruction {
    }

    // sum of (factor * location) = value, x and y share the same factors
    private record Equation(Map<String, Double> factorByLocation, double valueX, double valueY) {
    }

    @Override
    public Object part1(String input) {
        // one instruction per location is enough
        Map<String, Instruction> instructionByLocation = new HashMap<>();
        for (Instruction instruction : parseInstructions(input)) {
            instructionByLocation.put(instruction.location(), instruction);
        }

        Coordinate shovelCoordinate = findCoordinate(TARGET_LOCATION, instructionByLocation, new HashMap<>());

        return shovelCoordinate.x() + "," + shovelCoordinate.y();
    }

    @Override
    public Object part2(String input) {
        // walking forward never reaches X, so every line becomes an equation
        // repeated locations too, they're what pin X down
        List<Equation> equations = new ArrayList<>();
        for (Instruction instruction : parseInstructions(input)) {
            equations.add(toEquation(instruction));
        }

        Map<String, Equation> solvedEquationByLocation = solveBySubstitution(equations);
        Coordinate barrelCoordinate = readSolvedCoordinate(solvedEquationByLocation);

        return barrelCoordinate.x() + "," + barrelCoordinate.y();
    }

    private static Coordinate findCoordinate(String location, Map<String, Instruction> instructionByLocation,
                                             Map<String, Coordinate> knownCoordinates) {
        if (knownCoordinates.containsKey(location)) {
            return knownCoordinates.get(location);
        }

        Instruction instruction = instructionByLocation.get(location);
        if (instruction == null) {
            throw new IllegalStateException("No instruction for location " + location);
        }

        Coordinate coordinate = followInstruction(instruction, instructionByLocation, knownCoordinates);
        knownCoordinates.put(location, coordinate);
        return coordinate;
    }

    private static Coordinate followInstruction(Instruction instruction, Map<String, Instruction> instructionByLocation,
                                                Map<String, Coordinate> knownCoordinates) {
        if (instruction instanceof FixedLocation fixed) {
            return fixed.coordinate();
        }
        if (instruction instanceof OffsetFromLocation offsetFrom) {
            Coordinate reference = findCoordinate(offsetFrom.referenceLocation(), instructionByLocation, knownCoordinates);
            return sum(reference, offsetFrom.offset());
        }

        MidpointBetweenLocations between = (MidpointBetweenLocations) instruction;
        Coordinate first = findCoordinate(between.firstLocation(), instructionByLocation, knownCoordinates);
        Coordinate second = findCoordinate(between.secondLocation(), instructionByLocation, knownCoordinates);
        return divide(sum(first, second));
    }

    private static Equation toEquation(Instruction instruction) {
        Map<String, Double> factorByLocation = new HashMap<>();

        if (instruction instanceof FixedLocation(String location, Coordinate coordinate)) {
            // location = coordinate
            addFactor(factorByLocation, location, 1);
            return new Equation(factorByLocation, coordinate.x(), coordinate.y());
        }
        if (instruction instanceof OffsetFromLocation(String location, String referenceLocation, Coordinate offset)) {
            // location - reference = offset
            addFactor(factorByLocation, location, 1);
            addFactor(factorByLocation, referenceLocation, -1);
            return new Equation(factorByLocation, offset.x(), offset.y());
        }

        // 2 * location - first - second = 0
        MidpointBetweenLocations between = (MidpointBetweenLocations) instruction;
        addFactor(factorByLocation, between.location(), 2);
        addFactor(factorByLocation, between.firstLocation(), -1);
        addFactor(factorByLocation, between.secondLocation(), -1);
        return new Equation(factorByLocation, 0, 0);
    }

    private static Map<String, Equation> solveBySubstitution(List<Equation> equations) {
        Map<String, Equation> solvedEquationByLocation = new HashMap<>();

        for (Equation equation : equations) {
            // remove solved locations
            for (Map.Entry<String, Equation> solved : solvedEquationByLocation.entrySet()) {
                equation = substitute(equation, solved.getKey(), solved.getValue());
            }

            if (equation.factorByLocation().isEmpty()) {
                continue;
            }

            String locationToSolve = equation.factorByLocation().keySet().iterator().next();
            equation = divide(equation, equation.factorByLocation().get(locationToSolve));

            // remove the new location from the older equations
            for (Map.Entry<String, Equation> solved : solvedEquationByLocation.entrySet()) {
                solved.setValue(substitute(solved.getValue(), locationToSolve, equation));
            }
            solvedEquationByLocation.put(locationToSolve, equation);
        }

        return solvedEquationByLocation;
    }

    private static Coordinate readSolvedCoordinate(Map<String, Equation> solvedEquationByLocation) {
        // known only if no other location is left in its equation
        Equation equation = solvedEquationByLocation.get(BURIED_BARREL_LOCATION);
        if (equation == null || equation.factorByLocation().size() != 1) {
            throw new IllegalStateException("The instructions do not pin down location " + BURIED_BARREL_LOCATION);
        }
        return new Coordinate(roundToWholeNumber(equation.valueX()), roundToWholeNumber(equation.valueY()));
    }

    private static Equation substitute(Equation equation, String location, Equation solvedEquation) {
        if (!equation.factorByLocation().containsKey(location)) {
            return equation;
        }

        double factor = equation.factorByLocation().get(location);
        Map<String, Double> factorByLocation = new HashMap<>(equation.factorByLocation());
        for (Map.Entry<String, Double> entry : solvedEquation.factorByLocation().entrySet()) {
            addFactor(factorByLocation, entry.getKey(), -factor * entry.getValue());
        }

        return new Equation(factorByLocation,
                equation.valueX() - factor * solvedEquation.valueX(),
                equation.valueY() - factor * solvedEquation.valueY());
    }

    private static Equation divide(Equation equation, double divisor) {
        Map<String, Double> factorByLocation = new HashMap<>();
        for (Map.Entry<String, Double> entry : equation.factorByLocation().entrySet()) {
            factorByLocation.put(entry.getKey(), entry.getValue() / divisor);
        }
        return new Equation(factorByLocation, equation.valueX() / divisor, equation.valueY() / divisor);
    }

    private static void addFactor(Map<String, Double> factorByLocation, String location, double factor) {
        double newFactor = factorByLocation.getOrDefault(location, 0.0) + factor;
        if (Math.abs(newFactor) < ZERO_TOLERANCE) {
            factorByLocation.remove(location);
        } else {
            factorByLocation.put(location, newFactor);
        }
    }

    private static long roundToWholeNumber(double value) {
        long rounded = Math.round(value);
        if (Math.abs(value - rounded) > ROUNDING_TOLERANCE) {
            throw new IllegalStateException("Coordinate is not a whole number: " + value);
        }
        return rounded;
    }

    private static Coordinate sum(Coordinate first, Coordinate second) {
        return new Coordinate(first.x() + second.x(), first.y() + second.y());
    }

    private static Coordinate divide(Coordinate coordinate) {
        if (coordinate.x() % (long) 2 != 0 || coordinate.y() % (long) 2 != 0) {
            throw new IllegalStateException("Coordinate is not a whole number: " + coordinate + " / " + (long) 2);
        }
        return new Coordinate(coordinate.x() / (long) 2, coordinate.y() / (long) 2);
    }

    private static List<Instruction> parseInstructions(String input) {
        List<Instruction> instructions = new ArrayList<>();
        List<String> lines = input.lines().filter(line -> !line.isBlank()).toList();

        for (String line : lines) {
            instructions.add(parseInstruction(line.trim()));
        }

        return instructions;
    }

    private static Instruction parseInstruction(String line) {
        // "A is at 1,2" / "B is +1,-2 from A" / "C is between A and B"
        String[] words = line.split(WORD_SEPARATOR);
        String location = words[0];

        if (words[2].equals("at")) {
            return new FixedLocation(location, parseCoordinate(words[3]));
        }
        if (words[2].equals("between")) {
            return new MidpointBetweenLocations(location, words[3], words[5]);
        }
        return new OffsetFromLocation(location, words[4], parseCoordinate(words[2]));
    }

    private static Coordinate parseCoordinate(String text) {
        String[] parts = text.split(COORDINATE_SEPARATOR);
        return new Coordinate(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
    }

    // 230+ lines (╥﹏╥)
}
