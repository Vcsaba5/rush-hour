package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Move;

/**
 * A felhasználó által a parancssoron kiadható parancsok.
 */
public sealed interface Command {

    /** A fájlműveletek fajtái. */
    enum FileAction {
        /** Pálya mentése szöveges fájlba. */
        SAVE_TEXT,
        /** Pálya betöltése szöveges fájlból. */
        LOAD_TEXT,
        /** Folyamatban lévő játék mentése XML-be. */
        SAVE_XML,
        /** Folyamatban lévő játék betöltése XML-ből. */
        LOAD_XML
    }

    /**
     * Egy jármű csúsztatása.
     *
     * @param move a lépés
     */
    record MoveCommand(Move move) implements Command {
    }

    /** A súgó kérése. */
    record HelpCommand() implements Command {
    }

    /** A high score tábla kérése. */
    record ScoresCommand() implements Command {
    }

    /** Kilépés a játékból. */
    record QuitCommand() implements Command {
    }

    /**
     * Fájlművelet.
     *
     * @param action a művelet
     * @param path   a fájl útvonala
     */
    record FileCommand(FileAction action, String path) implements Command {
    }

    /**
     * Értelmezhetetlen bemenet.
     *
     * @param message a hiba leírása a felhasználónak
     */
    record InvalidCommand(String message) implements Command {
    }
}
