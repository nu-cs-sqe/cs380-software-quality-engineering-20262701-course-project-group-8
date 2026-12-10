package domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TerrainTypeTest {

    // TC1
    @Test
    public void producesResource_forests_returnsTrue() {
        assertTrue(TerrainType.FORESTS.producesResource());
    }

    // TC2
    @Test
    public void producesResource_deserts_returnsFalse() {
        assertFalse(TerrainType.DESERTS.producesResource());
    }
}
