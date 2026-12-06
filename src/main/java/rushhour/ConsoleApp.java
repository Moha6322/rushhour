package rushhour;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Scanner;

/** Command line interface for playing and editing boards. */
public class ConsoleApp {
    private final Scanner in;
    private final PrintStream out;
    private final BoardRepository repository;

    /** Creates the interface on the given streams and repository. */
    public ConsoleApp(InputStream input, PrintStream out, BoardRepository repository) {
        this.in = new Scanner(input);
        this.out = out;
        this.repository = repository;
    }

    /** Runs the main menu until the user quits. */
    public void run() {
        while (true) {
            out.println("1) Play default board  2) Play board from file  3) Play board from database");
            out.println("4) Edit board  5) List saved boards  6) Quit");
            String choice = read();
            if (choice == null) {
                return;
            }
            switch (choice.trim()) {
                case "1" -> play(DefaultBoards.standard());
                case "2" -> playFromFile();
                case "3" -> playFromDatabase();
                case "4" -> edit();
                case "5" -> listSaved();
                case "6" -> {
                    return;
                }
                default -> out.println("Unknown option");
            }
        }
    }

    private String read() {
        return in.hasNextLine() ? in.nextLine() : null;
    }

    private String ask(String question) {
        out.print(question + " ");
        return read();
    }

    private void playFromFile() {
        String path = ask("File path:");
        if (path == null) {
            return;
        }
        try {
            play(BoardParser.parseFile(Path.of(path.trim())));
        } catch (IOException | IllegalArgumentException e) {
            out.println("Cannot load file: " + e.getMessage());
        }
    }

    private void playFromDatabase() {
        String name = ask("Board name:");
        if (name == null) {
            return;
        }
        try {
            Optional<Board> board = repository.load(name.trim());
            if (board.isPresent()) {
                play(board.get());
            } else {
                out.println("No such board");
            }
        } catch (SQLException | IllegalArgumentException e) {
            out.println("Cannot load board: " + e.getMessage());
        }
    }

    private void listSaved() {
        try {
            out.println(repository.names());
        } catch (SQLException e) {
            out.println("Database error: " + e.getMessage());
        }
    }

    private void play(Board board) {
        Game game = new Game(board, new RandomMoveStrategy());
        out.println("Commands: move <id> <delta>, moves, quit (positive delta = right/down)");
        while (!game.isOver()) {
            out.println(game.board().render());
            out.print("> ");
            String line = read();
            if (line == null || line.trim().equals("quit")) {
                return;
            }
            String[] t = line.trim().split("\\s+");
            try {
                if (t[0].equals("moves")) {
                    out.println(game.board().legalMoves(Role.HERO_A));
                } else if (t[0].equals("move") && t.length == 3 && t[1].length() == 1) {
                    game.humanMove(new Move(t[1].charAt(0), Integer.parseInt(t[2])));
                    if (!game.isOver()) {
                        out.println(game.machineMove().map(m -> "Machine moved " + m).orElse("Machine passes"));
                    }
                } else {
                    out.println("Unknown command");
                }
            } catch (IllegalArgumentException e) {
                out.println("Invalid: " + e.getMessage());
            }
        }
        out.println(game.board().render());
        out.println(game.winner() == Role.HERO_A ? "You win!" : "The machine wins!");
    }

    private void edit() {
        BoardEditor editor = createEditor();
        if (editor == null) {
            return;
        }
        out.println("Commands: add <id> <pos> <len> <H|V> <role>, remove <id>, show, save <name>, play, back");
        while (true) {
            out.print("edit> ");
            String line = read();
            if (line == null) {
                return;
            }
            String[] t = line.trim().split("\\s+");
            try {
                switch (t[0]) {
                    case "add" -> editor.add(BoardParser.parseVehicle(java.util.Arrays.copyOfRange(t, 1, t.length)));
                    case "remove" -> editor.remove(t[1].charAt(0));
                    case "show" -> out.println(editor.snapshot().render());
                    case "save" -> {
                        repository.save(t[1], editor.build());
                        out.println("Saved");
                    }
                    case "play" -> play(editor.build());
                    case "back" -> {
                        return;
                    }
                    default -> out.println("Unknown command");
                }
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException | SQLException e) {
                out.println("Invalid: " + e.getMessage());
            }
        }
    }

    private BoardEditor createEditor() {
        String answer = ask("Start from the default board? (y/n)");
        if (answer == null) {
            return null;
        }
        if (answer.trim().equalsIgnoreCase("y")) {
            return new BoardEditor(DefaultBoards.standard());
        }
        String size = ask("Size as: rows cols");
        if (size == null) {
            return null;
        }
        try {
            String[] t = size.trim().split("\\s+");
            return new BoardEditor(Integer.parseInt(t[0]), Integer.parseInt(t[1]));
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            out.println("Invalid size");
            return null;
        }
    }
}
