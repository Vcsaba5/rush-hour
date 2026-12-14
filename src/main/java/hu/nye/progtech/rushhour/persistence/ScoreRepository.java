package hu.nye.progtech.rushhour.persistence;

import java.util.List;

/**
 * A játékosok győzelmeit tároló réteg.
 */
public interface ScoreRepository {

    /**
     * Felveszi a játékost 0 győzelemmel, ha még nem szerepel az adatbázisban.
     *
     * @param name a játékos neve
     */
    void registerPlayer(String name);

    /**
     * Eggyel növeli a játékos győzelmeinek számát (ha még nincs ilyen játékos, felveszi).
     *
     * @param name a játékos neve
     */
    void recordWin(String name);

    /**
     * A high score lista: a legtöbbet nyert játékosok csökkenő sorrendben.
     *
     * @param limit a legfeljebb visszaadott sorok száma
     * @return a lista
     */
    List<PlayerScore> topScores(int limit);
}
