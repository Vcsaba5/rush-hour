package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.service.DefaultLevel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TextLevelCodecTest {

    private final TextLevelCodec codec = new TextLevelCodec();

    @Test
    void testParseShouldBuildLevelWhenTextIsValid() {
        Level level = codec.parse("# komment\n\n2 4\nAA.B\nCC.B\nHUMAN A RIGHT\nMACHINE B DOWN\n");

        assertEquals(2, level.board().rows());
        assertEquals(4, level.board().cols());
        assertEquals(new Vehicle('B', new Position(0, 3), 2, Orientation.VERTICAL), level.board().vehicle('B').get());
        assertEquals('B', level.goal(PlayerType.MACHINE).vehicleId());
        assertEquals(Direction.DOWN, level.goal(PlayerType.MACHINE).exitDirection());
    }

    @Test
    void testFormatShouldProduceTextThatParsesBackToTheSameLevel() {
        Level original = DefaultLevel.create();

        Level copy = codec.parse(codec.format(original));

        assertEquals(original, copy);
    }

    @Test
    void testDefaultLevelShouldBeSixByTwelve() {
        Level level = DefaultLevel.create();

        assertEquals(6, level.board().rows());
        assertEquals(12, level.board().cols());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "# csak komment",
        "6",
        "x y\nAA\nHUMAN A RIGHT",
        "2 4\nAA.B\nHUMAN A RIGHT",
        "2 4\nAA.\n..CB\nHUMAN A RIGHT\nMACHINE B DOWN",
        "1 4\nAa..\nHUMAN A RIGHT\nMACHINE B DOWN",
        "1 4\nA.A.\nHUMAN A RIGHT\nMACHINE B LEFT",
        "1 4\nA...\nHUMAN A RIGHT\nMACHINE B LEFT",
        "2 2\nAB\nAB\nHUMAN A DOWN\nMACHINE B UP\nEXTRA",
        "2 2\nAB\nAB\nHUMAN A DOWN\nMACHINE B SIDEWAYS",
        "2 2\nAB\nAB\nHUMAN A DOWN",
        "2 2\nAB\nAB\nROBOT A DOWN\nMACHINE B UP"
    })
    void testParseShouldThrowWhenTextIsInvalid(String text) {
        assertThrows(GameStorageException.class, () -> codec.parse(text));
    }

    @Test
    void testWriteAndReadShouldRoundTripThroughFile(@TempDir Path dir) {
        Path file = dir.resolve("level.txt");
        Level level = DefaultLevel.create();

        codec.write(level, file);

        assertEquals(level, codec.read(file));
    }

    @Test
    void testReadShouldThrowWhenFileIsMissing(@TempDir Path dir) {
        assertThrows(GameStorageException.class, () -> codec.read(dir.resolve("nincs.txt")));
    }

    @Test
    void testWriteShouldThrowWhenTargetIsNotWritable(@TempDir Path dir) throws IOException {
        Path directory = Files.createDirectory(dir.resolve("mappa"));

        assertThrows(GameStorageException.class, () -> codec.write(DefaultLevel.create(), directory));
    }
}
