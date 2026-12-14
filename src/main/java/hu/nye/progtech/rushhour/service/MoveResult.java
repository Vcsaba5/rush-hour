package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;

/**
 * Egy végrehajtott lépés eredménye.
 *
 * @param board  a lépés utáni tábla (kijutáskor a kicsúszott jármű már nincs rajta)
 * @param exited igaz, ha a játékos a céljárművét kivezette a kijáraton
 */
public record MoveResult(Board board, boolean exited) {
}
