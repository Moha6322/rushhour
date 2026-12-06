package rushhour;

/** Zero-based cell coordinate on the board. */
public record Position(int row, int col) {

    /** Parses text like a1 or c10 (column letter, then one-based row number). */
    public static Position parse(String text) {
        if (text == null || text.length() < 2) {
            throw new IllegalArgumentException("Bad position: " + text);
        }
        char letter = Character.toLowerCase(text.charAt(0));
        if (letter < 'a' || letter > 'z') {
            throw new IllegalArgumentException("Bad position: " + text);
        }
        int number;
        try {
            number = Integer.parseInt(text.substring(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bad position: " + text);
        }
        if (number < 1) {
            throw new IllegalArgumentException("Bad position: " + text);
        }
        return new Position(number - 1, letter - 'a');
    }

    /** Returns the text form such as a1. */
    @Override
    public String toString() {
        return "" + (char) ('a' + col) + (row + 1);
    }
}
