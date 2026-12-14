package hu.nye.progtech.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BoardTest {

    /*
     * 4 sor x 5 oszlop:
     *   A A . B .
     *   . . . B .
     *   . C . . .
     *   . C . . .
     */
    private static final Vehicle A = new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL);
    private static final Vehicle B = new Vehicle('B', new Position(0, 3), 2, Orientation.VERTICAL);
    private static final Vehicle C = new Vehicle('C', new Position(2, 1), 2, Orientation.VERTICAL);

    private final Board board = new Board(4, 5, List.of(A, B, C));

    @Test
    void testFreeStepsShouldStopAtOtherVehicle() {
        assertEquals(1, board.freeSteps('A', Direction.RIGHT));
        assertEquals(0, board.freeSteps('A', Direction.LEFT));
        assertEquals(1, board.freeSteps('C', Direction.UP));
    }

    @Test
    void testFreeStepsShouldStopAtBoardEdge() {
        assertEquals(2, board.freeSteps('B', Direction.DOWN));
        assertEquals(0, board.freeSteps('C', Direction.DOWN));
        assertEquals(0, board.freeSteps('B', Direction.UP));
    }

    @Test
    void testDistanceToEdgeShouldIgnoreOtherVehicles() {
        assertEquals(3, board.distanceToEdge('A', Direction.RIGHT));
        assertEquals(2, board.distanceToEdge('C', Direction.UP));
        assertEquals(2, board.distanceToEdge('B', Direction.DOWN));
        assertEquals(0, board.distanceToEdge('B', Direction.UP));
    }

    @Test
    void testWithMovedShouldReturnNewBoardAndKeepOriginalUnchanged() {
        Board moved = board.withMoved('A', Direction.RIGHT, 1);

        assertEquals(new Position(0, 1), moved.vehicle('A').orElseThrow().start());
        assertEquals(new Position(0, 0), board.vehicle('A').orElseThrow().start());
    }

    @Test
    void testWithMovedShouldThrowWhenPathIsBlocked() {
        assertThrows(IllegalArgumentException.class, () -> board.withMoved('A', Direction.RIGHT, 2));
    }

    @Test
    void testWithoutShouldRemoveVehicle() {
        Board result = board.without('C');

        assertTrue(result.vehicle('C').isEmpty());
        assertEquals(2, result.vehicles().size());
        assertThrows(IllegalArgumentException.class, () -> board.without('Z'));
    }

    @Test
    void testPossibleMovesShouldListEveryReachableSlide() {
        List<Move> moves = board.possibleMoves('B');

        assertEquals(List.of(new Move('B', Direction.DOWN, 1), new Move('B', Direction.DOWN, 2)), moves);
    }

    @Test
    void testVehicleAtShouldFindVehicleOrEmpty() {
        assertEquals('B', board.vehicleAt(new Position(1, 3)).orElseThrow().id());
        assertTrue(board.vehicleAt(new Position(3, 4)).isEmpty());
    }

    @Test
    void testContainsShouldCheckBounds() {
        assertTrue(board.contains(new Position(3, 4)));
        assertFalse(board.contains(new Position(4, 0)));
        assertFalse(board.contains(new Position(0, -1)));
    }

    @Test
    void testConstructorShouldThrowWhenVehicleOverlapsOrIsOutside() {
        Vehicle overlapping = new Vehicle('D', new Position(0, 1), 2, Orientation.HORIZONTAL);
        Vehicle outside = new Vehicle('D', new Position(0, 4), 2, Orientation.HORIZONTAL);
        Vehicle duplicate = new Vehicle('A', new Position(3, 3), 2, Orientation.HORIZONTAL);

        assertThrows(IllegalArgumentException.class, () -> new Board(4, 5, List.of(A, overlapping)));
        assertThrows(IllegalArgumentException.class, () -> new Board(4, 5, List.of(outside)));
        assertThrows(IllegalArgumentException.class, () -> new Board(4, 5, List.of(A, duplicate)));
    }

    @Test
    void testConstructorShouldThrowWhenDimensionsAreInvalid() {
        assertThrows(IllegalArgumentException.class, () -> new Board(0, 5, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Board(100, 5, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Board(5, 0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Board(5, 27, List.of()));
    }

    @Test
    void testEqualsAndHashCodeShouldDependOnContent() {
        Board same = new Board(4, 5, List.of(C, B, A));
        Board different = new Board(4, 5, List.of(A, B));

        assertEquals(board, same);
        assertEquals(board.hashCode(), same.hashCode());
        assertNotEquals(board, different);
        assertNotEquals(board, "text");
        assertTrue(board.toString().contains("4x5"));
    }

    @Test
    void testLevelShouldValidateGoals() {
        Goal goalA = new Goal('A', Direction.RIGHT);
        Goal goalC = new Goal('C', Direction.DOWN);

        Level level = new Level(board, java.util.Map.of(PlayerType.HUMAN, goalA, PlayerType.MACHINE, goalC));

        assertEquals(goalA, level.goal(PlayerType.HUMAN));
        assertEquals(board.without('B'), level.withBoard(board.without('B')).board());
        assertThrows(IllegalArgumentException.class,
                () -> new Level(board, java.util.Map.of(PlayerType.HUMAN, goalA)));
        assertThrows(IllegalArgumentException.class, () -> new Level(board,
                java.util.Map.of(PlayerType.HUMAN, goalA, PlayerType.MACHINE, new Goal('Z', Direction.UP))));
        assertThrows(IllegalArgumentException.class, () -> new Level(board,
                java.util.Map.of(PlayerType.HUMAN, goalA, PlayerType.MACHINE, new Goal('C', Direction.LEFT))));
        assertThrows(IllegalArgumentException.class, () -> new Level(board,
                java.util.Map.of(PlayerType.HUMAN, goalA, PlayerType.MACHINE, new Goal('A', Direction.LEFT))));
    }
}
