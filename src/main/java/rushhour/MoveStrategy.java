package rushhour;

import java.util.Optional;

/** Strategy that chooses the machine's move. */
@FunctionalInterface
public interface MoveStrategy {

    /** Chooses a legal move for the role, or empty if there is none. */
    Optional<Move> choose(Board board, Role role);
}
