package domain;

import java.util.ArrayList;
import java.util.List;

public final class HarborGenerator {
    
    private HarborGenerator() {}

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
