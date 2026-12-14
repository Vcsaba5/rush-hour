package hu.nye.progtech.rushhour.persistence;

/**
 * Jelzi, hogy egy pálya vagy mentés beolvasása, illetve kiírása nem sikerült.
 */
public class GameStorageException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public GameStorageException(String message) {
        super(message);
    }

    public GameStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
