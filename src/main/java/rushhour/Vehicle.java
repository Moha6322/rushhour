package rushhour;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Immutable vehicle with a fixed orientation and length. */
public record Vehicle(char id, Position origin, int length, Orientation orientation, Role role) {

    /** Validates the vehicle; hero cars must be horizontal. */
    public Vehicle {
        Objects.requireNonNull(origin);
        Objects.requireNonNull(orientation);
        Objects.requireNonNull(role);
        if (length < 2) {
            throw new IllegalArgumentException("Vehicle length must be at least 2");
        }
        if (id == '.' || Character.isWhitespace(id)) {
            throw new IllegalArgumentException("Illegal vehicle id");
        }
        if (role.isHero() && orientation != Orientation.HORIZONTAL) {
            throw new IllegalArgumentException("Hero cars must be horizontal");
        }
    }

    /** Returns every cell covered by the vehicle. */
    public List<Position> cells() {
        List<Position> cells = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            cells.add(orientation == Orientation.HORIZONTAL
                    ? new Position(origin.row(), origin.col() + i)
                    : new Position(origin.row() + i, origin.col()));
        }
        return cells;
    }

    /** Returns a copy slid by delta cells along its axis. */
    public Vehicle shifted(int delta) {
        Position next = orientation == Orientation.HORIZONTAL
                ? new Position(origin.row(), origin.col() + delta)
                : new Position(origin.row() + delta, origin.col());
        return new Vehicle(id, next, length, orientation, role);
    }

    /** Returns the cell that is the given number of steps beyond the front (direction 1) or back (direction -1). */
    public Position leading(int direction, int steps) {
        int offset = direction > 0 ? length - 1 + steps : -steps;
        return orientation == Orientation.HORIZONTAL
                ? new Position(origin.row(), origin.col() + offset)
                : new Position(origin.row() + offset, origin.col());
    }
}
