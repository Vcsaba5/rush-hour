package hu.nye.progtech.rushhour.model;

/**
 * Egy mező koordinátája a táblán (0-tól indexelve).
 *
 * @param row a sor indexe
 * @param col az oszlop indexe
 */
public record Position(int row, int col) {

    /**
     * Az adott irányban, adott lépésszámmal eltolt pozíció.
     *
     * @param direction az eltolás iránya
     * @param steps     a lépések száma
     * @return az új pozíció
     */
    public Position step(Direction direction, int steps) {
        return new Position(row + direction.rowDelta() * steps, col + direction.colDelta() * steps);
    }
}
