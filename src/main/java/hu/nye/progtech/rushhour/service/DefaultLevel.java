package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.persistence.TextLevelCodec;

/**
 * A beégetett, alapértelmezett 6x12-es pálya, ami akkor indul, ha nincs érvényes bemeneti fájl.
 */
public final class DefaultLevel {

    /** Az alapértelmezett pálya szöveges leírása. */
    public static final String TEXT = String.join("\n",
            "6 12",
            "..C..EE.....",
            "..C.........",
            "AA.D....F...",
            "...D....FBB.",
            ".GGD....F..H",
            ".....II....H",
            "HUMAN A RIGHT",
            "MACHINE B LEFT",
            "");

    private DefaultLevel() {
    }

    /**
     * Elkészíti az alapértelmezett pályát.
     *
     * @return a pálya
     */
    public static Level create() {
        return new TextLevelCodec().parse(TEXT);
    }
}
