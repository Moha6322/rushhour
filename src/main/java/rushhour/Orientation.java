package rushhour;

/** Axis along which a vehicle slides. */
public enum Orientation {
    HORIZONTAL('H'),
    VERTICAL('V');

    private final char symbol;

    Orientation(char symbol) {
        this.symbol = symbol;
    }

    /** Returns the one-letter symbol used in files and commands. */
    public char symbol() {
        return symbol;
    }

    /** Converts H or V (any case) to an orientation, or throws IllegalArgumentException. */
    public static Orientation fromSymbol(char symbol) {
        char upper = Character.toUpperCase(symbol);
        for (Orientation o : values()) {
            if (o.symbol == upper) {
                return o;
            }
        }
        throw new IllegalArgumentException("Orientation must be H or V: " + symbol);
    }
}
