package hu.nye.progtech.rushhour.model;

/**
 * A két játékos típusa.
 */
public enum PlayerType {
    /** A humán játékos, ő kezd. */
    HUMAN,
    /** A gépi ellenfél. */
    MACHINE;

    /**
     * Az ellenfél típusa.
     *
     * @return a másik játékos
     */
    public PlayerType opponent() {
        return this == HUMAN ? MACHINE : HUMAN;
    }
}
