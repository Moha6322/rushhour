package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void parsesFirstCell() {
        assertEquals(new Position(0, 0), Position.parse("a1"));
    }

    @Test
    void parsesTwoDigitRowAndUpperCase() {
        assertEquals(new Position(9, 2), Position.parse("C10"));
    }

    @Test
    void toStringRoundTrips() {
        assertEquals("l6", new Position(5, 11).toString());
        assertEquals(new Position(5, 11), Position.parse("l6"));
    }

    @Test
    void rejectsBadText() {
        assertThrows(IllegalArgumentException.class, () -> Position.parse(null));
        assertThrows(IllegalArgumentException.class, () -> Position.parse("a"));
        assertThrows(IllegalArgumentException.class, () -> Position.parse("1a"));
        assertThrows(IllegalArgumentException.class, () -> Position.parse("a0"));
        assertThrows(IllegalArgumentException.class, () -> Position.parse("ax"));
    }
}
