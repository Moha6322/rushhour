package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BoardParserTest {

    @Test
    void parsesValidLevel() {
        Board board = BoardParser.parse(List.of("2 6", "A a1 2 H HERO_A", "B e2 2 H HERO_B", "C c1 2 V NEUTRAL"));
        assertEquals(2, board.rows());
        assertEquals(6, board.cols());
        assertEquals(3, board.vehicles().size());
        assertEquals(Orientation.VERTICAL, board.vehicle('C').orElseThrow().orientation());
    }

    @Test
    void ignoresBlankLinesAndWhitespaceAndCase() {
        Board board = BoardParser.parse(List.of("", "  2 6 ", "", "A A1 2 h hero_a", "B e2 2 H Hero_B", ""));
        assertEquals(2, board.vehicles().size());
    }

    @Test
    void rejectsEmptyInput() {
        assertThrows(IllegalArgumentException.class, () -> BoardParser.parse(List.of()));
        assertThrows(IllegalArgumentException.class, () -> BoardParser.parse(List.of("  ", "")));
    }

    @Test
    void rejectsBadSizeLine() {
        assertThrows(IllegalArgumentException.class, () -> BoardParser.parse(List.of("6")));
        assertThrows(IllegalArgumentException.class, () -> BoardParser.parse(List.of("x y")));
    }

    @Test
    void rejectsBadVehicleLine() {
        List<String> head = List.of("2 6", "A a1 2 H HERO_A", "B e2 2 H HERO_B");
        for (String bad : List.of("C c1 2 V", "CC c1 2 V NEUTRAL", "C c1 two V NEUTRAL",
                "C c1 2 X NEUTRAL", "C c1 2 V ROBOT", "C zz 2 V NEUTRAL")) {
            List<String> lines = new java.util.ArrayList<>(head);
            lines.add(bad);
            assertThrows(IllegalArgumentException.class, () -> BoardParser.parse(lines), bad);
        }
    }

    @Test
    void rejectsMissingHero() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardParser.parse(List.of("2 6", "A a1 2 H HERO_A")));
    }

    @Test
    void rejectsOverlappingVehicles() {
        assertThrows(IllegalArgumentException.class, () -> BoardParser.parse(
                List.of("2 6", "A a1 2 H HERO_A", "B e2 2 H HERO_B", "C a1 2 V NEUTRAL")));
    }

    @Test
    void parsesFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("level.txt");
        Files.write(file, List.of("2 6", "A a1 2 H HERO_A", "B e2 2 H HERO_B"));
        assertEquals(2, BoardParser.parseFile(file).vehicles().size());
    }

    @Test
    void missingFileThrowsIoException(@TempDir Path dir) {
        assertThrows(IOException.class, () -> BoardParser.parseFile(dir.resolve("none.txt")));
    }
}
