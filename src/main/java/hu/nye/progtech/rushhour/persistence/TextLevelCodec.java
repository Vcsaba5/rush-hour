package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Goal;
import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Pálya szöveges formátumának olvasása és írása.
 *
 * <p>Formátum: az első sor a sorok és oszlopok száma, utána soronként a rács ('.' az üres mező, A-Z betű a jármű),
 * végül a két játékos célja ({@code HUMAN A RIGHT}, {@code MACHINE B LEFT}). A '#' kezdetű sorok megjegyzések.
 */
public class TextLevelCodec {

    private static final Logger LOGGER = LoggerFactory.getLogger(TextLevelCodec.class);
    private static final char EMPTY = '.';

    /**
     * Beolvas egy pályát fájlból.
     *
     * @param path a fájl útvonala
     * @return a pálya
     */
    public Level read(Path path) {
        try {
            LOGGER.info("Pálya beolvasása: {}", path);
            return parse(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new GameStorageException("A fájl nem olvasható: " + path, e);
        }
    }

    /**
     * Kiír egy pályát fájlba.
     *
     * @param level a pálya
     * @param path  a fájl útvonala
     */
    public void write(Level level, Path path) {
        try {
            LOGGER.info("Pálya kiírása: {}", path);
            Files.writeString(path, format(level), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new GameStorageException("A fájl nem írható: " + path, e);
        }
    }

    /**
     * Szövegből pályát épít.
     *
     * @param text a pálya szöveges leírása
     * @return a pálya
     */
    public Level parse(String text) {
        List<String> lines = text.lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();
        try {
            return parseLines(lines);
        } catch (IllegalArgumentException e) {
            throw new GameStorageException("Hibás pályaleírás: " + e.getMessage(), e);
        }
    }

    /**
     * A pálya szöveges alakja.
     *
     * @param level a pálya
     * @return a szöveg, amit a {@link #parse(String)} vissza tud olvasni
     */
    public String format(Level level) {
        Board board = level.board();
        char[][] grid = new char[board.rows()][board.cols()];
        for (char[] row : grid) {
            java.util.Arrays.fill(row, EMPTY);
        }
        for (Vehicle vehicle : board.vehicles()) {
            for (Position cell : vehicle.cells()) {
                grid[cell.row()][cell.col()] = vehicle.id();
            }
        }
        StringBuilder text = new StringBuilder("# Rush Hour pálya\n");
        text.append(board.rows()).append(' ').append(board.cols()).append('\n');
        for (char[] row : grid) {
            text.append(new String(row)).append('\n');
        }
        for (PlayerType player : PlayerType.values()) {
            Goal goal = level.goal(player);
            text.append(player).append(' ').append(goal.vehicleId()).append(' ')
                    .append(goal.exitDirection()).append('\n');
        }
        return text.toString();
    }

    private Level parseLines(List<String> lines) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("üres leírás");
        }
        String[] size = lines.get(0).split("\\s+");
        if (size.length != 2) {
            throw new IllegalArgumentException("az első sor '<sorok> <oszlopok>' kell legyen");
        }
        int rows = Integer.parseInt(size[0]);
        int cols = Integer.parseInt(size[1]);
        if (lines.size() < 1 + rows) {
            throw new IllegalArgumentException("kevesebb rácssor van, mint " + rows);
        }
        List<String> grid = lines.subList(1, 1 + rows);
        for (String row : grid) {
            if (row.length() != cols) {
                throw new IllegalArgumentException("a(z) '" + row + "' sor hossza nem " + cols);
            }
        }
        Board board = new Board(rows, cols, buildVehicles(grid));
        Map<PlayerType, Goal> goals = new EnumMap<>(PlayerType.class);
        for (String line : lines.subList(1 + rows, lines.size())) {
            String[] parts = line.split("\\s+");
            if (parts.length != 3 || parts[1].length() != 1) {
                throw new IllegalArgumentException("hibás cél sor: " + line);
            }
            Direction direction = Direction.parse(parts[2])
                    .orElseThrow(() -> new IllegalArgumentException("ismeretlen irány: " + parts[2]));
            goals.put(PlayerType.valueOf(parts[0].toUpperCase()), new Goal(parts[1].charAt(0), direction));
        }
        return new Level(board, goals);
    }

    private List<Vehicle> buildVehicles(List<String> grid) {
        Map<Character, List<Position>> cellsById = new LinkedHashMap<>();
        for (int row = 0; row < grid.size(); row++) {
            for (int col = 0; col < grid.get(row).length(); col++) {
                char symbol = grid.get(row).charAt(col);
                if (symbol == EMPTY) {
                    continue;
                }
                if (symbol < 'A' || symbol > 'Z') {
                    throw new IllegalArgumentException("érvénytelen karakter a rácsban: '" + symbol + "'");
                }
                cellsById.computeIfAbsent(symbol, key -> new ArrayList<>()).add(new Position(row, col));
            }
        }
        List<Vehicle> vehicles = new ArrayList<>();
        cellsById.forEach((id, cells) -> vehicles.add(toVehicle(id, cells)));
        return vehicles;
    }

    private Vehicle toVehicle(char id, List<Position> cells) {
        Position first = cells.get(0);
        boolean horizontal = true;
        boolean vertical = true;
        for (int i = 0; i < cells.size(); i++) {
            horizontal &= cells.get(i).row() == first.row() && cells.get(i).col() == first.col() + i;
            vertical &= cells.get(i).col() == first.col() && cells.get(i).row() == first.row() + i;
        }
        if (cells.size() < Vehicle.MIN_LENGTH || !(horizontal || vertical)) {
            throw new IllegalArgumentException("a(z) " + id + " jármű nem egybefüggő, egyenes, legalább 2 hosszú");
        }
        return new Vehicle(id, first, cells.size(), horizontal ? Orientation.HORIZONTAL : Orientation.VERTICAL);
    }
}
