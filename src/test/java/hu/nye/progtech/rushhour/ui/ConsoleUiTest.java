package hu.nye.progtech.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.persistence.PlayerScore;
import hu.nye.progtech.rushhour.service.DefaultLevel;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ConsoleUiTest {

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);

    private ConsoleUi uiWithInput(String input) {
        return new ConsoleUi(new BufferedReader(new StringReader(input)), out);
    }

    private String output() {
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void testPromptShouldPrintQuestionAndReturnStrippedLine() {
        ConsoleUi ui = uiWithInput("  Anna \n");

        Optional<String> answer = ui.prompt("Név: ");

        assertEquals(Optional.of("Anna"), answer);
        assertEquals("Név: ", output());
    }

    @Test
    void testPromptShouldReturnEmptyWhenInputEnded() {
        assertTrue(uiWithInput("").prompt("?").isEmpty());
    }

    @Test
    void testPromptShouldThrowWhenInputFails() {
        Reader failing = new Reader() {
            @Override
            public int read(char[] buffer, int offset, int length) throws IOException {
                throw new IOException("hiba");
            }

            @Override
            public void close() {
            }
        };
        ConsoleUi ui = new ConsoleUi(new BufferedReader(failing), out);

        assertThrows(UncheckedIOException.class, () -> ui.prompt("?"));
    }

    @Test
    void testShowLevelShouldPrintBoardAndGoals() {
        Level level = DefaultLevel.create();

        uiWithInput("").showLevel(level);

        assertTrue(output().contains("a b c d e f g h i j k l"));
        assertTrue(output().contains("Te: A jármű, kijárat: jobbra"));
        assertTrue(output().contains("Gép: B jármű, kijárat: balra"));
    }

    @Test
    void testShowHighScoresShouldListPlayersInOrder() {
        uiWithInput("").showHighScores(List.of(new PlayerScore("Anna", 3), new PlayerScore("Bela", 1)));

        String text = output();
        assertTrue(text.indexOf("Anna") < text.indexOf("Bela"));
        assertTrue(text.contains("3 győzelem"));
    }

    @Test
    void testShowHighScoresShouldTellWhenThereAreNoResults() {
        uiWithInput("").showHighScores(List.of());

        assertTrue(output().contains("még nincs eredmény"));
    }

    @Test
    void testShowHelpAndPrintShouldWriteText() {
        ConsoleUi ui = uiWithInput("");

        ui.showHelp();
        ui.print("üzenet");

        assertTrue(output().contains("Parancsok:"));
        assertTrue(output().contains("üzenet"));
    }

    @Test
    void testRenderShouldLabelColumnsWithLettersAndRowsWithNumbers() {
        String text = BoardRenderer.render(DefaultLevel.create().board());

        String[] lines = text.split("\n");
        assertEquals(7, lines.length);
        assertEquals("    a b c d e f g h i j k l", lines[0]);
        assertEquals(" 3  A A . D . . . . F . . .", lines[3]);
    }
}
