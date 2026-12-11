package backend;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class PropRegistryTest {

    @Test
    public void laneCategoryIsEmpty() {
        assertThrows(NoSuchElementException.class,
                () -> PropRegistry.getRandom(PropRegistry.Category.LANE));
    }

    @Test
    public void grassMakesBush() {
        GameObject prop = PropRegistry.getRandom(PropRegistry.Category.GRASS);
        assertNotNull(prop);
        assertInstanceOf(Bush.class, prop);
    }

    @Test
    public void roadMakesAllProps() {
        // Make sure all the props can actually appear
        boolean pothole = false, banana = false, oil = false;
        for (int i = 0; i < 200; i++) {
            GameObject prop = PropRegistry.getRandom(PropRegistry.Category.ROAD);
            if (prop instanceof Pothole)    pothole = true;
            if (prop instanceof BananaPeel) banana  = true;
            if (prop instanceof OilSpill)   oil    = true;
        }
        assertTrue(pothole, "Expected to create at least one Pothole");
        assertTrue(banana,  "Expected to create at least one Banana Peel");
        assertTrue(oil,     "Expected to create at least one Oil Spill");
    }
}