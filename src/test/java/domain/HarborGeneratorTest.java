package domain;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.mock;
import static org.easymock.EasyMock.replay;
import static org.easymock.EasyMock.verify;
import static org.junit.jupiter.api.Assertions.*;

public class HarborGeneratorTest {

    // TC1
    @Test
    public void coastalEdges_standardBoard_returnsThirtyCoastalEdges() {
        Board board = new Board(new Random(42));

        Edge coastalEdge = new Edge(
            new Vertex(
                new HexCoordinate(2, 0),
                new HexCoordinate(3, 0),
                new HexCoordinate(3, -1)),
            new Vertex(
                new HexCoordinate(2, 0),
                new HexCoordinate(3, 0),
                new HexCoordinate(2, 1)));

        Edge interiorEdge = new Edge(
            new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(1, -1)),
            new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(0, 1)));

        List<Edge> coastalEdges =
            HarborGenerator.coastalEdges(board);

        assertEquals(30, coastalEdges.size());
        assertTrue(coastalEdges.contains(coastalEdge));
        assertFalse(coastalEdges.contains(interiorEdge));
    }

    // TC2
    @Test
    public void generate_standardBoard_returnsNineHarbors() {
        Board board = new Board(new Random(42));

        List<Harbor> harbors = HarborGenerator.generate(board);

        assertEquals(9, harbors.size());
    }

    // TC3
    @Test
    public void generate_allHarborsLocatedOnCoastalEdges() {
        Board board = new Board(new Random(42));

        List<Harbor> harbors = HarborGenerator.generate(board);

        assertEquals(9, harbors.size());

        for (Harbor harbor : harbors) {
            List<Vertex> endpoints = harbor.getEdge().getEndpoints();

            List<Hex> firstHexes =
                board.getHexesAt(endpoints.get(0));

            List<Hex> secondHexes =
                board.getHexesAt(endpoints.get(1));

            long sharedHexes = firstHexes.stream()
                .filter(secondHexes::contains)
                .count();

            assertEquals(1, sharedHexes);
        }
    }

    // TC4
    @Test
    public void generate_noHarborsShareEndpoints() {
        Board board = new Board(new Random(42));

        List<Harbor> harbors = HarborGenerator.generate(board);

        Set<Vertex> occupiedVertices = new HashSet<>();

        assertEquals(9, harbors.size());

        for (Harbor harbor : harbors) {
            for (Vertex vertex : harbor.getEdge().getEndpoints()) {
                assertTrue(occupiedVertices.add(vertex));
            }
        }

        assertEquals(18, occupiedVertices.size());
    }

    // TC5
    @Test
    public void generate_correctHarborTypeDistribution() {
        Board board = new Board(new Random(42));

        List<Harbor> harbors = HarborGenerator.generate(board);

        List<HarborType> types = harbors.stream()
            .map(Harbor::getType)
            .collect(java.util.stream.Collectors.toList());

        assertEquals(4, Collections.frequency(types, HarborType.GENERAL));
        assertEquals(1, Collections.frequency(types, HarborType.LUMBER));
        assertEquals(1, Collections.frequency(types, HarborType.BRICK));
        assertEquals(1, Collections.frequency(types, HarborType.ORE));
        assertEquals(1, Collections.frequency(types, HarborType.GRAIN));
        assertEquals(1, Collections.frequency(types, HarborType.WOOL));
    }

    @Test
    public void generate_noCoastalEdges_throwsIllegalStateException() {
        Board board = mock(Board.class);
        expect(board.getEdges()).andReturn(List.of());
        replay(board);

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> HarborGenerator.generate(board));

        assertEquals(
            "Error: Insufficient coastal edges for harbors",
            exception.getMessage());
        verify(board);
    }

    @Test
    public void constructor_isCallable() throws Exception {
        Constructor<HarborGenerator> constructor =
            HarborGenerator.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        constructor.newInstance();
    }
}