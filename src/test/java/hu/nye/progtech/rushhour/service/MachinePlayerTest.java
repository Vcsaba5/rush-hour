package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyChar;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.persistence.TextLevelCodec;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;

class MachinePlayerTest {

    private final Level level = new TextLevelCodec().parse(String.join("\n",
            "3 5",
            "AAB..",
            "CCB..",
            "...DD",
            "HUMAN A RIGHT",
            "MACHINE C LEFT"));

    @Test
    void testChooseMoveShouldReturnLegalMoveWhenSomeVehicleCanMove() {
        MoveService moveService = new MoveService();
        MachinePlayer machine = new MachinePlayer(moveService, new Random(42));

        for (int i = 0; i < 50; i++) {
            Optional<Move> move = machine.chooseMove(level, PlayerType.MACHINE);
            assertTrue(move.isPresent());
            assertTrue(moveService.legalMoves(level, PlayerType.MACHINE).contains(move.get()));
        }
    }

    @Test
    void testChooseMoveShouldSkipVehiclesWithoutMoves() {
        MoveService moveService = mock(MoveService.class);
        Move expected = new Move('B', Direction.RIGHT, 1);
        when(moveService.legalMoves(any(Level.class), any(PlayerType.class), anyChar())).thenReturn(List.of());
        when(moveService.legalMoves(level, PlayerType.MACHINE, 'B')).thenReturn(List.of(expected));

        Optional<Move> move = new MachinePlayer(moveService, new Random(1)).chooseMove(level, PlayerType.MACHINE);

        assertEquals(Optional.of(expected), move);
        verify(moveService).legalMoves(level, PlayerType.MACHINE, 'B');
    }

    @Test
    void testChooseMoveShouldReturnEmptyWhenNothingCanMove() {
        MoveService moveService = mock(MoveService.class);
        when(moveService.legalMoves(any(Level.class), any(PlayerType.class), anyChar())).thenReturn(List.of());

        assertTrue(new MachinePlayer(moveService, new Random(1)).chooseMove(level, PlayerType.MACHINE).isEmpty());
    }
}
