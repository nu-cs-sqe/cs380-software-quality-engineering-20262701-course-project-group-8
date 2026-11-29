package domain;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class Vertex implements Comparable<Vertex> {

    private static final String NULL_COORDINATE_MESSAGE =
            "Error: Hex coordinate cannot be null";

    private final HexCoordinate first;
    private final HexCoordinate second;
    private final HexCoordinate third;

    public Vertex(HexCoordinate first, HexCoordinate second, HexCoordinate third) {
        Objects.requireNonNull(first, NULL_COORDINATE_MESSAGE);
        Objects.requireNonNull(second, NULL_COORDINATE_MESSAGE);
        Objects.requireNonNull(third, NULL_COORDINATE_MESSAGE);

        HexCoordinate[] cells = new HexCoordinate[] {first, second, third};
        Arrays.sort(cells, Comparator.comparingInt(HexCoordinate::getQ)
                .thenComparingInt(HexCoordinate::getR));
        if (cells[0].equals(cells[1]) || cells[1].equals(cells[2])) {
            throw new IllegalArgumentException("Error: Vertex cells must be distinct");
        }

        this.first = cells[0];
        this.second = cells[1];
        this.third = cells[2];
    }

    public List<HexCoordinate> getCells() {
        return List.of(first, second, third);
    }

    @Override
    public int compareTo(Vertex other) {
        int firstCompare = compareCoordinate(first, other.first);
        if (firstCompare != 0) {
            return firstCompare;
        }
        int secondCompare = compareCoordinate(second, other.second);
        if (secondCompare != 0) {
            return secondCompare;
        }
        return compareCoordinate(third, other.third);
    }

    private static int compareCoordinate(HexCoordinate left, HexCoordinate right) {
        int qCompare = Integer.compare(left.getQ(), right.getQ());
        if (qCompare != 0) {
            return qCompare;
        }
        return Integer.compare(left.getR(), right.getR());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Vertex)) {
            return false;
        }
        Vertex other = (Vertex) obj;
        return first.equals(other.first)
                && second.equals(other.second)
                && third.equals(other.third);
    }

    @Override
    public int hashCode() {
        return Objects.hash(first, second, third);
    }
}
