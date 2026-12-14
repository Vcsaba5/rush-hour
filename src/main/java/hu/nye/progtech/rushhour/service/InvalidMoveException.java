package hu.nye.progtech.rushhour.service;

/**
 * Jelzi, hogy a kért lépés a szabályok szerint nem hajtható végre.
 */
public class InvalidMoveException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidMoveException(String message) {
        super(message);
    }
}
