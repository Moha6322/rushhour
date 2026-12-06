package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EnumTest {

    @Test
    void orientationFromSymbol() {
        assertEquals(Orientation.HORIZONTAL, Orientation.fromSymbol('h'));
        assertEquals(Orientation.VERTICAL, Orientation.fromSymbol('V'));
        assertEquals('H', Orientation.HORIZONTAL.symbol());
    }

    @Test
    void orientationRejectsUnknownSymbol() {
        assertThrows(IllegalArgumentException.class, () -> Orientation.fromSymbol('x'));
    }

    @Test
    void roleExitDirections() {
        assertEquals(1, Role.HERO_A.exitDirection());
        assertEquals(-1, Role.HERO_B.exitDirection());
        assertEquals(0, Role.NEUTRAL.exitDirection());
    }

    @Test
    void roleHeroFlag() {
        assertTrue(Role.HERO_A.isHero());
        assertTrue(Role.HERO_B.isHero());
        assertFalse(Role.NEUTRAL.isHero());
    }
}
