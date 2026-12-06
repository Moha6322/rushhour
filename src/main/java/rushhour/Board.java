package rushhour;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Immutable game board holding all vehicles and the winner, if any. */
public final class Board {
    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles;
    private final Map<Position, Character> occupied;
    private final Role winner;

    /** Creates a board and validates bounds, overlaps, duplicate ids and hero counts. */
    public Board(int rows, int cols, Collection<Vehicle> vehicles) {
        this(rows, cols, vehicles, null);
    }

    private Board(int rows, int cols, Collection<Vehicle> list, Role winner) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Board size must be positive");
        }
        this.rows = rows;
        this.cols = cols;
        this.winner = winner;
        Map<Character, Vehicle> byId = new LinkedHashMap<>();
        Map<Position, Character> cells = new HashMap<>();
        for (Vehicle v : list) {
            if (byId.containsKey(v.id())) {
                throw new IllegalArgumentException("Duplicate vehicle id " + v.id());
            }
            for (Position p : v.cells()) {
                if (!inside(p)) {
                    throw new IllegalArgumentException("Vehicle " + v.id() + " is outside the board");
                }
                if (cells.put(p, v.id()) != null) {
                    throw new IllegalArgumentException("Vehicle " + v.id() + " overlaps another at " + p);
                }
            }
            byId.put(v.id(), v);
        }
        for (Role hero : new Role[] {Role.HERO_A, Role.HERO_B}) {
            if (byId.values().stream().filter(v -> v.role() == hero).count() > 1) {
                throw new IllegalArgumentException("More than one " + hero);
            }
        }
        this.vehicles = Collections.unmodifiableMap(byId);
        this.occupied = Collections.unmodifiableMap(cells);
    }

    /** Returns the number of rows. */
    public int rows() {
        return rows;
    }

    /** Returns the number of columns. */
    public int cols() {
        return cols;
    }

    /** Returns all vehicles in insertion order. */
    public Collection<Vehicle> vehicles() {
        return vehicles.values();
    }

    /** Finds a vehicle by id. */
    public Optional<Vehicle> vehicle(char id) {
        return Optional.ofNullable(vehicles.get(id));
    }

    /** Returns the winner, or null while the game is running. */
    public Role winner() {
        return winner;
    }

    /** Tells whether the board has both hero cars. */
    public boolean hasBothHeroes() {
        return vehicles.values().stream().anyMatch(v -> v.role() == Role.HERO_A)
                && vehicles.values().stream().anyMatch(v -> v.role() == Role.HERO_B);
    }

    /** Tells whether a position lies inside the grid. */
    public boolean inside(Position p) {
        return p.row() >= 0 && p.row() < rows && p.col() >= 0 && p.col() < cols;
    }

    /** Lists every move the given player may make, including exit moves of the player's own hero car. */
    public List<Move> legalMoves(Role player) {
        List<Move> moves = new ArrayList<>();
        if (winner != null) {
            return moves;
        }
        for (Vehicle v : vehicles.values()) {
            for (int direction : new int[] {-1, 1}) {
                int free = 0;
                boolean reachesEdge = false;
                while (true) {
                    Position next = v.leading(direction, free + 1);
                    if (!inside(next)) {
                        reachesEdge = true;
                        break;
                    }
                    if (occupied.containsKey(next)) {
                        break;
                    }
                    free++;
                }
                for (int step = 1; step <= free; step++) {
                    moves.add(new Move(v.id(), direction * step));
                }
                if (reachesEdge && v.role() == player && v.role().exitDirection() == direction) {
                    moves.add(new Move(v.id(), direction * (free + v.length())));
                }
            }
        }
        return moves;
    }

    /** Tells whether the move is legal for the player. */
    public boolean isLegal(Move move, Role player) {
        return legalMoves(player).contains(move);
    }

    /** Returns the board after the move; throws IllegalArgumentException if the move is illegal. */
    public Board apply(Move move, Role player) {
        if (!isLegal(move, player)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        Vehicle moved = vehicles.get(move.vehicleId()).shifted(move.delta());
        boolean exited = !moved.cells().stream().allMatch(this::inside);
        List<Vehicle> next = new ArrayList<>();
        Role newWinner = winner;
        for (Vehicle v : vehicles.values()) {
            if (v.id() != moved.id()) {
                next.add(v);
            } else if (exited) {
                newWinner = v.role();
            } else {
                next.add(moved);
            }
        }
        return new Board(rows, cols, next, newWinner);
    }

    /** Draws the board as text with column letters and row numbers. */
    public String render() {
        StringBuilder sb = new StringBuilder("    ");
        for (int c = 0; c < cols; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append('\n');
        for (int r = 0; r < rows; r++) {
            sb.append(String.format("%2d  ", r + 1));
            for (int c = 0; c < cols; c++) {
                Character id = occupied.get(new Position(r, c));
                sb.append(id == null ? '.' : id).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /** Compares size, vehicles and winner. */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Board b)) {
            return false;
        }
        return rows == b.rows && cols == b.cols && vehicles.equals(b.vehicles) && winner == b.winner;
    }

    /** Hash consistent with equals. */
    @Override
    public int hashCode() {
        return java.util.Objects.hash(rows, cols, vehicles, winner);
    }
}
