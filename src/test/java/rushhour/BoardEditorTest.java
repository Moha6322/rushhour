package rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BoardEditorTest {

    @Test
    void startsEmpty() {
        assertEquals(0, new BoardEditor(3, 4).snapshot().vehicles().size());
    }

    @Test
    void rejectsBadSize() {
        assertThrows(IllegalArgumentException.class, () -> new BoardEditor(0, 4));
    }

    @Test
    void addsAndRemovesVehicle() {
        BoardEditor editor = new BoardEditor(3, 4);
        editor.add(TestBoards.neutralH('C', "a1", 2));
        assertEquals(1, editor.snapshot().vehicles().size());
        editor.remove('C');
        assertEquals(0, editor.snapshot().vehicles().size());
    }

    @Test
    void rejectedAddLeavesEditorUnchanged() {
        BoardEditor editor = new BoardEditor(3, 4);
        editor.add(TestBoards.neutralH('C', "a1", 2));
        assertThrows(IllegalArgumentException.class, () -> editor.add(TestBoards.neutralV('D', "b1", 2)));
        assertThrows(IllegalArgumentException.class, () -> editor.add(TestBoards.neutralH('E', "d1", 2)));
        assertThrows(IllegalArgumentException.class, () -> editor.add(TestBoards.neutralH('C', "a3", 2)));
        assertEquals(1, editor.snapshot().vehicles().size());
    }

    @Test
    void removeUnknownVehicleThrows() {
        assertThrows(IllegalArgumentException.class, () -> new BoardEditor(3, 4).remove('Z'));
    }

    @Test
    void buildNeedsBothHeroes() {
        BoardEditor editor = new BoardEditor(3, 6);
        assertThrows(IllegalArgumentException.class, editor::build);
        editor.add(TestBoards.heroA("a1"));
        assertThrows(IllegalArgumentException.class, editor::build);
        editor.add(TestBoards.heroB("e3"));
        assertEquals(2, editor.build().vehicles().size());
    }

    @Test
    void secondHeroOfSameKindRejected() {
        BoardEditor editor = new BoardEditor(3, 6);
        editor.add(TestBoards.heroA("a1"));
        Vehicle other = TestBoards.car('Z', "a3", 2, Orientation.HORIZONTAL, Role.HERO_A);
        assertThrows(IllegalArgumentException.class, () -> editor.add(other));
    }

    @Test
    void startsFromExistingBoard() {
        Board board = DefaultBoards.standard();
        BoardEditor editor = new BoardEditor(board);
        assertEquals(board, editor.build());
        editor.remove('H');
        assertEquals(7, editor.build().vehicles().size());
        assertEquals(8, board.vehicles().size());
    }
}
