package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.PlayerType;

/**
 * Egy folyamatban lévő játék mentett állapota.
 *
 * @param level      a pálya az aktuális táblaállással
 * @param turn       a soron következő játékos
 * @param playerName a humán játékos neve
 */
public record SavedGame(Level level, PlayerType turn, String playerName) {
}
