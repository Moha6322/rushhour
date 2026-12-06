package rushhour;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class ConsoleAppTest {

    private String run(String input) throws SQLException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (BoardRepository repository = new BoardRepository("jdbc:sqlite::memory:")) {
            new ConsoleApp(new ByteArrayInputStream(input.getBytes()), new PrintStream(bytes), repository).run();
        }
        return bytes.toString();
    }

    @Test
    void quitEndsProgram() throws SQLException {
        assertTrue(run("6\n").contains("Play default board"));
    }

    @Test
    void endOfInputEndsProgram() throws SQLException {
        assertTrue(run("").contains("Play default board"));
    }

    @Test
    void unknownMenuOption() throws SQLException {
        assertTrue(run("9\n6\n").contains("Unknown option"));
    }

    @Test
    void playShowsBoardAndRejectsBadMove() throws SQLException {
        String out = run("1\nmove Z 1\nfoo\nmoves\nquit\n6\n");
        assertTrue(out.contains("a b c"));
        assertTrue(out.contains("Invalid"));
        assertTrue(out.contains("Unknown command"));
    }

    @Test
    void legalMoveTriggersMachineReply() throws SQLException {
        String out = run("1\nmove A 1\nquit\n6\n");
        assertTrue(out.contains("Machine moved"));
    }

    @Test
    void editSaveAndListAndLoad() throws SQLException {
        String out = run("4\nn\n2 6\nadd A a1 2 H HERO_A\nadd B e2 2 H HERO_B\nshow\nsave mine\nback\n5\n3\nmine\nquit\n6\n");
        assertTrue(out.contains("Saved"));
        assertTrue(out.contains("[mine]"));
    }

    @Test
    void editRejectsIncompleteBoardSave() throws SQLException {
        String out = run("4\nn\n2 6\nsave x\nback\n6\n");
        assertTrue(out.contains("Invalid"));
    }

    @Test
    void editRejectsBadSize() throws SQLException {
        assertTrue(run("4\nn\nabc\n6\n").contains("Invalid size"));
    }

    @Test
    void loadingUnknownBoardReportsIt() throws SQLException {
        assertTrue(run("3\nnothing\n6\n").contains("No such board"));
    }

    @Test
    void loadingMissingFileReportsIt() throws SQLException {
        assertTrue(run("2\n/no/such/file.txt\n6\n").contains("Cannot load file"));
    }
}
