package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * A játéktábla: N sor, M oszlop és a rajta álló járművek. Immutable, a módosító műveletek új táblát adnak.
 */
public final class  Board {

    /** A sorok maximális száma. */
    public static final int MAX_ROWS = 99;
    /** Az oszlopok maximális száma (az oszlopokat az angol ábécé betűi jelölik). */
    public static final int MAX_COLS = 26;

    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles;

    /**
     * Létrehozza a táblát és ellenőrzi, hogy a járművek a táblán belül vannak és nem fedik egymást.
     *
     * @param rows     a sorok száma
     * @param cols     az oszlopok száma
     * @param vehicles a járművek
     */
    public Board(int rows, int cols, Collection<Vehicle> vehicles) {
        if (rows < 1 || rows > MAX_ROWS) {
            throw new IllegalArgumentException("A sorok száma 1 és " + MAX_ROWS + " között lehet: " + rows);
        }
        if (cols < 1 || cols > MAX_COLS) {
            throw new IllegalArgumentException("Az oszlopok száma 1 és " + MAX_COLS + " között lehet: " + cols);
        }
        this.rows = rows;
        this.cols = cols;
        Map<Character, Vehicle> byId = new TreeMap<>();
        Set<Position> occupied = new HashSet<>();
        for (Vehicle vehicle : vehicles) {
            if (byId.put(vehicle.id(), vehicle) != null) {
                throw new IllegalArgumentException("Az azonosító többször szerepel: " + vehicle.id());
            }
            for (Position cell : vehicle.cells()) {
                if (!contains(cell)) {
                    throw new IllegalArgumentException(
                            "A(z) " + vehicle.id() + " jármű kilóg a tábláról: " + cell);
                }
                if (!occupied.add(cell)) {
                    throw new IllegalArgumentException(
                            "A(z) " + vehicle.id() + " jármű átfed egy másikat: " + cell);
                }
            }
        }
        this.vehicles = Collections.unmodifiableMap(byId);
    }

    public int rows() {
        return rows;
    }

    public int cols() {
        return cols;
    }

    /**
     * A tábla járművei azonosító szerint rendezve.
     *
     * @return a járművek
     */
    public Collection<Vehicle> vehicles() {
        return vehicles.values();
    }

    /**
     * Jármű keresése azonosító alapján.
     *
     * @param id a jármű azonosítója
     * @return a jármű, ha létezik
     */
    public Optional<Vehicle> vehicle(char id) {
        return Optional.ofNullable(vehicles.get(id));
    }

    /**
     * A megadott mezőn álló jármű.
     *
     * @param position a mező
     * @return a jármű, ha van rajta
     */
    public Optional<Vehicle> vehicleAt(Position position) {
        return vehicles.values().stream()
                .filter(vehicle -> vehicle.cells().contains(position))
                .findFirst();
    }

    /**
     * Megmondja, hogy a mező a táblán belül van-e.
     *
     * @param position a mező
     * @return igaz, ha érvényes mező
     */
    public boolean contains(Position position) {
        return position.row() >= 0 && position.row() < rows && position.col() >= 0 && position.col() < cols;
    }

    /**
     * A jármű vezető mezője és a tábla széle közötti mezők száma az adott irányban.
     *
     * @param id        a jármű azonosítója
     * @param direction az irány
     * @return a távolság mezőben
     */
    public int distanceToEdge(char id, Direction direction) {
        Position lead = require(id).leadingCell(direction);
        return switch (direction) {
            case UP -> lead.row();
            case DOWN -> rows - 1 - lead.row();
            case LEFT -> lead.col();
            case RIGHT -> cols - 1 - lead.col();
        };
    }

    /**
     * Hány egybefüggő üres mezőt csúszhat a jármű az adott irányban.
     *
     * @param id        a jármű azonosítója
     * @param direction az irány
     * @return a szabad mezők száma
     */
    public int freeSteps(char id, Direction direction) {
        Position lead = require(id).leadingCell(direction);
        int limit = distanceToEdge(id, direction);
        int free = 0;
        while (free < limit && vehicleAt(lead.step(direction, free + 1)).isEmpty()) {
            free++;
        }
        return free;
    }

    /**
     * Elcsúsztat egy járművet.
     *
     * @param id        a jármű azonosítója
     * @param direction az irány
     * @param steps     a mezők száma
     * @return az új tábla
     */
    public Board withMoved(char id, Direction direction, int steps) {
        if (steps > freeSteps(id, direction)) {
            throw new IllegalArgumentException("Az út nem szabad: " + id + " " + direction + " " + steps);
        }
        List<Vehicle> updated = new ArrayList<>(vehicles.values());
        updated.replaceAll(vehicle -> vehicle.id() == id ? vehicle.moved(direction, steps) : vehicle);
        return new Board(rows, cols, updated);
    }

    /**
     * Eltávolít egy járművet a tábláról (például amikor kicsúszik a kijáraton).
     *
     * @param id a jármű azonosítója
     * @return az új tábla
     */
    public Board without(char id) {
        require(id);
        List<Vehicle> remaining = new ArrayList<>(vehicles.values());
        remaining.removeIf(vehicle -> vehicle.id() == id);
        return new Board(rows, cols, remaining);
    }

    /**
     * A jármű összes, a táblán belül maradó csúsztatása.
     *
     * @param id a jármű azonosítója
     * @return a lehetséges lépések
     */
    public List<Move> possibleMoves(char id) {
        Vehicle vehicle = require(id);
        List<Move> moves = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            if (direction.orientation() == vehicle.orientation()) {
                int free = freeSteps(id, direction);
                for (int steps = 1; steps <= free; steps++) {
                    moves.add(new Move(id, direction, steps));
                }
            }
        }
        return moves;
    }

    private Vehicle require(char id) {
        return vehicle(id).orElseThrow(() -> new IllegalArgumentException("Nincs ilyen jármű: " + id));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Board board)) {
            return false;
        }
        return rows == board.rows && cols == board.cols && vehicles.equals(board.vehicles);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(rows, cols, vehicles);
    }

    @Override
    public String toString() {
        return "Board{" + rows + "x" + cols + ", vehicles=" + vehicles.values() + '}';
    }
}
