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
    private final Random random;

    public Board() {
        this(new Random());
    }

    public Board(Random random) {
        this.random = random;
        this.hexes = new ArrayList<>();
        this.hexesByCoordinate = new LinkedHashMap<>();

        initializeBoard();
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
}