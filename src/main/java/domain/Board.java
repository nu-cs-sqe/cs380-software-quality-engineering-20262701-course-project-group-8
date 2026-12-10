package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Board {

    private static final int DESERT_NUMBER_DISC = 0;
    private static final int BOARD_RADIUS = 2;
    private static final List<HexCoordinate> AXIAL_LAYOUT = HexCoordinate.ring(BOARD_RADIUS);
    private static final int[][] AXIAL_DIRECTIONS = {
        {1, 0},
        {1, -1},
        {0, -1},
        {-1, 0},
        {-1, 1},
        {0, 1}
    };

    private static final List<TerrainType> TERRAIN = List.of(
        TerrainType.FORESTS,
        TerrainType.FORESTS,
        TerrainType.FORESTS,
        TerrainType.FORESTS,

        TerrainType.HILLS,
        TerrainType.HILLS,
        TerrainType.HILLS,

        TerrainType.MOUNTAINS,
        TerrainType.MOUNTAINS,
        TerrainType.MOUNTAINS,

        TerrainType.FIELDS,
        TerrainType.FIELDS,
        TerrainType.FIELDS,
        TerrainType.FIELDS,

        TerrainType.PASTURES,
        TerrainType.PASTURES,
        TerrainType.PASTURES,
        TerrainType.PASTURES,

        TerrainType.DESERTS
    );

    private static final List<Integer> NUMBER_DISCS = List.of(
        2, 3, 3, 4, 4, 5, 5, 6, 6,
        8, 8, 9, 9, 10, 10, 11, 11, 12
    );

    private final List<Hex> hexes;
    private final Map<HexCoordinate, Hex> hexesByCoordinate;
    private final List<Vertex> vertices;
    private final List<Harbor> harbors;
    private final List<Edge> edges;
    private final Map<Vertex, List<Hex>> hexesByVertex;
    private final Map<Hex, List<Hex>> neighborsByHex;
    private final Map<Hex, List<Vertex>> verticesByHex;
    private final Map<Vertex, List<Vertex>> adjacentByVertex;
    private final Random random;

    public Board() {
        this(new Random());
    }

    public Board(Random random) {
        this.random = random;
        this.hexes = new ArrayList<>();
        this.hexesByCoordinate = new LinkedHashMap<>();
        this.vertices = new ArrayList<>();
        this.edges = new ArrayList<>();
        this.hexesByVertex = new LinkedHashMap<>();
        this.neighborsByHex = new LinkedHashMap<>();
        this.verticesByHex = new LinkedHashMap<>();
        this.adjacentByVertex = new LinkedHashMap<>();
        
        initializeBoard();

        this.harbors = HarborGenerator.generate(this);
    }

    private void initializeBoard() {
        List<TerrainType> terrains = new ArrayList<>(TERRAIN);
        List<Integer> numberDiscs = new ArrayList<>(NUMBER_DISCS);

        Collections.shuffle(terrains, random);
        Collections.shuffle(numberDiscs, random);

        int numberIndex = 0;

        for (int i = 0; i < AXIAL_LAYOUT.size(); i++) {
            TerrainType terrain = terrains.get(i);
            HexCoordinate coordinate = AXIAL_LAYOUT.get(i);
            int numberDisc;

            if (terrain == TerrainType.DESERTS) {
                numberDisc = DESERT_NUMBER_DISC;
            } else {
                numberDisc = numberDiscs.get(numberIndex);
                numberIndex++;
            }

            Hex hex = new Hex(terrain, numberDisc, coordinate);
            hexes.add(hex);
            hexesByCoordinate.put(coordinate, hex);
        }
        buildTopology();
    }

    private void buildTopology() {
        Map<Vertex, Vertex> knownVertices = new LinkedHashMap<>();
        Map<Edge, Edge> knownEdges = new LinkedHashMap<>();

        for (Hex hex : hexes) {
            List<Vertex> corners = cornersOf(hex, knownVertices);
            verticesByHex.put(hex, Collections.unmodifiableList(corners));
            attachHexToCorners(hex, corners);
            addHexEdges(corners, knownEdges);
            neighborsByHex.put(hex, findNeighbors(hex));
        }

        vertices.addAll(knownVertices.keySet());
        edges.addAll(knownEdges.keySet());
        freezeVertexHexes();
        recordAdjacency();
    }

    private List<Vertex> cornersOf(Hex hex, Map<Vertex, Vertex> knownVertices) {
        List<Vertex> corners = new ArrayList<>();
        HexCoordinate origin = hex.getCoordinate();

        for (int corner = 0; corner < AXIAL_DIRECTIONS.length; corner++) {
            Vertex vertex = new Vertex(
                    origin,
                    neighborCoordinate(origin, corner),
                    neighborCoordinate(origin, corner + 1));
            Vertex canonical = knownVertices.putIfAbsent(vertex, vertex);
            corners.add(canonical == null ? vertex : canonical);
        }

        return corners;
    }

    private void attachHexToCorners(Hex hex, List<Vertex> corners) {
        for (Vertex corner : corners) {
            List<Hex> touching = hexesByVertex.computeIfAbsent(corner, key -> new ArrayList<>());
            if (!touching.contains(hex)) {
                touching.add(hex);
            }
        }
    }
    
    private void addHexEdges(List<Vertex> corners, Map<Edge, Edge> knownEdges) {
        for (int corner = 0; corner < corners.size(); corner++) {
            Vertex start = corners.get(corner);
            Vertex end = corners.get((corner + 1) % corners.size());
            Edge edge = new Edge(start, end);
            knownEdges.putIfAbsent(edge, edge);
        }
    }

    private static HexCoordinate neighborCoordinate(HexCoordinate origin, int direction) {
        int index = Math.floorMod(direction, AXIAL_DIRECTIONS.length);
        int[] offset = AXIAL_DIRECTIONS[index];
        return new HexCoordinate(origin.getQ() + offset[0], origin.getR() + offset[1]);
    }

    public List<Hex> getHexes() {
        return Collections.unmodifiableList(hexes);
    }

    public Hex getHex(int index) {
        return hexes.get(index);
    }

    public Hex getHex(HexCoordinate coordinate) {
        return hexesByCoordinate.get(coordinate);
    }

    public List<Vertex> getVertices() {
        return Collections.unmodifiableList(vertices);
    }

    public List<Edge> getEdges() {
        return Collections.unmodifiableList(edges);
    }

    public List<Hex> getHexesAt(Vertex vertex) {
        requireBoardVertex(vertex);
        return hexesByVertex.get(vertex);
    }

    public List<Vertex> getVerticesAt(Hex hex) {
        requireBoardHex(hex);
        return verticesByHex.get(hex);
    }

    public List<Vertex> getAdjacentVertices(Vertex vertex) {
        requireBoardVertex(vertex);
        return adjacentByVertex.get(vertex);
    }

    private void requireBoardVertex(Vertex vertex) {
        if (vertex == null || !hexesByVertex.containsKey(vertex)) {
            throw new IllegalArgumentException("Error: Vertex does not belong to this board");
        }
    }

    private void requireBoardHex(Hex hex) {
        if (hex == null || !hexes.contains(hex)) {
            throw new IllegalArgumentException("Error: Hex does not belong to this board");
        }
    }

    public List<Hex> getNeighbors(Hex hex) {
        if (hex == null || !hexes.contains(hex)) {
            throw new IllegalArgumentException("Error: Hex does not belong to this board");
        }
        return neighborsByHex.get(hex);
    }

    private List<Hex> findNeighbors(Hex hex) {
        List<Hex> neighbors = new ArrayList<>();
        HexCoordinate origin = hex.getCoordinate();

        for (int[] offset : AXIAL_DIRECTIONS) {
            HexCoordinate neighborCoordinate = new HexCoordinate(
                    origin.getQ() + offset[0], origin.getR() + offset[1]);
            Hex neighbor = hexesByCoordinate.get(neighborCoordinate);
            if (neighbor != null) {
                neighbors.add(neighbor);
            }
        }

        return Collections.unmodifiableList(neighbors);
    }

    private void freezeVertexHexes() {
        for (Vertex vertex : vertices) {
            hexesByVertex.put(vertex, Collections.unmodifiableList(hexesByVertex.get(vertex)));
        }
    }

    private void recordAdjacency() {
        for (Vertex vertex : vertices) {
            adjacentByVertex.put(vertex, new ArrayList<>());
        }

        for (Edge edge : edges) {
            List<Vertex> endpoints = edge.getEndpoints();
            adjacentByVertex.get(endpoints.get(0)).add(endpoints.get(1));
            adjacentByVertex.get(endpoints.get(1)).add(endpoints.get(0));
        }

        for (Vertex vertex : vertices) {
            adjacentByVertex.put(vertex,
                    Collections.unmodifiableList(adjacentByVertex.get(vertex)));
        }
    }

    public int getNumberOfHexes() {
        return hexes.size();
    }

    public Hex getRobberHex() {
        for (Hex hex : hexes) {
            if (hex.hasRobber()) {
                return hex;
            }
        }

        throw new IllegalStateException("Error: No hex currently has the robber");
    }

    public void moveRobber(Hex targetHex) {
        validateRobberMove(targetHex);

        Hex currentHex = getRobberHex();
        currentHex.setRobber(false);
        targetHex.setRobber(true);
    }

    private void validateRobberMove(Hex targetHex) {
        if (!hexes.contains(targetHex)) {
            throw new IllegalArgumentException("Error: Target hex does not belong to this board");
        }

        if (getRobberHex() == targetHex) {
            throw new IllegalArgumentException("Error: Robber must move to a different hex");
        }
    }

    public List<Hex> getHexesProducingResource(int diceRoll) {
        List<Hex> producingHexes = new ArrayList<>();

        for (Hex hex : hexes) {
            if (hex.producesResource(diceRoll)) {
                producingHexes.add(hex);
            }
        }

        return Collections.unmodifiableList(producingHexes);
    }

    public List<Harbor> getHarbors() {
        return List.copyOf(harbors);
    }
}