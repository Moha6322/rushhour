package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class MoveTest {

    @Test
    void zeroDeltaRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Move('A', 0));
    }

    @Test
    void equalMovesAreEqual() {
        assertEquals(new Move('A', 2), new Move('A', 2));
    }

    @Test
    void toStringShowsIdAndDelta() {
        assertEquals("C -2", new Move('C', -2).toString());
    }
}
