package rushhour;

import java.util.List;

/** Factory for the hardcoded default level. */
public final class DefaultBoards {

    private DefaultBoards() {
    }

    /** Returns the standard 6x12 level. */
    public static Board standard() {
        return BoardParser.parse(List.of(
                "6 12",
                "A a3 2 H HERO_A",
                "B k4 2 H HERO_B",
                "C d1 3 V NEUTRAL",
                "D g2 2 V NEUTRAL",
                "E i3 3 V NEUTRAL",
                "F f4 2 V NEUTRAL",
                "G c5 2 H NEUTRAL",
                "H h6 3 H NEUTRAL"));
    }
}
