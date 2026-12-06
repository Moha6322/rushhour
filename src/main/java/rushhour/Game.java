package rushhour;

import java.util.Optional;
import java.util.logging.Logger;

/** One game between the human (HERO_A, moves first) and the machine (HERO_B). */
public class Game {
    private static final Logger LOG = Logger.getLogger(Game.class.getName());

    private final MoveStrategy strategy;
    private Board board;
    private Role turn = Role.HERO_A;

    /** Starts a game on a board that has both hero cars and no winner. */
    public Game(Board board, MoveStrategy strategy) {
        if (!board.hasBothHeroes() || board.winner() != null) {
            throw new IllegalArgumentException("Board is not playable");
        }
        this.board = board;
        this.strategy = strategy;
        LOG.info("Game started on " + board.rows() + "x" + board.cols() + " board");
    }

    /** Returns the current board. */
    public Board board() {
        return board;
    }

    /** Returns whose turn it is. */
    public Role turn() {
        return turn;
    }

    /** Tells whether someone has won. */
    public boolean isOver() {
        return board.winner() != null;
    }

    /** Returns the winner, or null while the game runs. */
    public Role winner() {
        return board.winner();
    }

    /** Plays the human's move; throws if it is illegal or not the human's turn. */
    public void humanMove(Move move) {
        requireTurn(Role.HERO_A);
        board = board.apply(move, Role.HERO_A);
        LOG.info("Human moved " + move);
        finishTurn(Role.HERO_B);
    }

    /** Lets the machine move; returns the move, or empty if the machine had to pass. */
    public Optional<Move> machineMove() {
        requireTurn(Role.HERO_B);
        Optional<Move> chosen = strategy.choose(board, Role.HERO_B);
        if (chosen.isPresent()) {
            board = board.apply(chosen.get(), Role.HERO_B);
            LOG.info("Machine moved " + chosen.get());
        } else {
            LOG.info("Machine has no moves and passes");
        }
        finishTurn(Role.HERO_A);
        return chosen;
    }

    private void requireTurn(Role expected) {
        if (isOver()) {
            throw new IllegalStateException("Game is over");
        }
        if (turn != expected) {
            throw new IllegalStateException("It is not the turn of " + expected);
        }
    }

    private void finishTurn(Role next) {
        if (board.winner() != null) {
            LOG.info("Game over, winner: " + board.winner());
        } else {
            turn = next;
        }
    }
}
