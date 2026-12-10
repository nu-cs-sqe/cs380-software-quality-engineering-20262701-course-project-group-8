package domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class HarborGenerator {

    private static final List<HarborType> HARBOR_TYPES = List.of(
        HarborType.GENERAL,
        HarborType.GENERAL,
        HarborType.GENERAL,
        HarborType.GENERAL,
        HarborType.LUMBER,
        HarborType.BRICK,
        HarborType.ORE,
        HarborType.GRAIN,
        HarborType.WOOL
    );
    
    private HarborGenerator() {}

    public static List<Harbor> generate(Board board) {
        List<Harbor> harbors = new ArrayList<>();
        Set<Vertex> occupiedVertices = new HashSet<>();

        for (Edge edge : coastalEdges(board)) {
            if (harbors.size() == HARBOR_TYPES.size()) {
                break;
            }

            if (edge.getEndpoints().stream()
                    .anyMatch(occupiedVertices::contains)) {
                continue;
            }

            HarborType type = HARBOR_TYPES.get(harbors.size());

            harbors.add(new Harbor(edge, type));
            occupiedVertices.addAll(edge.getEndpoints());
        }

        if (harbors.size() != HARBOR_TYPES.size()) {
            throw new IllegalStateException(
                "Error: Insufficient coastal edges for harbors");
        }

        return List.copyOf(harbors);
    } 

    public static List<Edge> coastalEdges(Board board) {
        List<Edge> coastalEdges = new ArrayList<>();

        for (Edge edge : board.getEdges()) {
            if (isCoastal(board, edge)) {
                coastalEdges.add(edge);
            }
        }

        return List.copyOf(coastalEdges);
    }

    private static boolean isCoastal(Board board, Edge edge) {
        List<Vertex> endpoints = edge.getEndpoints();

        List<Hex> firstHexes =
            board.getHexesAt(endpoints.get(0));
        List<Hex> secondHexes =
            board.getHexesAt(endpoints.get(1));

        int sharedHexes = 0;

        for (Hex hex : firstHexes) {
            if (secondHexes.contains(hex)) {
                sharedHexes++;
            }
        }

        return sharedHexes == 1;
    }
}
