import itumulator.world.World;
import itumulator.world.Location;

import java.util.Random;
import java.util.Set;

class Helper {
    /**
     * Returns a random location from a set.
     * @param w
     * @return
     */
    public Location getRandomLocation(World w) {
        Random r = new Random();
        return new Location(r.nextInt(w.getSize()), r.nextInt(w.getSize()));
    }

    /**
     * Returns a random location from a given set.
     * @param set
     * @return
     */
    public Location getRandomLocationFromSet(Set<Location> set) {
        if (set == null || set.isEmpty()) {
            throw new IllegalArgumentException("The Set cannot be empty.");
        }
        int randomIndex = new Random().nextInt(set.size());
        int i = 0;
        for (Location element : set) {
            if (i == randomIndex) {
                return element;
            }
            i++;
        }
        throw new IllegalStateException("Something went wrong while picking a random element.");
    }
}
