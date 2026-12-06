package rushhour;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Builder that edits a board vehicle by vehicle and checks every change. */
public class BoardEditor {
    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles = new LinkedHashMap<>();

    /** Starts an empty board of the given size. */
    public BoardEditor(int rows, int cols) {
        this(new Board(rows, cols, List.of()));
    }

    /** Starts from an existing board. */
    public BoardEditor(Board board) {
        this.rows = board.rows();
        this.cols = board.cols();
        for (Vehicle v : board.vehicles()) {
            vehicles.put(v.id(), v);
        }
    }

    /** Adds a vehicle; throws IllegalArgumentException if it is outside, overlapping or a duplicate. */
    public void add(Vehicle vehicle) {
        List<Vehicle> candidate = new ArrayList<>(vehicles.values());
        candidate.add(vehicle);
        new Board(rows, cols, candidate);
        vehicles.put(vehicle.id(), vehicle);
    }

    /** Removes a vehicle by id; throws IllegalArgumentException if it does not exist. */
    public void remove(char id) {
        if (vehicles.remove(id) == null) {
            throw new IllegalArgumentException("No vehicle " + id);
        }
    }

    /** Returns the board as edited so far, possibly without hero cars. */
    public Board snapshot() {
        return new Board(rows, cols, vehicles.values());
    }

    /** Returns a playable board; throws IllegalArgumentException if a hero car is missing. */
    public Board build() {
        Board board = snapshot();
        if (!board.hasBothHeroes()) {
            throw new IllegalArgumentException("Board needs one HERO_A and one HERO_B");
        }
        return board;
    }
}
