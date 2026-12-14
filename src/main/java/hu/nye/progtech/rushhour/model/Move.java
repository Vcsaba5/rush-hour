package hu.nye.progtech.rushhour.model;

/**
 * Egy csúsztatási lépés: melyik járművet, merre és hány mezőt.
 *
 * @param vehicleId a jármű azonosítója
 * @param direction az irány
 * @param steps     a mezők száma (legalább 1)
 */
public record Move(char vehicleId, Direction direction, int steps) {

    /**
     * Ellenőrzi, hogy a lépés legalább egy mezőnyi és van iránya.
     */
    public Move {
        if (direction == null) {
            throw new IllegalArgumentException("Az irány megadása kötelező");
        }
        if (steps < 1) {
            throw new IllegalArgumentException("A lépésszámnak pozitívnak kell lennie: " + steps);
        }
    }
}
