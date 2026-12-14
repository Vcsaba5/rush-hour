package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Egy egydimenziós, rögzített tájolású jármű. Immutable: mozgatáskor új példány jön létre.
 *
 * @param id          a jármű azonosítója (A-Z)
 * @param start       a jármű bal felső mezője
 * @param length      a jármű hossza (legalább 2)
 * @param orientation a jármű tájolása
 */
public record Vehicle(char id, Position start, int length, Orientation orientation) {

    /** A legkisebb megengedett járműhossz. */
    public static final int MIN_LENGTH = 2;

    /**
     * Validálja a jármű adatait.
     */
    public Vehicle {
        if (id < 'A' || id > 'Z') {
            throw new IllegalArgumentException("A jármű azonosítója A-Z betű lehet: " + id);
        }
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(orientation, "orientation");
        if (length < MIN_LENGTH) {
            throw new IllegalArgumentException("A jármű hossza legalább " + MIN_LENGTH + " kell legyen: " + length);
        }
        if (start.row() < 0 || start.col() < 0) {
            throw new IllegalArgumentException("A jármű nem indulhat a táblán kívülről: " + start);
        }
    }

    /**
     * A jármű által elfoglalt mezők.
     *
     * @return a mezők a jármű elejétől a végéig
     */
    public List<Position> cells() {
        List<Position> cells = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            cells.add(orientation == Orientation.HORIZONTAL
                    ? new Position(start.row(), start.col() + i)
                    : new Position(start.row() + i, start.col()));
        }
        return cells;
    }

    /**
     * A jármű mozgás irányába eső első mezője.
     *
     * @param direction a mozgás iránya
     * @return a vezető mező
     */
    public Position leadingCell(Direction direction) {
        requireMatching(direction);
        List<Position> cells = cells();
        boolean forward = direction == Direction.DOWN || direction == Direction.RIGHT;
        return forward ? cells.get(length - 1) : cells.get(0);
    }

    /**
     * Az elmozgatott jármű.
     *
     * @param direction a mozgás iránya (a tájolással egyező tengelyen)
     * @param steps     a mezők száma
     * @return új, eltolt jármű
     */
    public Vehicle moved(Direction direction, int steps) {
        requireMatching(direction);
        return new Vehicle(id, start.step(direction, steps), length, orientation);
    }

    private void requireMatching(Direction direction) {
        if (direction.orientation() != orientation) {
            throw new IllegalArgumentException(
                    "A(z) " + id + " jármű nem mozoghat ebbe az irányba: " + direction);
        }
    }
}
