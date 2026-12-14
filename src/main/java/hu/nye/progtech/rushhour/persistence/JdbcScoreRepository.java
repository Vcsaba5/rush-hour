package hu.nye.progtech.rushhour.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC alapú (H2) megvalósítás a játékosok és győzelmeik tárolására.
 */
public class JdbcScoreRepository implements ScoreRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcScoreRepository.class);
    private static final int MAX_NAME_LENGTH = 50;

    private final String url;
    private final String user;
    private final String password;

    /**
     * Csatlakozik az adatbázishoz és létrehozza a táblát, ha még nem létezik.
     *
     * @param url      a JDBC URL
     * @param user     a felhasználónév
     * @param password a jelszó
     */
    public JdbcScoreRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS PLAYER_SCORE ("
                    + "NAME VARCHAR(" + MAX_NAME_LENGTH + ") PRIMARY KEY, WINS INT NOT NULL)");
        } catch (SQLException e) {
            throw new ScoreStorageException("Az adatbázis nem inicializálható: " + url, e);
        }
    }

    @Override
    public void registerPlayer(String name) {
        String normalized = normalize(name);
        try (Connection connection = connect()) {
            if (!exists(connection, normalized)) {
                insert(connection, normalized, 0);
                LOGGER.info("Új játékos felvéve: {}", normalized);
            }
        } catch (SQLException e) {
            throw new ScoreStorageException("A játékos nem menthető: " + normalized, e);
        }
    }

    @Override
    public void recordWin(String name) {
        String normalized = normalize(name);
        try (Connection connection = connect()) {
            if (exists(connection, normalized)) {
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE PLAYER_SCORE SET WINS = WINS + 1 WHERE NAME = ?")) {
                    update.setString(1, normalized);
                    update.executeUpdate();
                }
            } else {
                insert(connection, normalized, 1);
            }
            LOGGER.info("Győzelem rögzítve: {}", normalized);
        } catch (SQLException e) {
            throw new ScoreStorageException("A győzelem nem menthető: " + normalized, e);
        }
    }

    @Override
    public List<PlayerScore> topScores(int limit) {
        String sql = "SELECT NAME, WINS FROM PLAYER_SCORE ORDER BY WINS DESC, NAME ASC LIMIT ?";
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            List<PlayerScore> scores = new ArrayList<>();
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    scores.add(new PlayerScore(result.getString("NAME"), result.getInt("WINS")));
                }
            }
            return scores;
        } catch (SQLException e) {
            throw new ScoreStorageException("A high score lista nem olvasható", e);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private boolean exists(Connection connection, String name) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM PLAYER_SCORE WHERE NAME = ?")) {
            statement.setString(1, name);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1) > 0;
            }
        }
    }

    private void insert(Connection connection, String name, int wins) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO PLAYER_SCORE (NAME, WINS) VALUES (?, ?)")) {
            statement.setString(1, name);
            statement.setInt(2, wins);
            statement.executeUpdate();
        }
    }

    private String normalize(String name) {
        String trimmed = name == null ? "" : name.strip();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("A játékos neve nem lehet üres");
        }
        return trimmed.length() > MAX_NAME_LENGTH ? trimmed.substring(0, MAX_NAME_LENGTH) : trimmed;
    }
}
