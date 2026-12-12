package backend;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.function.Supplier;

/**
 * A registry of all the game props. The WorldGenManager uses this to
 * randomly pick props to populate each side of the road as it generates new chunks.
 */
public final class PropRegistry {
    /**
     * The categories of road areas props can spawn in.
     */
    public enum Category {LANE, GRASS, ROAD}

    private static final List<Supplier<GameObject>> lane  = new ArrayList<>();
    private static final List<Supplier<GameObject>> grass = new ArrayList<>();
    private static final List<Supplier<GameObject>> road  = new ArrayList<>();

    static{
        //LANE


        //GRASS
        grass.add(Bush::new);


        //ROAD
        road.add(Pothole::new);
        road.add(BananaPeel::new);
        road.add(OilSpill::new);

    }

    /**
     * Gets the list of prop suppliers registered for the given category.
     * @param c the category to get the list of props for.
     * @return the list of prop suppliers for that category.
     */
    private static List<Supplier<GameObject>> listFor(Category c) {
        return switch (c) {
            case LANE -> lane;
            case GRASS -> grass;
            case ROAD -> road;
        };
    }

    /**
     * gets a random prop from a given category
     * @param category the category to get the prop from
     * @return the prop that was chosen from the category
     */
    public static GameObject getRandom(Category category){
        List<Supplier<GameObject>> list = listFor(category);
        if (list.isEmpty()){
            throw new NoSuchElementException("that category has no items");
        }

        return list.get(Methods.random.nextInt(list.size())).get();
    }
}
