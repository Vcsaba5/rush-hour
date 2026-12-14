package hu.nye.progtech.rushhour.persistence;

/**
 * Egy játékos neve és megnyert játszmáinak száma.
 *
 * @param name a játékos neve
 * @param wins a győzelmek száma
 */
public record PlayerScore(String name, int wins) {
}
