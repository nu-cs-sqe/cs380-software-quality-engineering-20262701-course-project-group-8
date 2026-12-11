package domain;

import static org.easymock.EasyMock.anyObject;
import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.getCurrentArgument;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public final class GameTestFixtures {

    private GameTestFixtures() {}

    public static void completeSetupForTest(Game game) {
        if (game.getPhase() != GamePhase.SETUP) {
            throw new IllegalStateException(
                "Test game must be in SETUP");
        }

        try {
            Field setupField = Game.class.getDeclaredField("setup");
            setupField.setAccessible(true);
            Object setup = setupField.get(game);
            Field roundField = SetupRounds.class.getDeclaredField("round");
            roundField.setAccessible(true);
            roundField.setInt(setup, 2);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(
                "Unable to initialize test game", e);
        }

        game.completeSetup();
    }

    public static void stubBuildingQuery(Player player) {
        expect(player.hasBuildingAt(anyObject(Vertex.class)))
            .andStubAnswer(() -> {
                Vertex vertex = getCurrentArgument(0);
                return player.getSettlementLocations().contains(vertex)
                    || player.getCityLocations().contains(vertex);
            });
    }

    public static List<Vertex> boardPath(Board board, int roads) {
        for (Vertex start : board.getVertices()) {
            List<Vertex> path = new ArrayList<>(List.of(start));
            if (extendPath(board, path, roads + 1)) {
                return path;
            }
        }
        throw new AssertionError("Board has no simple path of " + roads + " roads");
    }

    public static void addRoadChain(Player player, List<Vertex> path) {
        for (int i = 1; i < path.size(); i++) {
            player.addRoad(pathRoad(path, i));
        }
    }

    public static Edge pathRoad(List<Vertex> path, int end) {
        return new Edge(path.get(end - 1), path.get(end));
    }

    private static boolean extendPath(Board board, List<Vertex> path, int size) {
        if (path.size() == size) {
            return true;
        }
        for (Vertex next : board.getAdjacentVertices(path.get(path.size() - 1))) {
            if (!path.contains(next)) {
                path.add(next);
                if (extendPath(board, path, size)) {
                    return true;
                }
                path.remove(path.size() - 1);
            }
        }
        return false;
    }
}
