package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Goal;
import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.persistence.PlayerScore;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

/**
 * A parancssoros felület: bemenet olvasása és kimenet írása. A be- és kimeneti folyam cserélhető (tesztelhetőség).
 */
public class ConsoleUi {

    private final BufferedReader in;
    private final PrintStream out;

    /**
     * Létrehozza a felületet.
     *
     * @param in  a bemenet
     * @param out a kimenet
     */
    public ConsoleUi(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /**
     * Kiír egy kérdést és beolvas egy sort.
     *
     * @param prompt a kiírt kérdés
     * @return a beírt sor, vagy üres, ha a bemenet véget ért
     */
    public Optional<String> prompt(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            return Optional.ofNullable(in.readLine()).map(String::strip);
        } catch (IOException e) {
            throw new UncheckedIOException("A bemenet nem olvasható", e);
        }
    }

    /**
     * Kiír egy sort.
     *
     * @param message az üzenet
     */
    public void print(String message) {
        out.println(message);
    }

    /**
     * Kiírja a táblát.
     *
     * @param board a tábla
     */
    public void showBoard(Board board) {
        out.println();
        out.println(BoardRenderer.render(board));
        out.println();
    }

    /**
     * Kiírja a táblát és a játékosok céljait.
     *
     * @param level a pálya
     */
    public void showLevel(Level level) {
        showBoard(level.board());
        out.println("Te: " + describe(level.goal(PlayerType.HUMAN)));
        out.println("Gép: " + describe(level.goal(PlayerType.MACHINE)));
    }

    /**
     * Kiírja a súgót.
     */
    public void showHelp() {
        out.println("Cél: a saját céljárművedet vezesd ki a kijáraton, mielőtt a gép kivezeti a magáét.");
        out.println("Bármelyik járművet csúsztathatod a tengelye mentén, akárhány szabad mezőt.");
        out.println("Lépés:   <jármű> <irány> [mezők]   pl. 'A R 2'  (U fel, D le, L balra, R jobbra)");
        out.println("Kijutás: ha a céljárműved útja szabad, a szabad mezőknél nagyobb lépésszám kicsúsztat.");
        out.println("Parancsok: help | scores | save [fájl] | load [fájl] | savexml [fájl] | loadxml [fájl] | quit");
    }

    /**
     * Kiírja a high score táblázatot.
     *
     * @param scores a játékosok győzelmei csökkenő sorrendben
     */
    public void showHighScores(List<PlayerScore> scores) {
        out.println("--- High score ---");
        if (scores.isEmpty()) {
            out.println("(még nincs eredmény)");
        }
        int rank = 1;
        for (PlayerScore score : scores) {
            out.println(String.format("%2d. %-20s %d győzelem", rank++, score.name(), score.wins()));
        }
    }

    private String describe(Goal goal) {
        return goal.vehicleId() + " jármű, kijárat: " + goal.exitDirection().label();
    }
}
