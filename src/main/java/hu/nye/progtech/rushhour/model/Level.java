package hu.nye.progtech.rushhour.model;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Egy pálya: a tábla és a két játékos célja. Immutable.
 *
 * @param board a tábla
 * @param goals a játékosok céljai (mindkét játékosé kötelező)
 */
public record Level(Board board, Map<PlayerType, Goal> goals) {

    /**
     * Ellenőrzi, hogy mindkét játékosnak van célja, a céljárművek léteznek, különbözőek és a kijárat
     * iránya megfelel a tájolásuknak.
     */
    public Level {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(goals, "goals");
        goals = Map.copyOf(goals);
        Set<Character> heroes = new HashSet<>();
        for (PlayerType player : PlayerType.values()) {
            Goal goal = goals.get(player);
            if (goal == null) {
                throw new IllegalArgumentException("Hiányzó cél a(z) " + player + " játékosnál");
            }
            Vehicle hero = board.vehicle(goal.vehicleId()).orElseThrow(() ->
                    new IllegalArgumentException("A céljármű nincs a táblán: " + goal.vehicleId()));
            if (hero.orientation() != goal.exitDirection().orientation()) {
                throw new IllegalArgumentException("A(z) " + hero.id()
                        + " céljármű tájolása nem egyezik a kijárat irányával");
            }
            if (!heroes.add(hero.id())) {
                throw new IllegalArgumentException("A két játékosnak különböző céljárműve kell legyen");
            }
        }
    }

    /**
     * Egy játékos célja.
     *
     * @param player a játékos
     * @return a cél
     */
    public Goal goal(PlayerType player) {
        return goals.get(player);
    }

    /**
     * Ugyanez a pálya másik táblaállással.
     *
     * @param newBoard az új tábla
     * @return az új pálya
     */
    public Level withBoard(Board newBoard) {
        return new Level(newBoard, goals);
    }
}
