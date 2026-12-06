package rushhour;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/** Picks uniformly among all legal moves; every move leads to a different state. */
public class RandomMoveStrategy implements MoveStrategy {
    private final Random random;

    /** Creates a strategy with a fresh random source. */
    public RandomMoveStrategy() {
        this(new Random());
    }

    /** Creates a strategy with the given random source, useful for tests. */
    public RandomMoveStrategy(Random random) {
        this.random = random;
    }

    /** Returns a uniformly random legal move, or empty if none exists. */
    @Override
    public Optional<Move> choose(Board board, Role role) {
        List<Move> moves = board.legalMoves(role);
        if (moves.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(moves.get(random.nextInt(moves.size())));
    }
}
