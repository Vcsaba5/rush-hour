package hu.nye.progtech.rushhour.model;

import java.util.Optional;

/**
 * Egy csúsztatás iránya a táblán.
 */
public enum Direction {
    /** Felfelé (a sorszám csökken). */
    UP(-1, 0, Orientation.VERTICAL, 'U', "fel"),
    /** Lefelé (a sorszám nő). */
    DOWN(1, 0, Orientation.VERTICAL, 'D', "le"),
    /** Balra (az oszlopszám csökken). */
    LEFT(0, -1, Orientation.HORIZONTAL, 'L', "balra"),
    /** Jobbra (az oszlopszám nő). */
    RIGHT(0, 1, Orientation.HORIZONTAL, 'R', "jobbra");

    private final int rowDelta;
    private final int colDelta;
    private final Orientation orientation;
    private final char symbol;
    private final String label;

    Direction(int rowDelta, int colDelta, Orientation orientation, char symbol, String label) {
        this.rowDelta = rowDelta;
        this.colDelta = colDelta;
        this.orientation = orientation;
        this.symbol = symbol;
        this.label = label;
    }

    public int rowDelta() {
        return rowDelta;
    }

    public int colDelta() {
        return colDelta;
    }

    public Orientation orientation() {
        return orientation;
    }

    public char symbol() {
        return symbol;
    }

    public String label() {
        return label;
    }

    /**
     * Szövegből irányt állít elő: egybetűs jelölést (U, D, L, R) vagy az angol nevet (up, down, left, right)
     * fogad el, kis- és nagybetűre érzéketlenül.
     *
     * @param text a beolvasott szöveg
     * @return a felismert irány, vagy üres, ha a szöveg nem értelmezhető
     */
    public static Optional<Direction> parse(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String normalized = text.strip().toUpperCase();
        for (Direction direction : values()) {
            boolean symbolMatches = normalized.length() == 1 && normalized.charAt(0) == direction.symbol;
            if (symbolMatches || direction.name().equals(normalized)) {
                return Optional.of(direction);
            }
        }
        return Optional.empty();
    }
}
