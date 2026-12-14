package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

/**
 * Egyszerű gépi játékos: véletlenszerűen választ egy járművet, annak pedig egy véletlen lehetséges lépését.
 * Ha a kiválasztott járműnek nincs lépése, másik járművet választ.
 */
public class MachinePlayer {

    private final MoveService moveService;
    private final RandomGenerator random;

    /**
     * Létrehozza a gépi játékost.
     *
     * @param moveService a szabályokat ismerő szolgáltatás
     * @param random      a véletlenforrás (tesztben rögzíthető)
     */
    public MachinePlayer(MoveService moveService, RandomGenerator random) {
        this.moveService = moveService;
        this.random = random;
    }

    /**
     * Kiválaszt egy szabályos lépést.
     *
     * @param level  a pálya
     * @param player a gép által játszott játékos
     * @return a választott lépés, vagy üres, ha egyik járműnek sincs lépése
     */
    public Optional<Move> chooseMove(Level level, PlayerType player) {
        List<Character> ids = new ArrayList<>();
        for (Vehicle vehicle : level.board().vehicles()) {
            ids.add(vehicle.id());
        }
        Collections.shuffle(ids, random);
        for (char id : ids) {
            List<Move> moves = moveService.legalMoves(level, player, id);
            if (!moves.isEmpty()) {
                return Optional.of(moves.get(random.nextInt(moves.size())));
            }
        }
        return Optional.empty();
    }
}
