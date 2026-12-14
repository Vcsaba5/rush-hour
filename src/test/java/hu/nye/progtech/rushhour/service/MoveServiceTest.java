package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.persistence.TextLevelCodec;
import java.util.List;
import org.junit.jupiter.api.Test;

class MoveServiceTest {

    /*
     * 3 sor x 6 oszlop: A a humán, E a gépi játékos céljárműve (E lefelé tud kijutni).
     *   A A . C . .
     *   D . . C . E
     *   D . . . . E
     */
    private static final String TEXT = String.join("\n",
            "3 6",
            "AA.C..",
            "D..C.E",
            "D....E",
            "HUMAN A RIGHT",
            "MACHINE E DOWN");

    private final MoveService service = new MoveService();
    private final Level level = new TextLevelCodec().parse(TEXT);

    @Test
    void testApplyShouldMoveVehicleWhenPathIsFree() {
        MoveResult result = service.apply(level, PlayerType.HUMAN, new Move('A', Direction.RIGHT, 1));

        assertFalse(result.exited());
        assertEquals(new Position(0, 1), result.board().vehicle('A').orElseThrow().start());
    }

    @Test
    void testApplyShouldAllowMovingOpponentAndNeutralVehicles() {
        MoveResult neutral = service.apply(level, PlayerType.HUMAN, new Move('C', Direction.DOWN, 1));
        MoveResult opponent = service.apply(level, PlayerType.HUMAN, new Move('E', Direction.UP, 1));

        assertEquals(new Position(1, 3), neutral.board().vehicle('C').orElseThrow().start());
        assertEquals(new Position(0, 5), opponent.board().vehicle('E').orElseThrow().start());
    }

    @Test
    void testApplyShouldThrowWhenVehicleDoesNotExist() {
        assertThrows(InvalidMoveException.class,
                () -> service.apply(level, PlayerType.HUMAN, new Move('Z', Direction.UP, 1)));
    }

    @Test
    void testApplyShouldThrowWhenDirectionDoesNotMatchOrientation() {
        InvalidMoveException horizontal = assertThrows(InvalidMoveException.class,
                () -> service.apply(level, PlayerType.HUMAN, new Move('A', Direction.UP, 1)));
        InvalidMoveException vertical = assertThrows(InvalidMoveException.class,
                () -> service.apply(level, PlayerType.HUMAN, new Move('C', Direction.LEFT, 1)));

        assertTrue(horizontal.getMessage().contains("vízszintesen"));
        assertTrue(vertical.getMessage().contains("függőlegesen"));
    }

    @Test
    void testApplyShouldThrowWhenPathIsBlockedByVehicle() {
        InvalidMoveException tooFar = assertThrows(InvalidMoveException.class,
                () -> service.apply(level, PlayerType.HUMAN, new Move('A', Direction.RIGHT, 2)));
        InvalidMoveException stuck = assertThrows(InvalidMoveException.class,
                () -> service.apply(level, PlayerType.HUMAN, new Move('A', Direction.LEFT, 1)));

        assertTrue(tooFar.getMessage().contains("legfeljebb 1"));
        assertTrue(stuck.getMessage().contains("nem tud elmozdulni"));
    }

    @Test
    void testApplyShouldNotLetVehicleLeaveWhenItIsNotTheOwnHero() {
        // A C jármű a szélig tud menni, de nem céljármű, ezért kicsúsztatni nem lehet.
        assertThrows(InvalidMoveException.class,
                () -> service.apply(level, PlayerType.HUMAN, new Move('C', Direction.DOWN, 5)));
        // Az E a gép céljárműve: a humán játékos nem vezetheti ki.
        assertThrows(InvalidMoveException.class,
                () -> service.apply(level, PlayerType.HUMAN, new Move('E', Direction.DOWN, 5)));
    }

    @Test
    void testApplyShouldNotLetHeroLeaveWhenPathToExitIsBlocked() {
        assertThrows(InvalidMoveException.class,
                () -> service.apply(level, PlayerType.HUMAN, new Move('A', Direction.RIGHT, 10)));
    }

    @Test
    void testApplyShouldLetHeroLeaveWhenPathToExitIsClear() {
        Level cleared = level.withBoard(level.board().without('C'));

        MoveResult result = service.apply(cleared, PlayerType.HUMAN, new Move('A', Direction.RIGHT, 9));

        assertTrue(result.exited());
        assertTrue(result.board().vehicle('A').isEmpty());
    }

    @Test
    void testApplyShouldLetMachineHeroLeaveWhenAtTheEdge() {
        MoveResult result = service.apply(level, PlayerType.MACHINE, new Move('E', Direction.DOWN, 1));

        assertTrue(result.exited());
    }

    @Test
    void testLegalMovesShouldIncludeExitOnlyWhenPathIsClear() {
        List<Move> blocked = service.legalMoves(level, PlayerType.HUMAN, 'A');
        List<Move> clear = service.legalMoves(level.withBoard(level.board().without('C')), PlayerType.HUMAN, 'A');

        assertEquals(List.of(new Move('A', Direction.RIGHT, 1)), blocked);
        assertTrue(clear.contains(new Move('A', Direction.RIGHT, 5)));
        assertEquals(5, clear.size());
    }

    @Test
    void testLegalMovesShouldCoverEveryVehicle() {
        List<Move> moves = service.legalMoves(level, PlayerType.HUMAN);

        assertTrue(moves.stream().anyMatch(move -> move.vehicleId() == 'A'));
        assertTrue(moves.stream().anyMatch(move -> move.vehicleId() == 'C'));
        assertTrue(moves.stream().anyMatch(move -> move.vehicleId() == 'E'));
        assertTrue(moves.stream().noneMatch(move -> move.vehicleId() == 'D'));
    }
}
