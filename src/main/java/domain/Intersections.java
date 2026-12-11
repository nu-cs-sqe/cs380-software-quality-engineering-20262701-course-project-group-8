package domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Intersections {
    private final Set<Edge> roads;
    private final Map<Vertex, Building> vertexToBuilding;
    private static final String BUILDING_CANNOT_BE_NULL_MESSAGE = 
                            "Error: Building cannot be a null value";
    private static final String INVALID_BUILDING_TYPE_MESSAGE =
                            "Error: Roads must be placed on edges";
    private static final String EDGE_CANNOT_BE_NULL_MESSAGE = 
                            "Error: Edge cannot be a null value";
    private static final String VERTEX_CANNOT_BE_NULL_MESSAGE =
                            "Error: Vertex cannot be a null value";

    public Intersections() {
        this.roads = new HashSet<>();
        this.vertexToBuilding = new HashMap<>();
    }

    public void addBuilding(Vertex vertex, Building building) {
        Objects.requireNonNull(vertex, VERTEX_CANNOT_BE_NULL_MESSAGE);
        validateBuilding(building);

        vertexToBuilding.put(vertex, building);
    }

    public Building getBuilding(Vertex vertex) {
        Objects.requireNonNull(vertex, VERTEX_CANNOT_BE_NULL_MESSAGE);

        return vertexToBuilding.get(vertex);
    }

    private void validateBuilding(Building building) {
        Objects.requireNonNull(building, BUILDING_CANNOT_BE_NULL_MESSAGE);

        if (building == Building.ROAD) {
            throw new IllegalArgumentException(
                INVALID_BUILDING_TYPE_MESSAGE
            );
        }
    }

    public int getVertexBuildingCount(Building building) {
        validateBuilding(building);
        return getVertexBuildingLocations(building).size();
    }

    public List<Vertex> getVertexBuildingLocations(Building building) {
        validateBuilding(building);
        List<Vertex> locations = new ArrayList<>();

        for (Map.Entry<Vertex, Building> entry : vertexToBuilding.entrySet()) {
            if (entry.getValue() == building) {
                locations.add(entry.getKey());
            }
        }

        return locations;
    }

    public int getRoadCount() {
        return roads.size();
    }

    public void addRoad(Edge edge) {
        Objects.requireNonNull(edge, EDGE_CANNOT_BE_NULL_MESSAGE);
        roads.add(edge);
    }

    public List<Edge> getRoadLocations() {
        return new ArrayList<>(roads);
    }
}
