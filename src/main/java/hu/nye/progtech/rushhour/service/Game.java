package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.persistence.GameStorageException;
import hu.nye.progtech.rushhour.persistence.PlayerScore;
import hu.nye.progtech.rushhour.persistence.SavedGame;
import hu.nye.progtech.rushhour.persistence.ScoreRepository;
import hu.nye.progtech.rushhour.persistence.ScoreStorageException;
import hu.nye.progtech.rushhour.persistence.TextLevelCodec;
import hu.nye.progtech.rushhour.persistence.XmlGameCodec;
import hu.nye.progtech.rushhour.ui.Command;
import hu.nye.progtech.rushhour.ui.CommandParser;
import hu.nye.progtech.rushhour.ui.ConsoleUi;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játékmenet vezérlője: a humán és a gépi játékos váltakozó lépései, a parancsok kezelése és az eredmények
 * rögzítése. A játék a {@link #start()} hívásával indul.
 */
public class Game {

    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);
    private static final int HIGH_SCORE_LIMIT = 10;

    private final ConsoleUi ui;
    private final ScoreRepository scores;
    private final MoveService moveService;
    private final MachinePlayer machine;
    private final TextLevelCodec textCodec;
    private final XmlGameCodec xmlCodec;

    private Level level;
    private PlayerType turn = PlayerType.HUMAN;
    private String playerName = "";
    private boolean finished;

    /**
     * Létrehozza a játékot a függőségeivel.
     *
     * @param ui          a felhasználói felület
     * @param level       a kezdő pálya
     * @param scores      a győzelmeket tároló réteg
     * @param moveService a játékszabályok
     * @param machine     a gépi játékos
     * @param textCodec   a szöveges pályaformátum
     * @param xmlCodec    az XML játékmentés
     */
    public Game(ConsoleUi ui, Level level, ScoreRepository scores, MoveService moveService,
                MachinePlayer machine, TextLevelCodec textCodec, XmlGameCodec xmlCodec) {
        this.ui = ui;
        this.level = level;
        this.scores = scores;
        this.moveService = moveService;
        this.machine = machine;
        this.textCodec = textCodec;
        this.xmlCodec = xmlCodec;
    }

    /**
     * Elindítja a játékot: bekéri a játékos nevét, majd a játék végéig (vagy kilépésig) váltakozva léptet.
     */
    public void start() {
        ui.print("=== Rush Hour ===");
        Optional<String> name = ui.prompt("Add meg a neved: ");
        while (name.isPresent() && name.get().isEmpty()) {
            name = ui.prompt("A név nem lehet üres, add meg újra: ");
        }
        if (name.isEmpty()) {
            return;
        }
        playerName = name.get();
        registerPlayer();
        ui.showHelp();
        LOGGER.info("A játék elindult, játékos: {}", playerName);
        while (!finished) {
            ui.showLevel(level);
            if (moveService.legalMoves(level, turn).isEmpty()) {
                handleBlockedPlayer();
            } else if (turn == PlayerType.HUMAN) {
                humanTurn();
            } else {
                machineTurn();
            }
        }
    }

    private void handleBlockedPlayer() {
        if (moveService.legalMoves(level, turn.opponent()).isEmpty()) {
            ui.print("Senki sem tud lépni, a játék döntetlen.");
            finished = true;
        } else {
            ui.print((turn == PlayerType.HUMAN ? "Neked" : "A gépnek") + " nincs lehetséges lépése, kimarad.");
            turn = turn.opponent();
        }
    }

    private void humanTurn() {
        while (true) {
            Optional<String> line = ui.prompt("Lépés (help: súgó)> ");
            if (line.isEmpty()) {
                finished = true;
                return;
            }
            Command command = CommandParser.parse(line.get());
            switch (command) {
                case Command.MoveCommand c -> {
                    if (applyMove(PlayerType.HUMAN, c.move())) {
                        return;
                    }
                }
                case Command.HelpCommand c -> ui.showHelp();
                case Command.ScoresCommand c -> showScores();
                case Command.QuitCommand c -> {
                    ui.print("Viszlát!");
                    finished = true;
                    return;
                }
                case Command.FileCommand c -> {
                    if (handleFile(c)) {
                        return;
                    }
                }
                case Command.InvalidCommand c -> ui.print(c.message());
            }
        }
    }

    private void machineTurn() {
        Optional<Move> move = machine.chooseMove(level, PlayerType.MACHINE);
        if (move.isEmpty()) {
            turn = PlayerType.HUMAN;
            return;
        }
        Move chosen = move.get();
        ui.print("A gép lépése: " + chosen.vehicleId() + " " + chosen.direction().symbol() + " " + chosen.steps());
        applyMove(PlayerType.MACHINE, chosen);
    }

    private boolean applyMove(PlayerType player, Move move) {
        try {
            MoveResult result = moveService.apply(level, player, move);
            if (result.exited()) {
                finish(player, result.board());
            } else {
                level = level.withBoard(result.board());
                turn = player.opponent();
            }
            return true;
        } catch (InvalidMoveException e) {
            LOGGER.debug("Érvénytelen lépés ({}): {}", player, e.getMessage());
            ui.print("Érvénytelen lépés: " + e.getMessage());
            return false;
        }
    }

    private void finish(PlayerType winner, Board finalBoard) {
        ui.showBoard(finalBoard);
        finished = true;
        if (winner == PlayerType.HUMAN) {
            ui.print("Gratulálok, " + playerName + ", nyertél!");
            try {
                scores.recordWin(playerName);
            } catch (ScoreStorageException e) {
                LOGGER.error("A győzelem mentése sikertelen", e);
                ui.print("Az eredményt nem sikerült elmenteni az adatbázisba.");
            }
        } else {
            ui.print("A gép nyert, sajnos vesztettél.");
        }
        showScores();
    }

    private boolean handleFile(Command.FileCommand command) {
        try {
            Path path = Path.of(command.path());
            return switch (command.action()) {
                case SAVE_TEXT -> {
                    textCodec.write(level, path);
                    ui.print("A pálya elmentve: " + path);
                    yield false;
                }
                case LOAD_TEXT -> {
                    level = textCodec.read(path);
                    turn = PlayerType.HUMAN;
                    ui.print("A pálya betöltve: " + path);
                    yield true;
                }
                case SAVE_XML -> {
                    xmlCodec.write(new SavedGame(level, turn, playerName), path);
                    ui.print("A játékállás elmentve: " + path);
                    yield false;
                }
                case LOAD_XML -> {
                    SavedGame saved = xmlCodec.read(path);
                    level = saved.level();
                    turn = saved.turn();
                    playerName = saved.playerName();
                    registerPlayer();
                    ui.print("A játékállás betöltve: " + path);
                    yield true;
                }
            };
        } catch (GameStorageException | InvalidPathException e) {
            LOGGER.warn("Fájlművelet sikertelen: {}", e.getMessage());
            ui.print("Hiba: " + e.getMessage());
            return false;
        }
    }

    private void registerPlayer() {
        try {
            scores.registerPlayer(playerName);
        } catch (ScoreStorageException | IllegalArgumentException e) {
            LOGGER.error("A játékos regisztrálása sikertelen", e);
            ui.print("Az adatbázis nem érhető el, az eredmény nem lesz elmentve.");
        }
    }

    private void showScores() {
        try {
            List<PlayerScore> top = scores.topScores(HIGH_SCORE_LIMIT);
            ui.showHighScores(top);
        } catch (ScoreStorageException e) {
            LOGGER.error("A high score lista nem olvasható", e);
            ui.print("A high score lista nem érhető el.");
        }
    }
}
