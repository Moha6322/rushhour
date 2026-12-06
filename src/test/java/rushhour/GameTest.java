package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class GameTest {

    private Board small() {
        return new Board(2, 6, List.of(TestBoards.heroA("a1"), TestBoards.heroB("e2")));
    }

    @Test
    void humanMovesFirst() {
        Game game = new Game(small(), (b, r) -> Optional.empty());
        assertEquals(Role.HERO_A, game.turn());
        assertFalse(game.isOver());
        assertNull(game.winner());
    }

    @Test
    void rejectsBoardWithoutHeroes() {
        Board board = new Board(2, 6, List.of(TestBoards.heroA("a1")));
        assertThrows(IllegalArgumentException.class, () -> new Game(board, (b, r) -> Optional.empty()));
    }

    @Test
    void rejectsFinishedBoard() {
        Board won = small().apply(new Move('A', 6), Role.HERO_A);
        assertThrows(IllegalArgumentException.class, () -> new Game(won, (b, r) -> Optional.empty()));
    }

    @Test
    void turnsAlternate() {
        Game game = new Game(small(), (b, r) -> Optional.of(new Move('B', -1)));
        game.humanMove(new Move('A', 1));
        assertEquals(Role.HERO_B, game.turn());
        game.machineMove();
        assertEquals(Role.HERO_A, game.turn());
    }

    @Test
    void humanCannotMoveTwice() {
        Game game = new Game(small(), (b, r) -> Optional.empty());
        game.humanMove(new Move('A', 1));
        assertThrows(IllegalStateException.class, () -> game.humanMove(new Move('A', 1)));
    }

    @Test
    void machineCannotMoveFirst() {
        Game game = new Game(small(), (b, r) -> Optional.empty());
        assertThrows(IllegalStateException.class, game::machineMove);
    }

    @Test
    void illegalHumanMoveKeepsState() {
        Game game = new Game(small(), (b, r) -> Optional.empty());
        Board before = game.board();
        assertThrows(IllegalArgumentException.class, () -> game.humanMove(new Move('A', 20)));
        assertEquals(before, game.board());
        assertEquals(Role.HERO_A, game.turn());
    }

    @Test
    void humanCanMoveNeutralVehicle() {
        Board board = new Board(3, 6, List.of(TestBoards.heroA("a1"), TestBoards.heroB("e3"),
                TestBoards.neutralV('C', "c2", 2)));
        Game game = new Game(board, (b, r) -> Optional.empty());
        game.humanMove(new Move('C', -1));
        assertEquals(new Position(0, 2), game.board().vehicle('C').orElseThrow().origin());
    }

    @Test
    void humanCanMoveMachineHero() {
        Game game = new Game(small(), (b, r) -> Optional.empty());
        game.humanMove(new Move('B', -2));
        assertEquals(new Position(1, 2), game.board().vehicle('B').orElseThrow().origin());
    }

    @Test
    void humanWinsByExiting() {
        Game game = new Game(small(), (b, r) -> Optional.empty());
        game.humanMove(new Move('A', 6));
        assertTrue(game.isOver());
        assertEquals(Role.HERO_A, game.winner());
        assertThrows(IllegalStateException.class, game::machineMove);
    }

    @Test
    void machineWinsByExiting() {
        Game game = new Game(small(), (b, r) -> Optional.of(new Move('B', -6)));
        game.humanMove(new Move('A', 1));
        Optional<Move> played = game.machineMove();
        assertEquals(Optional.of(new Move('B', -6)), played);
        assertTrue(game.isOver());
        assertEquals(Role.HERO_B, game.winner());
        assertThrows(IllegalStateException.class, () -> game.humanMove(new Move('A', 1)));
    }

    @Test
    void machinePassesWhenStrategyHasNoMove() {
        Game game = new Game(small(), (b, r) -> Optional.empty());
        game.humanMove(new Move('A', 1));
        assertEquals(Optional.empty(), game.machineMove());
        assertEquals(Role.HERO_A, game.turn());
        assertFalse(game.isOver());
    }

    @Test
    void machineMoveChangesBoardThroughStrategy() {
        Game game = new Game(small(), (b, r) -> Optional.of(new Move('B', -2)));
        game.humanMove(new Move('A', 1));
        game.machineMove();
        assertEquals(new Position(1, 2), game.board().vehicle('B').orElseThrow().origin());
    }

    @Test
    void fullRandomGameTerminates() {
        Game game = new Game(DefaultBoards.standard(), new RandomMoveStrategy(new java.util.Random(11)));
        RandomMoveStrategy human = new RandomMoveStrategy(new java.util.Random(12));
        int turns = 0;
        while (!game.isOver() && turns < 500000) {
            Optional<Move> m = human.choose(game.board(), Role.HERO_A);
            game.humanMove(m.orElseThrow());
            if (!game.isOver()) {
                game.machineMove();
            }
            turns++;
        }
        assertTrue(game.isOver());
        assertTrue(game.winner() == Role.HERO_A || game.winner() == Role.HERO_B);
    }
}
