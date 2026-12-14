package hu.nye.progtech.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

class DirectionTest {

    @ParameterizedTest
    @CsvSource({"U,UP", "d,DOWN", "L,LEFT", "r,RIGHT", "up,UP", "Down,DOWN", "LEFT,LEFT", " right ,RIGHT"})
    void testParseShouldReturnDirectionWhenTextIsValid(String text, Direction expected) {
        // Given - When
        var result = Direction.parse(text);
        // Then
        assertEquals(expected, result.orElseThrow());
    }

    @ParameterizedTest
    @CsvSource({"X", "upp", "''", "12"})
    void testParseShouldReturnEmptyWhenTextIsInvalid(String text) {
        assertTrue(Direction.parse(text).isEmpty());
    }

    @Test
    void testParseShouldReturnEmptyWhenTextIsNull() {
        assertTrue(Direction.parse(null).isEmpty());
    }

    @Test
    void testDirectionShouldExposeOrientationAndDeltas() {
        assertEquals(Orientation.VERTICAL, Direction.UP.orientation());
        assertEquals(Orientation.HORIZONTAL, Direction.RIGHT.orientation());
        assertEquals(-1, Direction.UP.rowDelta());
        assertEquals(1, Direction.RIGHT.colDelta());
        assertEquals("balra", Direction.LEFT.label());
        assertEquals('D', Direction.DOWN.symbol());
    }

    @Test
    void testOpponentShouldReturnTheOtherPlayer() {
        assertEquals(PlayerType.MACHINE, PlayerType.HUMAN.opponent());
        assertEquals(PlayerType.HUMAN, PlayerType.MACHINE.opponent());
    }
}
