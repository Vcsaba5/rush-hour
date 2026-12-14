package hu.nye.progtech.rushhour.model;

/**
 * Egy játékos célja: a céljárművével a tábla megadott szélén kell kicsúsznia.
 *
 * @param vehicleId     a céljármű ("Hero Car") azonosítója
 * @param exitDirection az irány, amerre a kijárat található
 */
public record Goal(char vehicleId, Direction exitDirection) {

    /**
     * Ellenőrzi, hogy a kijárat iránya meg van adva.
     */
    public Goal {
        if (exitDirection == null) {
            throw new IllegalArgumentException("A kijárat irányának megadása kötelező");
        }
    }
}
