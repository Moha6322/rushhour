package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BoardRepositoryTest {
    private BoardRepository repository;

    @BeforeEach
    void open() throws SQLException {
        repository = new BoardRepository("jdbc:sqlite::memory:");
    }

    @AfterEach
    void close() throws SQLException {
        repository.close();
    }

    @Test
    void saveAndLoadRoundTrip() throws SQLException {
        Board board = DefaultBoards.standard();
        repository.save("default", board);
        assertEquals(board, repository.load("default").orElseThrow());
    }

    @Test
    void loadMissingBoardIsEmpty() throws SQLException {
        assertFalse(repository.load("none").isPresent());
    }

    @Test
    void saveReplacesBoardWithSameName() throws SQLException {
        repository.save("x", DefaultBoards.standard());
        Board small = new Board(2, 6, List.of(TestBoards.heroA("a1"), TestBoards.heroB("e2")));
        repository.save("x", small);
        assertEquals(small, repository.load("x").orElseThrow());
        assertEquals(List.of("x"), repository.names());
    }

    @Test
    void namesAreSorted() throws SQLException {
        Board small = new Board(2, 6, List.of(TestBoards.heroA("a1"), TestBoards.heroB("e2")));
        repository.save("b", small);
        repository.save("a", small);
        assertEquals(List.of("a", "b"), repository.names());
    }

    @Test
    void emptyRepositoryHasNoNames() throws SQLException {
        assertEquals(List.of(), repository.names());
    }

    @Test
    void boardsDoNotMixVehicles() throws SQLException {
        Board one = new Board(2, 6, List.of(TestBoards.heroA("a1")));
        Board two = new Board(3, 5, List.of(TestBoards.heroB("d3"), TestBoards.neutralV('C', "a1", 2)));
        repository.save("one", one);
        repository.save("two", two);
        assertEquals(one, repository.load("one").orElseThrow());
        assertEquals(two, repository.load("two").orElseThrow());
    }

    @Test
    void blankNameRejected() {
        Board board = DefaultBoards.standard();
        assertThrows(IllegalArgumentException.class, () -> repository.save(" ", board));
        assertThrows(IllegalArgumentException.class, () -> repository.save(null, board));
    }
}
