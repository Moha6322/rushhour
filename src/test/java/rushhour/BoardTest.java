package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BoardTest {

    @Test
    void rejectsNonPositiveSize() {
        assertThrows(IllegalArgumentException.class, () -> new Board(0, 5, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Board(5, 0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Board(-1, 5, List.of()));
    }

    @Test
    void rejectsVehicleOutsideBoard() {
        assertThrows(IllegalArgumentException.class,
                () -> new Board(2, 3, List.of(TestBoards.neutralH('C', "c1", 2))));
        assertThrows(IllegalArgumentException.class,
                () -> new Board(2, 3, List.of(TestBoards.neutralV('C', "a2", 2))));
    }

    @Test
    void rejectsOverlap() {
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 3,
                List.of(TestBoards.neutralH('C', "a1", 2), TestBoards.neutralV('D', "b1", 2))));
    }

    @Test
    void rejectsDuplicateId() {
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 3,
                List.of(TestBoards.neutralH('C', "a1", 2), TestBoards.neutralH('C', "a3", 2))));
    }

    @Test
    void rejectsTwoHeroesOfSameKind() {
        Vehicle second = TestBoards.car('Z', "a3", 2, Orientation.HORIZONTAL, Role.HERO_A);
        assertThrows(IllegalArgumentException.class,
                () -> new Board(3, 3, List.of(TestBoards.heroA("a1"), second)));
    }

    @Test
    void acceptsBoardWithoutHeroes() {
        Board board = new Board(3, 3, List.of(TestBoards.neutralH('C', "a1", 2)));
        assertFalse(board.hasBothHeroes());
    }

    @Test
    void hasBothHeroes() {
        Board board = new Board(2, 6, List.of(TestBoards.heroA("a1"), TestBoards.heroB("e2")));
        assertTrue(board.hasBothHeroes());
        assertNull(board.winner());
    }

    @Test
    void lookupVehicle() {
        Board board = new Board(2, 6, List.of(TestBoards.heroA("a1")));
        assertTrue(board.vehicle('A').isPresent());
        assertFalse(board.vehicle('Q').isPresent());
        assertEquals(1, board.vehicles().size());
    }

    @Test
    void insideChecksBounds() {
        Board board = new Board(2, 3, List.of());
        assertTrue(board.inside(new Position(1, 2)));
        assertFalse(board.inside(new Position(2, 0)));
        assertFalse(board.inside(new Position(0, 3)));
        assertFalse(board.inside(new Position(-1, 0)));
        assertFalse(board.inside(new Position(0, -1)));
    }

    @Test
    void freeHorizontalVehicleSlidesBothWays() {
        Board board = new Board(1, 6, List.of(TestBoards.neutralH('C', "c1", 2)));
        List<Move> moves = board.legalMoves(Role.HERO_A);
        assertEquals(4, moves.size());
        assertTrue(moves.containsAll(List.of(new Move('C', -1), new Move('C', -2),
                new Move('C', 1), new Move('C', 2))));
    }

    @Test
    void freeVerticalVehicleSlidesBothWays() {
        Board board = new Board(5, 1, List.of(TestBoards.neutralV('C', "a2", 2)));
        List<Move> moves = board.legalMoves(Role.HERO_A);
        assertEquals(3, moves.size());
        assertTrue(moves.containsAll(List.of(new Move('C', -1), new Move('C', 1), new Move('C', 2))));
    }

    @Test
    void vehicleCannotJumpOverAnother() {
        Board board = new Board(1, 6, List.of(
                TestBoards.neutralH('C', "a1", 2), TestBoards.neutralH('D', "d1", 2)));
        List<Move> forC = board.legalMoves(Role.HERO_A).stream().filter(m -> m.vehicleId() == 'C').toList();
        assertEquals(List.of(new Move('C', 1)), forC);
    }

    @Test
    void blockedVehicleHasNoMoves() {
        Board board = new Board(1, 4, List.of(
                TestBoards.neutralH('C', "a1", 2), TestBoards.neutralH('D', "c1", 2)));
        assertTrue(board.legalMoves(Role.HERO_A).isEmpty());
    }

    @Test
    void neutralVehicleCannotLeaveBoard() {
        Board board = new Board(1, 4, List.of(TestBoards.neutralH('C', "c1", 2)));
        assertFalse(board.isLegal(new Move('C', 2), Role.HERO_A));
        assertFalse(board.isLegal(new Move('C', 4), Role.HERO_A));
        assertFalse(board.isLegal(new Move('C', -4), Role.HERO_B));
    }

    @Test
    void heroAHasExitMoveToTheRight() {
        Board board = new Board(1, 5, List.of(TestBoards.heroA("a1")));
        List<Move> moves = board.legalMoves(Role.HERO_A);
        assertEquals(4, moves.size());
        assertTrue(moves.contains(new Move('A', 5)));
    }

    @Test
    void heroAHasNoExitToTheLeft() {
        Board board = new Board(1, 5, List.of(TestBoards.heroA("a1")));
        assertFalse(board.isLegal(new Move('A', -2), Role.HERO_A));
    }

    @Test
    void heroBHasExitMoveToTheLeft() {
        Board board = new Board(1, 5, List.of(TestBoards.heroB("d1")));
        List<Move> moves = board.legalMoves(Role.HERO_B);
        assertEquals(4, moves.size());
        assertTrue(moves.contains(new Move('B', -5)));
    }

    @Test
    void heroBHasNoExitToTheRight() {
        Board board = new Board(1, 5, List.of(TestBoards.heroB("d1")));
        assertFalse(board.isLegal(new Move('B', 2), Role.HERO_B));
    }

    @Test
    void opponentCannotPushHeroOut() {
        Board board = new Board(1, 5, List.of(TestBoards.heroA("a1")));
        List<Move> moves = board.legalMoves(Role.HERO_B);
        assertEquals(3, moves.size());
        assertFalse(moves.contains(new Move('A', 5)));
    }

    @Test
    void exitBlockedByVehicleInPath() {
        Board board = new Board(1, 6, List.of(TestBoards.heroA("a1"), TestBoards.neutralH('C', "e1", 2)));
        List<Move> moves = board.legalMoves(Role.HERO_A).stream().filter(m -> m.vehicleId() == 'A').toList();
        assertEquals(List.of(new Move('A', 1), new Move('A', 2)), moves);
    }

    @Test
    void ownerMayMoveOpponentHero() {
        Board board = new Board(2, 6, List.of(TestBoards.heroA("a1"), TestBoards.heroB("e2")));
        assertTrue(board.isLegal(new Move('B', -1), Role.HERO_A));
    }

    @Test
    void applyMovesVehicleAndKeepsOriginalBoard() {
        Board board = new Board(1, 6, List.of(TestBoards.neutralH('C', "a1", 2)));
        Board next = board.apply(new Move('C', 3), Role.HERO_A);
        assertEquals(new Position(0, 3), next.vehicle('C').orElseThrow().origin());
        assertEquals(new Position(0, 0), board.vehicle('C').orElseThrow().origin());
        assertNull(next.winner());
    }

    @Test
    void applyNegativeMoveOnVerticalVehicle() {
        Board board = new Board(4, 1, List.of(TestBoards.neutralV('C', "a3", 2)));
        Board next = board.apply(new Move('C', -2), Role.HERO_B);
        assertEquals(new Position(0, 0), next.vehicle('C').orElseThrow().origin());
    }

    @Test
    void applyIllegalMoveThrows() {
        Board board = new Board(1, 4, List.of(TestBoards.neutralH('C', "a1", 2)));
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('C', 3), Role.HERO_A));
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('Q', 1), Role.HERO_A));
    }

    @Test
    void heroAExitWinsAndRemovesCar() {
        Board board = new Board(2, 6, List.of(TestBoards.heroA("a1"), TestBoards.heroB("e2")));
        Board next = board.apply(new Move('A', 6), Role.HERO_A);
        assertEquals(Role.HERO_A, next.winner());
        assertFalse(next.vehicle('A').isPresent());
        assertTrue(next.vehicle('B').isPresent());
    }

    @Test
    void heroBExitWins() {
        Board board = new Board(2, 6, List.of(TestBoards.heroA("a1"), TestBoards.heroB("e2")));
        Board next = board.apply(new Move('B', -6), Role.HERO_B);
        assertEquals(Role.HERO_B, next.winner());
    }

    @Test
    void noMovesAfterWin() {
        Board board = new Board(2, 6, List.of(TestBoards.heroA("a1"), TestBoards.heroB("e2")));
        Board won = board.apply(new Move('A', 6), Role.HERO_A);
        assertTrue(won.legalMoves(Role.HERO_A).isEmpty());
        assertTrue(won.legalMoves(Role.HERO_B).isEmpty());
    }

    @Test
    void movingHeroToEdgeWithoutExitDoesNotWin() {
        Board board = new Board(1, 5, List.of(TestBoards.heroA("a1")));
        Board next = board.apply(new Move('A', 3), Role.HERO_A);
        assertNull(next.winner());
        assertEquals(new Position(0, 3), next.vehicle('A').orElseThrow().origin());
    }

    @Test
    void everyLegalMoveCanBeApplied() {
        Board board = DefaultBoards.standard();
        for (Move m : board.legalMoves(Role.HERO_A)) {
            Board next = board.apply(m, Role.HERO_A);
            assertEquals(board.vehicles().size(), next.vehicles().size());
        }
    }

    @Test
    void legalMovesOfStandardBoardAreUnique() {
        List<Move> moves = DefaultBoards.standard().legalMoves(Role.HERO_B);
        assertEquals(moves.size(), moves.stream().distinct().count());
    }

    @Test
    void renderShowsVehiclesAndHeaders() {
        Board board = new Board(2, 3, List.of(TestBoards.neutralH('C', "a1", 2)));
        String[] lines = board.render().split("\n");
        assertEquals("    a b c ", lines[0]);
        assertEquals(" 1  C C . ", lines[1]);
        assertEquals(" 2  . . . ", lines[2]);
    }

    @Test
    void equalsAndHashCode() {
        Board a = new Board(2, 3, List.of(TestBoards.neutralH('C', "a1", 2)));
        Board b = new Board(2, 3, List.of(TestBoards.neutralH('C', "a1", 2)));
        Board c = new Board(2, 3, List.of(TestBoards.neutralH('C', "b1", 2)));
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertFalse(a.equals(c));
        assertFalse(a.equals("x"));
    }
}
