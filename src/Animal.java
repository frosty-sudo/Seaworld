import itumulator.world.Location;
import itumulator.world.World;

import java.util.*;

public abstract class Animal {
    double energy;
    double strength;

    /**
     * Moves the animal to a random location from the sorrounding tiles.
     * @param world
     */
    protected void wander(World world) {
        move(new Helper().getRandomLocationFromSet(world.getSurroundingTiles()), world);
    }

    /**
     * Returns a map object with the key being a kind of tile class and the value being a list of locations that has that class.
     * @param world
     * @param nearbyTiles
     * @return
     */
    protected Map<Object, List<Location>> getTileClass(World world, Set<Location> nearbyTiles) {
        Map<Object, List<Location>> map = new HashMap<>();
        for (Location tile : nearbyTiles) {
            Object obj = world.getTile(tile);
            if (obj == null) {
                if (!map.containsKey(null)) {
                    map.put(null, new ArrayList<>());
                }
                map.get(null).add(tile);

            } else {
                if (!map.containsKey(obj.getClass())) {
                    map.put(obj.getClass(), new ArrayList<>());
                }
                map.get(obj.getClass()).add(tile);
            }
        }

        return map;
    }

    /**
     * Returns the sorrounding tiles of an animal.
     * @param world
     * @return
     */
    protected Set<Location> getNearbyTiles(World world) {
        return world.getSurroundingTiles();
    }

    /**
     * Moves the animal to a location.
     * @param target
     * @param world
     */
    protected void move(Location target, World world) {
        if (energy <= 10 || !world.isTileEmpty(target)) {
            return;
        }
        energy -= 10;
        world.move(this, target);
    }

    /**
     * Removes the animal from world and adds a cadaver to that location.
     * @param world
     */
    protected void die(World world) {
        Location location = world.getLocation(this);
        world.delete(this);
        world.setTile(location, new Cadaver(world, this));
    }

    /**
     * Returns the strength field.
     * @return
     */
    protected double getStrength() {
        return strength;
    }
}
