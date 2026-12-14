package hu.nye.progtech.rushhour.persistence;

/**
 * Jelzi, hogy az adatbázis-művelet nem sikerült.
 */
public class ScoreStorageException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ScoreStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
