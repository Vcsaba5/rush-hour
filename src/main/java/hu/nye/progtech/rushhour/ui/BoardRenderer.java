package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.Arrays;

/**
 * A tábla szöveges megjelenítése: oszlopok betűkkel (a, b, c, ...), sorok számokkal (1, 2, 3, ...).
 */
public final class BoardRenderer {

    private static final char EMPTY = '.';

    private BoardRenderer() {
    }

    /**
     * Szöveggé alakítja a táblát.
     *
     * @param board a tábla
     * @return a többsoros szöveg
     */
    public static String render(Board board) {
        char[][] grid = new char[board.rows()][board.cols()];
        for (char[] row : grid) {
            Arrays.fill(row, EMPTY);
        }
        for (Vehicle vehicle : board.vehicles()) {
            for (Position cell : vehicle.cells()) {
                grid[cell.row()][cell.col()] = vehicle.id();
            }
        }
        StringBuilder text = new StringBuilder("    ");
        for (int col = 0; col < board.cols(); col++) {
            text.append((char) ('a' + col)).append(' ');
        }
        text.setLength(text.length() - 1);
        for (int row = 0; row < board.rows(); row++) {
            text.append('\n').append(String.format("%2d  ", row + 1));
            for (int col = 0; col < board.cols(); col++) {
                text.append(grid[row][col]).append(col < board.cols() - 1 ? " " : "");
            }
        }
        return text.toString();
    }
}
