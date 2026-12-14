package hu.nye.progtech.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleTest {

    private static final Vehicle HORIZONTAL = new Vehicle('A', new Position(2, 1), 3, Orientation.HORIZONTAL);
    private static final Vehicle VERTICAL = new Vehicle('B', new Position(0, 4), 2, Orientation.VERTICAL);

    @Test
    void testCellsShouldReturnConsecutiveCellsWhenHorizontal() {
        assertEquals(List.of(new Position(2, 1), new Position(2, 2), new Position(2, 3)), HORIZONTAL.cells());
    }

    @Test
    void testCellsShouldReturnConsecutiveCellsWhenVertical() {
        assertEquals(List.of(new Position(0, 4), new Position(1, 4)), VERTICAL.cells());
    }

    @Test
    void testLeadingCellShouldReturnFrontCellInMovingDirection() {
        assertEquals(new Position(2, 3), HORIZONTAL.leadingCell(Direction.RIGHT));
        assertEquals(new Position(2, 1), HORIZONTAL.leadingCell(Direction.LEFT));
        assertEquals(new Position(1, 4), VERTICAL.leadingCell(Direction.DOWN));
        assertEquals(new Position(0, 4), VERTICAL.leadingCell(Direction.UP));
    }

    @Test
    void testMovedShouldReturnShiftedVehicleWhenDirectionMatches() {
        assertEquals(new Vehicle('A', new Position(2, 3), 3, Orientation.HORIZONTAL),
                HORIZONTAL.moved(Direction.RIGHT, 2));
    }

    @Test
    void testMovedShouldThrowWhenDirectionDoesNotMatchOrientation() {
        assertThrows(IllegalArgumentException.class, () -> HORIZONTAL.moved(Direction.UP, 1));
        assertThrows(IllegalArgumentException.class, () -> VERTICAL.leadingCell(Direction.LEFT));
    }

    @Test
    void testConstructorShouldThrowWhenArgumentsAreInvalid() {
        Position origin = new Position(0, 0);
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('a', origin, 2, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('A', origin, 1, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('A', new Position(-1, 0), 2, Orientation.HORIZONTAL));
        assertThrows(NullPointerException.class, () -> new Vehicle('A', null, 2, Orientation.HORIZONTAL));
        assertThrows(NullPointerException.class, () -> new Vehicle('A', origin, 2, null));
    }

    @Test
    void testMoveAndGoalShouldRejectInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Move('A', Direction.UP, 0));
        assertThrows(IllegalArgumentException.class, () -> new Move('A', null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Goal('A', null));
    }

    @Test
    void testStepShouldReturnShiftedPosition() {
        assertEquals(new Position(3, 1), new Position(1, 1).step(Direction.DOWN, 2));
    }
}
