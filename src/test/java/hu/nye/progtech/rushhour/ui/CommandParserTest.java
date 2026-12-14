package hu.nye.progtech.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CommandParserTest {

    @ParameterizedTest
    @ValueSource(strings = {"A R 2", "a r 2", "move A right 2", "MOVE a RIGHT 2", "  A   R   2  "})
    void testParseShouldReturnMoveCommandWhenMoveIsValid(String input) {
        assertEquals(new Command.MoveCommand(new Move('A', Direction.RIGHT, 2)), CommandParser.parse(input));
    }

    @Test
    void testParseShouldDefaultStepsToOneWhenOmitted() {
        assertEquals(new Command.MoveCommand(new Move('C', Direction.UP, 1)), CommandParser.parse("c u"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "A", "AB R 1", "1 R 1", "A R 1 1", "A X 1", "A R x", "A R 0", "A R -2", "move"})
    void testParseShouldReturnInvalidCommandWhenInputIsNotUnderstood(String input) {
        assertInstanceOf(Command.InvalidCommand.class, CommandParser.parse(input));
    }

    @Test
    void testParseShouldRecognizeSimpleCommands() {
        assertInstanceOf(Command.HelpCommand.class, CommandParser.parse("help"));
        assertInstanceOf(Command.ScoresCommand.class, CommandParser.parse("SCORES"));
        assertInstanceOf(Command.QuitCommand.class, CommandParser.parse("quit"));
        assertInstanceOf(Command.QuitCommand.class, CommandParser.parse("exit"));
    }

    @Test
    void testParseShouldRecognizeFileCommandsWithAndWithoutPath() {
        assertEquals(new Command.FileCommand(Command.FileAction.SAVE_TEXT, "a.txt"), CommandParser.parse("save a.txt"));
        assertEquals(new Command.FileCommand(Command.FileAction.SAVE_TEXT, CommandParser.DEFAULT_TEXT_FILE),
                CommandParser.parse("save"));
        assertEquals(new Command.FileCommand(Command.FileAction.LOAD_TEXT, CommandParser.DEFAULT_TEXT_FILE),
                CommandParser.parse("load"));
        assertEquals(new Command.FileCommand(Command.FileAction.SAVE_XML, "x.xml"), CommandParser.parse("savexml x.xml"));
        assertEquals(new Command.FileCommand(Command.FileAction.LOAD_XML, CommandParser.DEFAULT_XML_FILE),
                CommandParser.parse("loadxml"));
    }
}
