package rushhour;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/** Repository that stores boards in a local relational database through JDBC. */
public class BoardRepository implements AutoCloseable {
    private static final Logger LOG = Logger.getLogger(BoardRepository.class.getName());

    private final Connection connection;

    /** Connects to the database url and creates the tables if needed. */
    public BoardRepository(String url) throws SQLException {
        connection = DriverManager.getConnection(url);
        try (Statement s = connection.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS boards ("
                    + "name TEXT PRIMARY KEY, row_count INTEGER NOT NULL, col_count INTEGER NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS vehicles ("
                    + "board_name TEXT NOT NULL, vehicle_id TEXT NOT NULL, row_idx INTEGER NOT NULL, "
                    + "col_idx INTEGER NOT NULL, length INTEGER NOT NULL, orientation TEXT NOT NULL, "
                    + "role TEXT NOT NULL, PRIMARY KEY (board_name, vehicle_id))");
        }
    }

    /** Saves a board under a name, replacing any board with the same name. */
    public void save(String name, Board board) throws SQLException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Board name must not be blank");
        }
        connection.setAutoCommit(false);
        try {
            update("DELETE FROM vehicles WHERE board_name = ?", name);
            update("DELETE FROM boards WHERE name = ?", name);
            update("INSERT INTO boards (name, row_count, col_count) VALUES (?, ?, ?)",
                    name, board.rows(), board.cols());
            for (Vehicle v : board.vehicles()) {
                update("INSERT INTO vehicles VALUES (?, ?, ?, ?, ?, ?, ?)", name, String.valueOf(v.id()),
                        v.origin().row(), v.origin().col(), v.length(), v.orientation().name(), v.role().name());
            }
            connection.commit();
            LOG.info("Saved board " + name);
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    /** Loads a board by name, or empty if there is none. */
    public Optional<Board> load(String name) throws SQLException {
        int rows;
        int cols;
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT row_count, col_count FROM boards WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                rows = rs.getInt(1);
                cols = rs.getInt(2);
            }
        }
        List<Vehicle> vehicles = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT vehicle_id, row_idx, col_idx, length, orientation, role "
                        + "FROM vehicles WHERE board_name = ? ORDER BY rowid")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vehicles.add(new Vehicle(rs.getString(1).charAt(0),
                            new Position(rs.getInt(2), rs.getInt(3)), rs.getInt(4),
                            Orientation.valueOf(rs.getString(5)), Role.valueOf(rs.getString(6))));
                }
            }
        }
        LOG.info("Loaded board " + name);
        return Optional.of(new Board(rows, cols, vehicles));
    }

    /** Lists the saved board names in alphabetical order. */
    public List<String> names() throws SQLException {
        List<String> names = new ArrayList<>();
        try (Statement s = connection.createStatement();
             ResultSet rs = s.executeQuery("SELECT name FROM boards ORDER BY name")) {
            while (rs.next()) {
                names.add(rs.getString(1));
            }
        }
        return names;
    }

    /** Closes the database connection. */
    @Override
    public void close() throws SQLException {
        connection.close();
    }

    private void update(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        }
    }
}
