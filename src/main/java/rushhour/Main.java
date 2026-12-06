package rushhour;

/** Program entry point. */
public final class Main {

    private Main() {
    }

    /** Starts logging, opens the database and runs the console interface. */
    public static void main(String[] args) {
        try {
            GameLogging.init();
            try (BoardRepository repository = new BoardRepository("jdbc:sqlite:rushhour.db")) {
                new ConsoleApp(System.in, System.out, repository).run();
            }
        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
        }
    }
}
