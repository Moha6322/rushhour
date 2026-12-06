package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RandomMoveStrategyTest {

    @Test
    void alwaysChoosesLegalMove() {
        Board board = DefaultBoards.standard();
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(1));
        List<Move> legal = board.legalMoves(Role.HERO_B);
        for (int i = 0; i < 200; i++) {
            assertTrue(legal.contains(strategy.choose(board, Role.HERO_B).orElseThrow()));
        }
    }

    @Test
    void eventuallyChoosesEveryMove() {
        Board board = new Board(1, 5, List.of(TestBoards.neutralH('C', "b1", 2)));
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(7));
        Set<Move> seen = new HashSet<>();
        for (int i = 0; i < 500; i++) {
            seen.add(strategy.choose(board, Role.HERO_B).orElseThrow());
        }
        assertEquals(new HashSet<>(board.legalMoves(Role.HERO_B)), seen);
    }

    @Test
    void distributionIsRoughlyUniform() {
        Board board = new Board(1, 4, List.of(TestBoards.neutralH('C', "b1", 2)));
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(3));
        int left = 0;
        int right = 0;
        for (int i = 0; i < 2000; i++) {
            Move m = strategy.choose(board, Role.HERO_B).orElseThrow();
            if (m.delta() < 0) {
                left++;
            } else {
                right++;
            }
        }
        assertEquals(2, board.legalMoves(Role.HERO_B).size());
        assertTrue(left > 800 && right > 800);
    }

    @Test
    void returnsEmptyWhenNoMoves() {
        Board board = new Board(1, 4, List.of(TestBoards.heroA("a1"), TestBoards.heroB("c1")));
        assertEquals(Optional.empty(), new RandomMoveStrategy().choose(board, Role.HERO_B));
    }

    @Test
    void canChooseExitMove() {
        Board board = new Board(1, 4, List.of(TestBoards.heroB("c1")));
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(5));
        boolean exited = false;
        for (int i = 0; i < 200; i++) {
            if (strategy.choose(board, Role.HERO_B).orElseThrow().delta() == -4) {
                exited = true;
            }
        }
        assertTrue(exited);
    }
}
