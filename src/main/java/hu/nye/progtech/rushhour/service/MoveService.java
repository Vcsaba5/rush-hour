package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Goal;
import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játékszabályok: a lépések ellenőrzése, végrehajtása és a lehetséges lépések felsorolása.
 *
 * <p>Bármelyik jármű mozgatható (a sajátunk, az ellenfélé vagy egy akadály) a tengelye mentén. Egy játékos a
 * céljárművét akkor viheti ki, ha az útja a kijáratig szabad: ilyenkor a szabad mezők számánál nagyobb
 * lépésszám kicsúsztatást jelent.
 */
public class MoveService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MoveService.class);

    /**
     * Végrehajt egy lépést.
     *
     * @param level  a jelenlegi pálya
     * @param player a lépő játékos
     * @param move   a lépés
     * @return a lépés eredménye
     * @throws InvalidMoveException ha a lépés szabálytalan
     */
    public MoveResult apply(Level level, PlayerType player, Move move) {
        Board board = level.board();
        char id = move.vehicleId();
        Vehicle vehicle = board.vehicle(id)
                .orElseThrow(() -> new InvalidMoveException("Nincs ilyen jármű: " + id));
        if (move.direction().orientation() != vehicle.orientation()) {
            throw new InvalidMoveException("A(z) " + id + " jármű csak "
                    + (vehicle.orientation() == Orientation.HORIZONTAL
                    ? "vízszintesen (L, R)" : "függőlegesen (U, D)") + " mozoghat");
        }
        int free = board.freeSteps(id, move.direction());
        if (move.steps() <= free) {
            LOGGER.debug("{} lépése: {}", player, move);
            return new MoveResult(board.withMoved(id, move.direction(), move.steps()), false);
        }
        if (canExit(level, player, move)) {
            LOGGER.info("{} kivezette a(z) {} céljárművet", player, id);
            return new MoveResult(board.without(id), true);
        }
        throw new InvalidMoveException(free == 0
                ? "A(z) " + id + " jármű ebbe az irányba nem tud elmozdulni"
                : "A(z) " + id + " jármű ebbe az irányba legfeljebb " + free + " mezőt csúszhat");
    }

    /**
     * Egy jármű összes szabályos lépése a játékos számára (a kijutást is beleértve).
     *
     * @param level  a pálya
     * @param player a lépő játékos
     * @param id     a jármű azonosítója
     * @return a lehetséges lépések
     */
    public List<Move> legalMoves(Level level, PlayerType player, char id) {
        List<Move> moves = new ArrayList<>(level.board().possibleMoves(id));
        Goal goal = level.goal(player);
        if (goal.vehicleId() == id && isPathToExitClear(level.board(), goal)) {
            moves.add(new Move(id, goal.exitDirection(), level.board().freeSteps(id, goal.exitDirection()) + 1));
        }
        return moves;
    }

    /**
     * A játékos összes szabályos lépése.
     *
     * @param level  a pálya
     * @param player a lépő játékos
     * @return a lehetséges lépések
     */
    public List<Move> legalMoves(Level level, PlayerType player) {
        List<Move> moves = new ArrayList<>();
        for (Vehicle vehicle : level.board().vehicles()) {
            moves.addAll(legalMoves(level, player, vehicle.id()));
        }
        return moves;
    }

    private boolean canExit(Level level, PlayerType player, Move move) {
        Goal goal = level.goal(player);
        return goal.vehicleId() == move.vehicleId()
                && goal.exitDirection() == move.direction()
                && isPathToExitClear(level.board(), goal);
    }

    private boolean isPathToExitClear(Board board, Goal goal) {
        Direction exit = goal.exitDirection();
        return board.freeSteps(goal.vehicleId(), exit) == board.distanceToEdge(goal.vehicleId(), exit);
    }
}
