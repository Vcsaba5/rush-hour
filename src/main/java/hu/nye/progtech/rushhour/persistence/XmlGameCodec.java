package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Goal;
import hu.nye.progtech.rushhour.model.Level;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Folyamatban lévő játék mentése és visszatöltése XML fájlból (a játék onnan folytatható, ahol abbamaradt).
 */
public class XmlGameCodec {

    private static final Logger LOGGER = LoggerFactory.getLogger(XmlGameCodec.class);

    /**
     * Kimenti a játékot XML fájlba.
     *
     * @param game a mentendő játék
     * @param path a fájl útvonala
     */
    public void write(SavedGame game, Path path) {
        try (OutputStream out = Files.newOutputStream(path)) {
            LOGGER.info("Játék mentése XML-be: {}", path);
            Document document = newBuilder().newDocument();
            document.appendChild(toElement(document, game));
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.transform(new DOMSource(document), new StreamResult(out));
        } catch (IOException | TransformerException e) {
            throw new GameStorageException("Az XML mentés nem sikerült: " + path, e);
        }
    }

    /**
     * Visszatölt egy korábban elmentett játékot.
     *
     * @param path a fájl útvonala
     * @return a mentett játék
     */
    public SavedGame read(Path path) {
        try (InputStream in = Files.newInputStream(path)) {
            LOGGER.info("Játék betöltése XML-ből: {}", path);
            Document document = newBuilder().parse(in);
            return fromElement(document.getDocumentElement());
        } catch (IOException | SAXException e) {
            throw new GameStorageException("Az XML betöltés nem sikerült: " + path, e);
        } catch (IllegalArgumentException e) {
            throw new GameStorageException("Hibás mentés: " + e.getMessage(), e);
        }
    }

    private Element toElement(Document document, SavedGame game) {
        Element root = document.createElement("savedGame");
        root.setAttribute("player", game.playerName());
        root.setAttribute("turn", game.turn().name());
        Board board = game.level().board();
        Element boardElement = document.createElement("board");
        boardElement.setAttribute("rows", String.valueOf(board.rows()));
        boardElement.setAttribute("cols", String.valueOf(board.cols()));
        for (Vehicle vehicle : board.vehicles()) {
            Element element = document.createElement("vehicle");
            element.setAttribute("id", String.valueOf(vehicle.id()));
            element.setAttribute("row", String.valueOf(vehicle.start().row()));
            element.setAttribute("col", String.valueOf(vehicle.start().col()));
            element.setAttribute("length", String.valueOf(vehicle.length()));
            element.setAttribute("orientation", vehicle.orientation().name());
            boardElement.appendChild(element);
        }
        root.appendChild(boardElement);
        for (PlayerType player : PlayerType.values()) {
            Goal goal = game.level().goal(player);
            Element element = document.createElement("goal");
            element.setAttribute("player", player.name());
            element.setAttribute("vehicle", String.valueOf(goal.vehicleId()));
            element.setAttribute("direction", goal.exitDirection().name());
            root.appendChild(element);
        }
        return root;
    }

    private SavedGame fromElement(Element root) {
        Element boardElement = (Element) root.getElementsByTagName("board").item(0);
        if (!"savedGame".equals(root.getTagName()) || boardElement == null) {
            throw new IllegalArgumentException("ismeretlen XML szerkezet");
        }
        List<Vehicle> vehicles = new ArrayList<>();
        NodeList vehicleNodes = boardElement.getElementsByTagName("vehicle");
        for (int i = 0; i < vehicleNodes.getLength(); i++) {
            Element element = (Element) vehicleNodes.item(i);
            vehicles.add(new Vehicle(
                    element.getAttribute("id").charAt(0),
                    new Position(intAttribute(element, "row"), intAttribute(element, "col")),
                    intAttribute(element, "length"),
                    Orientation.valueOf(element.getAttribute("orientation"))));
        }
        Board board = new Board(intAttribute(boardElement, "rows"), intAttribute(boardElement, "cols"), vehicles);
        Map<PlayerType, Goal> goals = new EnumMap<>(PlayerType.class);
        NodeList goalNodes = root.getElementsByTagName("goal");
        for (int i = 0; i < goalNodes.getLength(); i++) {
            Element element = (Element) goalNodes.item(i);
            goals.put(PlayerType.valueOf(element.getAttribute("player")),
                    new Goal(element.getAttribute("vehicle").charAt(0),
                            Direction.valueOf(element.getAttribute("direction"))));
        }
        return new SavedGame(new Level(board, goals), PlayerType.valueOf(root.getAttribute("turn")),
                root.getAttribute("player"));
    }

    private int intAttribute(Element element, String name) {
        return Integer.parseInt(element.getAttribute(name));
    }

    private DocumentBuilder newBuilder() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            return factory.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            throw new GameStorageException("Az XML feldolgozó nem hozható létre", e);
        }
    }
}
