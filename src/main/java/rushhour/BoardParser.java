package rushhour;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Factory that builds a board from text: first line "rows cols", then "id position length H|V role" per vehicle. */
public final class BoardParser {

    private BoardParser() {
    }

    /** Reads and parses a level file. */
    public static Board parseFile(Path path) throws IOException {
        return parse(Files.readAllLines(path));
    }

    /** Parses level lines; throws IllegalArgumentException on any problem. */
    public static Board parse(List<String> lines) {
        List<String> content = lines.stream().map(String::trim).filter(s -> !s.isEmpty()).toList();
        if (content.isEmpty()) {
            throw new IllegalArgumentException("Empty level");
        }
        String[] size = content.get(0).split("\\s+");
        if (size.length != 2) {
            throw new IllegalArgumentException("First line must be: rows cols");
        }
        List<Vehicle> vehicles = new ArrayList<>();
        for (String line : content.subList(1, content.size())) {
            vehicles.add(parseVehicle(line.split("\\s+")));
        }
        Board board = new Board(number(size[0]), number(size[1]), vehicles);
        if (!board.hasBothHeroes()) {
            throw new IllegalArgumentException("Level needs one HERO_A and one HERO_B");
        }
        return board;
    }

    /** Builds a vehicle from the five tokens id, position, length, orientation, role. */
    public static Vehicle parseVehicle(String[] t) {
        if (t.length != 5 || t[0].length() != 1 || t[3].length() != 1) {
            throw new IllegalArgumentException("Bad vehicle line: " + String.join(" ", t));
        }
        return new Vehicle(t[0].charAt(0), Position.parse(t[1]), number(t[2]),
                Orientation.fromSymbol(t[3].charAt(0)), Role.valueOf(t[4].toUpperCase()));
    }

    private static int number(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a number: " + text);
        }
    }
}
