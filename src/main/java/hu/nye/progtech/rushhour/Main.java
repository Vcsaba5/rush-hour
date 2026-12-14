package hu.nye.progtech.rushhour;

import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.persistence.GameStorageException;
import hu.nye.progtech.rushhour.persistence.JdbcScoreRepository;
import hu.nye.progtech.rushhour.persistence.ScoreRepository;
import hu.nye.progtech.rushhour.persistence.ScoreStorageException;
import hu.nye.progtech.rushhour.persistence.TextLevelCodec;
import hu.nye.progtech.rushhour.persistence.XmlGameCodec;
import hu.nye.progtech.rushhour.service.DefaultLevel;
import hu.nye.progtech.rushhour.service.Game;
import hu.nye.progtech.rushhour.service.MachinePlayer;
import hu.nye.progtech.rushhour.service.MoveService;
import hu.nye.progtech.rushhour.ui.ConsoleUi;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.random.RandomGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A program belépési pontja: összeállítja a függőségeket és elindítja a játékot.
 */
public final class Main {

    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    private static final String DEFAULT_LEVEL_FILE = "level.txt";
    private static final String FILE_DB_URL = "jdbc:h2:./data/rushhour";
    private static final String MEMORY_DB_URL = "jdbc:h2:mem:rushhour;DB_CLOSE_DELAY=-1";

    private Main() {
    }

    /**
     * Elindítja a játékot.
     *
     * @param args opcionálisan a pályafájl útvonala (alapértelmezés: level.txt)
     */
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        ConsoleUi ui = new ConsoleUi(
                new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)), out);
        TextLevelCodec textCodec = new TextLevelCodec();
        MoveService moveService = new MoveService();
        Game game = new Game(ui, loadLevel(args, textCodec, ui), createRepository(ui), moveService,
                new MachinePlayer(moveService, RandomGenerator.getDefault()), textCodec, new XmlGameCodec());
        game.start();
    }

    private static Level loadLevel(String[] args, TextLevelCodec codec, ConsoleUi ui) {
        Path path = Path.of(args.length > 0 ? args[0] : DEFAULT_LEVEL_FILE);
        if (Files.isRegularFile(path)) {
            try {
                return codec.read(path);
            } catch (GameStorageException e) {
                LOGGER.warn("A pályafájl nem használható: {}", e.getMessage());
                ui.print("A pályafájl nem használható (" + e.getMessage() + "), az alapértelmezett pálya indul.");
            }
        } else {
            LOGGER.info("Nincs pályafájl ({}), az alapértelmezett pálya indul", path);
        }
        return DefaultLevel.create();
    }

    private static ScoreRepository createRepository(ConsoleUi ui) {
        try {
            return new JdbcScoreRepository(FILE_DB_URL, "sa", "");
        } catch (ScoreStorageException e) {
            LOGGER.error("A fájl alapú adatbázis nem érhető el", e);
            ui.print("Az adatbázis fájl nem nyitható meg, az eredmények csak a futás idejéig maradnak meg.");
            return new JdbcScoreRepository(MEMORY_DB_URL, "sa", "");
        }
    }
}
