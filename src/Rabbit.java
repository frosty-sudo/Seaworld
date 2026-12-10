import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.*;


public class Rabbit extends Herbivore implements Actor {

    int age;
    boolean hasEaten;
    private final int deathAge;
    private boolean isInHole;

    RabbitBurrow hole;

    public Rabbit() {
        age = 0;
        isInHole = false;
        energy = calculateEnergy(0);
        this.deathAge = new Random().nextInt(5) + 8;
    }

    @Override
    public void act(World world) {
        Map<Object, List<Location>> classMap = null;
        if (!isInHole) {
            Set<Location> nearbyTiles = getNearbyTiles(world);
            classMap = getTileClass(world, nearbyTiles);

            energy += 5;

            Location targetLocation = nextLocation(classMap);
            if (targetLocation != null) {
                Object tile = world.getTile(targetLocation);
                if (tile != null && tile.getClass() == Grass.class && !hasEaten) {
                    world.delete(tile);
                    hasEaten = true;
                }
                move(targetLocation, world);
            }
            if (age > 0) {
                reproduce(world, classMap);
            }
        }

        if (hole == null) {
            Location rabbitLocation = world.getLocation(this);
            Object nonBlockingTile = world.getNonBlocking(rabbitLocation);
            if (nonBlockingTile instanceof RabbitBurrow) {
                hole = (RabbitBurrow) nonBlockingTile;
            } else {
                hole = searchForHole(world, rabbitLocation);
                if (hole == null && nonBlockingTile == null) {
                    hole = new RabbitBurrow(world, rabbitLocation);
                }
            }
        }

        if (hole != null && !world.isDay() && !isInHole) {
            enterHole(world);
        } else if (world.isDay() && isInHole && (world.getTile(world.getLocation(hole)) instanceof RabbitBurrow)) {
            exitHole(world);
        }



        checkForDeath(world);

        age += world.getCurrentTime() % 5 == 0 ? 1 : 0;

    }

    /**
     * Checks if a rabbit is going to die, and if it is it dies.
     * @param world
     */
    private void checkForDeath(World world) {
        boolean isDying = false;


        // Die if too old
        if (age > this.deathAge) {
            isDying = true;
        }

        // Die if no food eaten today
        if (!hasEaten && isInHole) {
            isDying = true;
        }

        if (isDying) {
            if (isInHole) {
                exitHole(world);
            }
            super.die(world);
        }
    }

    /**
     * Finds the next tile a rabbit can go to.
     * @param map
     * @return
     */
    private Location nextLocation(Map<Object, List<Location>> map) {
        List<Location> targets;
        if (map.get(Grass.class) != null) {
            targets = map.get(Grass.class);
        } else {
            targets = map.get(null);
        }
        if (targets.isEmpty()) {
            return null;
        }
        int randomTileIndex = new Random().nextInt(targets.size());


        return targets.get(randomTileIndex);

    }

    /**
     * Calculates the amount of energy a rabbit will gain each day, depending on its age.
     * @param a
     * @return
     */
    private double calculateEnergy(int a) {
        return Math.pow(-(a-5), 2) + 8*2*4;
    }

    /**
     * A rabbit will enter its hole when this function is called.
     * @param world
     */
    private void enterHole(World world) {
        world.remove(this);
//        hole.addRabbit(this);
        isInHole = true;
    }

    /**
     * A rabbit will exit its hole on the location.
     * @param world
     */
    private void exitHole(World world) {
        world.setTile(world.getLocation(hole), this);
        world.setCurrentLocation(world.getLocation(hole));
        energy = calculateEnergy(age);
        isInHole = false;
        hasEaten = false;
    }


    /**
     * Checks if any other rabbits are nearby and if they are they will try to reproduce and create more offspring.
     * @param world
     * @param map
     */
    private void reproduce(World world, Map<Object, List<Location>> map) {
        if (energy <= 30) {
            return;
        }
        energy -= 30;
        if (map.containsKey(Rabbit.class)) {
            for (Location l : map.get(Rabbit.class)) {
                Rabbit r = (Rabbit) world.getTile(l);
                if (r.age > 0 && map.containsKey(null)) {
                    world.setTile(map.get(null).get(0), new Rabbit());
                }
            }
        }
    }


    /**
     * Searches for a nearby hole and if it cant find any, it will dig a new one.
     * @param world
     * @param location
     * @return
     */
    private RabbitBurrow searchForHole(World world, Location location) {
        List<RabbitBurrow> holes = new ArrayList<>();
        for (Location nearbyLocation : world.getSurroundingTiles(location)) {
            Object nonBlockingTile = world.getNonBlocking(nearbyLocation);
            if (nonBlockingTile instanceof RabbitBurrow) {
                holes.add((RabbitBurrow) nonBlockingTile);
            }
        }
        if (holes.isEmpty()) return null;
        return holes.get(new Random().nextInt(holes.size()));
    }


}
