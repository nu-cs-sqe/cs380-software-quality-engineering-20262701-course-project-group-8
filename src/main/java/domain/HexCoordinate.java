package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HexCoordinate {

    private final int q;
    private final int r;

    public HexCoordinate(int q, int r) {
        this.q = q;
        this.r = r;
    }

    public int getQ() {
        return q;
    }

    public int getR() {
        return r;
    }

    public int getS() {
        return -q - r;
    }

    public static List<HexCoordinate> ring(int radius) {
        if (radius < 0) {
            throw new IllegalArgumentException("Error: Radius cannot be negative");
        }

        List<HexCoordinate> coordinates = new ArrayList<>();
        for (int q = -radius; q <= radius; q++) {
            int rMin = Math.max(-radius, -q - radius);
            int rMax = Math.min(radius, -q + radius);
            for (int r = rMin; r <= rMax; r++) {
                coordinates.add(new HexCoordinate(q, r));
            }
        }
        return Collections.unmodifiableList(coordinates);
    }
}
