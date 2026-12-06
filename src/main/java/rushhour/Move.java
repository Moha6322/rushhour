package rushhour;

/** A slide of one vehicle; positive delta is right or down, negative is left or up. */
public record Move(char vehicleId, int delta) {

    /** Creates a move and rejects a zero slide. */
    public Move {
        if (delta == 0) {
            throw new IllegalArgumentException("A move must slide at least one cell");
        }
    }

    /** Returns the text form such as C 2. */
    @Override
    public String toString() {
        return vehicleId + " " + delta;
    }
}
