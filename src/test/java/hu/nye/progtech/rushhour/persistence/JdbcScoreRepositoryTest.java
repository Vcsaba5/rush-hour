package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcScoreRepositoryTest {

    private JdbcScoreRepository repository;

    @BeforeEach
    void setUp() {
        // Minden teszt saját, memóriában élő adatbázist kap.
        repository = new JdbcScoreRepository("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
    }

    @Test
    void testRegisterPlayerShouldCreatePlayerWithZeroWinsOnlyOnce() {
        repository.registerPlayer("Anna");
        repository.registerPlayer("Anna");

        assertEquals(List.of(new PlayerScore("Anna", 0)), repository.topScores(10));
    }

    @Test
    void testRecordWinShouldIncrementExistingPlayerAndCreateMissingOne() {
        repository.registerPlayer("Anna");
        repository.recordWin("Anna");
        repository.recordWin("Anna");
        repository.recordWin("Bela");

        assertEquals(List.of(new PlayerScore("Anna", 2), new PlayerScore("Bela", 1)), repository.topScores(10));
    }

    @Test
    void testTopScoresShouldBeOrderedByWinsAndLimited() {
        repository.recordWin("Cili");
        repository.recordWin("Anna");
        repository.recordWin("Anna");
        repository.recordWin("Bela");

        List<PlayerScore> top = repository.topScores(2);

        assertEquals(List.of(new PlayerScore("Anna", 2), new PlayerScore("Bela", 1)), top);
    }

    @Test
    void testNamesShouldBeTrimmedAndTruncated() {
        repository.recordWin("  Anna  ");
        repository.recordWin("x".repeat(80));

        List<PlayerScore> top = repository.topScores(10);

        assertEquals("Anna", top.get(0).name());
        assertTrue(top.stream().anyMatch(score -> score.name().length() == 50));
    }

    @Test
    void testRecordWinShouldThrowWhenNameIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> repository.recordWin("  "));
        assertThrows(IllegalArgumentException.class, () -> repository.registerPlayer(null));
    }

    @Test
    void testConstructorShouldThrowWhenDatabaseIsUnreachable() {
        assertThrows(ScoreStorageException.class,
                () -> new JdbcScoreRepository("jdbc:h2:tcp://localhost:1/nincs", "sa", ""));
    }

    @Test
    void testOperationsShouldThrowWhenTableIsGone() throws Exception {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        JdbcScoreRepository broken = new JdbcScoreRepository(url, "sa", "");
        try (var connection = java.sql.DriverManager.getConnection(url, "sa", "");
             var statement = connection.createStatement()) {
            statement.execute("DROP TABLE PLAYER_SCORE");
        }

        assertThrows(ScoreStorageException.class, () -> broken.registerPlayer("Anna"));
        assertThrows(ScoreStorageException.class, () -> broken.recordWin("Anna"));
        assertThrows(ScoreStorageException.class, () -> broken.topScores(5));
    }
}
