package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.persistence.PlayerScore;
import hu.nye.progtech.rushhour.persistence.ScoreRepository;
import hu.nye.progtech.rushhour.persistence.ScoreStorageException;
import hu.nye.progtech.rushhour.persistence.TextLevelCodec;
import hu.nye.progtech.rushhour.persistence.XmlGameCodec;
import hu.nye.progtech.rushhour.ui.ConsoleUi;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameTest {

    private static final TextLevelCodec CODEC = new TextLevelCodec();

    /** Egyszerű pálya: az A azonnal kijuthat jobbra, a B balra. */
    private static final Level OPEN_LEVEL = CODEC.parse(String.join("\n",
            "2 4", "AA..", "..BB", "HUMAN A RIGHT", "MACHINE B LEFT"));

    private ScoreRepository scores;
    private MachinePlayer machine;
    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

    @BeforeEach
    void setUp() {
        scores = mock(ScoreRepository.class);
        machine = mock(MachinePlayer.class);
        when(scores.topScores(10)).thenReturn(List.of(new PlayerScore("Anna", 1)));
    }

    private String play(Level level, String input) {
        ConsoleUi ui = new ConsoleUi(new BufferedReader(new StringReader(input)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
        new Game(ui, level, scores, new MoveService(), machine, CODEC, new XmlGameCodec()).start();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void testStartShouldRecordWinWhenHumanLeavesFirst() {
        String output = play(OPEN_LEVEL, "Anna\nA R 5\n");

        verify(scores).registerPlayer("Anna");
        verify(scores).recordWin("Anna");
        assertTrue(output.contains("nyertél"));
        assertTrue(output.contains("High score"));
    }

    @Test
    void testStartShouldNotRecordWinWhenMachineLeavesFirst() {
        when(machine.chooseMove(any(Level.class), any(PlayerType.class)))
                .thenReturn(Optional.of(new Move('B', Direction.LEFT, 3)));

        String output = play(OPEN_LEVEL, "Anna\nA R 1\n");

        verify(scores, never()).recordWin(anyString());
        assertTrue(output.contains("A gép lépése: B L 3"));
        assertTrue(output.contains("A gép nyert"));
    }

    @Test
    void testStartShouldAskNameAgainWhenNameIsEmpty() {
        String output = play(OPEN_LEVEL, "\n  \nAnna\nquit\n");

        verify(scores).registerPlayer("Anna");
        assertTrue(output.contains("A név nem lehet üres"));
        assertTrue(output.contains("Viszlát"));
    }

    @Test
    void testStartShouldEndWhenInputEndsBeforeName() {
        play(OPEN_LEVEL, "");

        verify(scores, never()).registerPlayer(anyString());
    }

    @Test
    void testStartShouldEndWhenInputEndsDuringTheGame() {
        String output = play(OPEN_LEVEL, "Anna\n");

        assertTrue(output.contains("Lépés"));
        verify(scores, never()).recordWin(anyString());
    }

    @Test
    void testStartShouldReportInvalidMovesAndUnknownCommandsAndKeepTheTurn() {
        String output = play(OPEN_LEVEL, "Anna\nA L 1\nZ U 1\nfoo bar baz qux\nhelp\nscores\nquit\n");

        assertTrue(output.contains("Érvénytelen lépés: A(z) A jármű ebbe az irányba nem tud elmozdulni"));
        assertTrue(output.contains("Nincs ilyen jármű: Z"));
        assertTrue(output.contains("Használat:"));
        assertTrue(output.contains("--- High score ---"));
        verify(machine, never()).chooseMove(any(Level.class), any(PlayerType.class));
    }

    @Test
    void testStartShouldLetHumanPassWhenOnlyTheMachineCanMove() {
        Level level = CODEC.parse(String.join("\n", "1 4", "AABB", "HUMAN A RIGHT", "MACHINE B RIGHT"));
        when(machine.chooseMove(any(Level.class), any(PlayerType.class)))
                .thenReturn(Optional.of(new Move('B', Direction.RIGHT, 1)));

        String output = play(level, "Anna\n");

        assertTrue(output.contains("Neked nincs lehetséges lépése, kimarad"));
        assertTrue(output.contains("A gép nyert"));
    }

    @Test
    void testStartShouldDeclareDrawWhenNobodyCanMove() {
        Level level = CODEC.parse(String.join("\n", "1 6", "AACCBB", "HUMAN A RIGHT", "MACHINE B LEFT"));

        String output = play(level, "Anna\n");

        assertTrue(output.contains("döntetlen"));
    }

    @Test
    void testStartShouldLetHumanMoveAgainWhenMachineHasNoMove() {
        when(machine.chooseMove(any(Level.class), any(PlayerType.class))).thenReturn(Optional.empty());

        String output = play(OPEN_LEVEL, "Anna\nA R 1\n");

        assertTrue(output.split("Lépés \\(help", -1).length >= 3);
    }

    @Test
    void testStartShouldSaveAndLoadLevelAndGameWhenFileCommandsAreUsed(@TempDir Path dir) {
        String text = dir.resolve("level.txt").toString();
        String xml = dir.resolve("game.xml").toString();

        String output = play(OPEN_LEVEL, "Anna\nsave " + text + "\nload " + text + "\nsavexml " + xml
                + "\nloadxml " + xml + "\nquit\n");

        assertTrue(output.contains("A pálya elmentve"));
        assertTrue(output.contains("A pálya betöltve"));
        assertTrue(output.contains("A játékállás elmentve"));
        assertTrue(output.contains("A játékállás betöltve"));
        verify(scores, org.mockito.Mockito.times(2)).registerPlayer("Anna");
    }

    @Test
    void testStartShouldReportErrorWhenFileCannotBeLoaded(@TempDir Path dir) {
        String output = play(OPEN_LEVEL, "Anna\nload " + dir.resolve("nincs.txt") + "\nloadxml "
                + dir.resolve("nincs.xml") + "\nsave a\u0000b\nquit\n");

        assertTrue(output.contains("Hiba:"));
        assertTrue(output.contains("Viszlát"));
    }

    @Test
    void testStartShouldKeepRunningWhenDatabaseFails() {
        doThrow(new ScoreStorageException("db", new RuntimeException())).when(scores).registerPlayer(anyString());
        doThrow(new ScoreStorageException("db", new RuntimeException())).when(scores).recordWin(anyString());
        when(scores.topScores(10)).thenThrow(new ScoreStorageException("db", new RuntimeException()));

        String output = play(OPEN_LEVEL, "Anna\nA R 5\n");

        assertTrue(output.contains("Az adatbázis nem érhető el"));
        assertTrue(output.contains("nem sikerült elmenteni"));
        assertTrue(output.contains("high score lista nem érhető el"));
    }
}
