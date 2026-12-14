package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * A parancssori bemenet értelmezése {@link Command} objektumokká.
 *
 * <p>Lépés: {@code A R 2} vagy {@code move A right 2} (jármű, irány, mezők száma; a szám elhagyható, ekkor 1).
 */
public final class CommandParser {

    /** A szöveges pálya alapértelmezett mentési fájlja. */
    public static final String DEFAULT_TEXT_FILE = "save.txt";
    /** A játékállás alapértelmezett XML mentési fájlja. */
    public static final String DEFAULT_XML_FILE = "save.xml";

    private static final String USAGE = "Használat: <jármű> <irány U/D/L/R> [mezők], például: A R 2 (help: súgó)";

    private CommandParser() {
    }

    /**
     * Értelmez egy beolvasott sort.
     *
     * @param input a felhasználó által beírt szöveg
     * @return a parancs; értelmezhetetlen bemenetre {@link Command.InvalidCommand}
     */
    public static Command parse(String input) {
        String[] tokens = input == null ? new String[0] : input.strip().split("\\s+");
        if (tokens.length == 0 || tokens[0].isEmpty()) {
            return new Command.InvalidCommand(USAGE);
        }
        String keyword = tokens[0].toLowerCase(Locale.ROOT);
        return switch (keyword) {
            case "help" -> new Command.HelpCommand();
            case "scores" -> new Command.ScoresCommand();
            case "quit", "exit" -> new Command.QuitCommand();
            case "save" -> file(Command.FileAction.SAVE_TEXT, tokens, DEFAULT_TEXT_FILE);
            case "load" -> file(Command.FileAction.LOAD_TEXT, tokens, DEFAULT_TEXT_FILE);
            case "savexml" -> file(Command.FileAction.SAVE_XML, tokens, DEFAULT_XML_FILE);
            case "loadxml" -> file(Command.FileAction.LOAD_XML, tokens, DEFAULT_XML_FILE);
            case "move" -> parseMove(Arrays.copyOfRange(tokens, 1, tokens.length));
            default -> parseMove(tokens);
        };
    }

    private static Command file(Command.FileAction action, String[] tokens, String defaultPath) {
        return new Command.FileCommand(action, tokens.length > 1 ? tokens[1] : defaultPath);
    }

    private static Command parseMove(String[] tokens) {
        if (tokens.length < 2 || tokens.length > 3 || tokens[0].length() != 1
                || !Character.isLetter(tokens[0].charAt(0))) {
            return new Command.InvalidCommand(USAGE);
        }
        char id = Character.toUpperCase(tokens[0].charAt(0));
        Optional<Direction> direction = Direction.parse(tokens[1]);
        if (direction.isEmpty()) {
            return new Command.InvalidCommand("Ismeretlen irány: " + tokens[1] + " (U, D, L vagy R)");
        }
        int steps = 1;
        if (tokens.length == 3) {
            try {
                steps = Integer.parseInt(tokens[2]);
            } catch (NumberFormatException e) {
                return new Command.InvalidCommand("A mezők száma egész szám kell legyen: " + tokens[2]);
            }
            if (steps < 1) {
                return new Command.InvalidCommand("A mezők számának pozitívnak kell lennie");
            }
        }
        return new Command.MoveCommand(new Move(id, direction.get(), steps));
    }
}
