package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.service.DefaultLevel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class XmlGameCodecTest {

    private final XmlGameCodec codec = new XmlGameCodec();

    @Test
    void testWriteAndReadShouldRestoreTheSameGame(@TempDir Path dir) {
        SavedGame game = new SavedGame(DefaultLevel.create(), PlayerType.MACHINE, "Teszt Elek");
        Path file = dir.resolve("save.xml");

        codec.write(game, file);

        assertEquals(game, codec.read(file));
    }

    @Test
    void testReadShouldThrowWhenFileIsMissing(@TempDir Path dir) {
        assertThrows(GameStorageException.class, () -> codec.read(dir.resolve("nincs.xml")));
    }

    @Test
    void testReadShouldThrowWhenXmlIsMalformed(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("rossz.xml"), "<savedGame><board");

        assertThrows(GameStorageException.class, () -> codec.read(file));
    }

    @Test
    void testReadShouldThrowWhenStructureIsUnknown(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("masik.xml"), "<other/>");

        assertThrows(GameStorageException.class, () -> codec.read(file));
    }

    @Test
    void testReadShouldThrowWhenContentViolatesRules(@TempDir Path dir) throws IOException {
        String xml = "<savedGame player='X' turn='HUMAN'><board rows='1' cols='2'>"
                + "<vehicle id='A' row='0' col='1' length='2' orientation='HORIZONTAL'/></board></savedGame>";
        Path file = Files.writeString(dir.resolve("kilog.xml"), xml);

        assertThrows(GameStorageException.class, () -> codec.read(file));
    }

    @Test
    void testReadShouldRejectDoctypeDeclarations(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("xxe.xml"),
                "<!DOCTYPE savedGame [<!ENTITY x 'y'>]><savedGame/>");

        assertThrows(GameStorageException.class, () -> codec.read(file));
    }

    @Test
    void testWriteShouldThrowWhenTargetIsNotWritable(@TempDir Path dir) {
        SavedGame game = new SavedGame(DefaultLevel.create(), PlayerType.HUMAN, "X");

        assertThrows(GameStorageException.class, () -> codec.write(game, dir));
    }
}
