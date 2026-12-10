package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    // TC3
    @Test
    public void getResource_forests_returnsLumber() {
        assertEquals(ResourceType.LUMBER, TerrainType.FORESTS.getResource());
    }

    // TC4
    @Test
    public void getResource_hills_returnsBrick() {
        assertEquals(ResourceType.BRICK, TerrainType.HILLS.getResource());
    }

    // TC5
    @Test
    public void getResource_mountains_returnsOre() {
        assertEquals(ResourceType.ORE, TerrainType.MOUNTAINS.getResource());
    }

    // TC6
    @Test
    public void getResource_fields_returnsGrain() {
        assertEquals(ResourceType.GRAIN, TerrainType.FIELDS.getResource());
    }

    // TC7
    @Test
    public void getResource_pastures_returnsWool() {
        assertEquals(ResourceType.WOOL, TerrainType.PASTURES.getResource());
    }

    // TC8
    @Test
    public void getResource_deserts_throwsIllegalStateException() {
        assertThrows(IllegalStateException.class, TerrainType.DESERTS::getResource);
    }
}
