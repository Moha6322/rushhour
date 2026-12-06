package rushhour;

/** Role of a vehicle: a player's hero car or a neutral obstacle. */
public enum Role {
    HERO_A(1),
    HERO_B(-1),
    NEUTRAL(0);

    private final int exitDirection;

    Role(int exitDirection) {
        this.exitDirection = exitDirection;
    }

    /** Returns +1 for the right edge, -1 for the left edge, 0 if the role has no exit. */
    public int exitDirection() {
        return exitDirection;
    }

    /** Tells whether this role is one of the two hero cars. */
    public boolean isHero() {
        return this != NEUTRAL;
    }
}
