package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleTest {

    @Test
    void horizontalCells() {
        Vehicle v = TestBoards.neutralH('C', "b2", 3);
        assertEquals(List.of(new Position(1, 1), new Position(1, 2), new Position(1, 3)), v.cells());
    }

    @Test
    void verticalCells() {
        Vehicle v = TestBoards.neutralV('C', "b2", 2);
        assertEquals(List.of(new Position(1, 1), new Position(2, 1)), v.cells());
    }

    @Test
    void shiftedHorizontal() {
        Vehicle v = TestBoards.neutralH('C', "b2", 2).shifted(3);
        assertEquals(new Position(1, 4), v.origin());
    }

    @Test
    void shiftedVerticalNegative() {
        Vehicle v = TestBoards.neutralV('C', "b4", 2).shifted(-2);
        assertEquals(new Position(1, 1), v.origin());
    }

    @Test
    void shiftedKeepsOtherProperties() {
        Vehicle v = TestBoards.neutralV('C', "b4", 3).shifted(1);
        assertEquals(3, v.length());
        assertEquals(Orientation.VERTICAL, v.orientation());
        assertEquals('C', v.id());
    }

    @Test
    void leadingHorizontal() {
        Vehicle v = TestBoards.neutralH('C', "c1", 2);
        assertEquals(new Position(0, 4), v.leading(1, 1));
        assertEquals(new Position(0, 1), v.leading(-1, 1));
        assertEquals(new Position(0, 5), v.leading(1, 2));
    }

    @Test
    void leadingVertical() {
        Vehicle v = TestBoards.neutralV('C', "a3", 3);
        assertEquals(new Position(5, 0), v.leading(1, 1));
        assertEquals(new Position(1, 0), v.leading(-1, 1));
    }

    @Test
    void rejectsShortVehicle() {
        assertThrows(IllegalArgumentException.class, () -> TestBoards.neutralH('C', "a1", 1));
    }

    @Test
    void rejectsBadId() {
        assertThrows(IllegalArgumentException.class, () -> TestBoards.neutralH('.', "a1", 2));
        assertThrows(IllegalArgumentException.class, () -> TestBoards.neutralH(' ', "a1", 2));
    }

    @Test
    void rejectsVerticalHero() {
        assertThrows(IllegalArgumentException.class,
                () -> TestBoards.car('A', "a1", 2, Orientation.VERTICAL, Role.HERO_A));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class,
                () -> new Vehicle('C', null, 2, Orientation.HORIZONTAL, Role.NEUTRAL));
    }
}
