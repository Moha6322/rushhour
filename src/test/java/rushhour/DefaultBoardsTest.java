package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DefaultBoardsTest {

    @Test
    void standardBoardIsSixByTwelve() {
        Board board = DefaultBoards.standard();
        assertEquals(6, board.rows());
        assertEquals(12, board.cols());
    }

    @Test
    void standardBoardIsPlayable() {
        Board board = DefaultBoards.standard();
        assertTrue(board.hasBothHeroes());
        assertNull(board.winner());
        assertFalse(board.legalMoves(Role.HERO_A).isEmpty());
        assertFalse(board.legalMoves(Role.HERO_B).isEmpty());
    }

    @Test
    void standardBoardHasEightVehicles() {
        assertEquals(8, DefaultBoards.standard().vehicles().size());
    }
}
