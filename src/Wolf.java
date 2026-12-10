import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.*;

public class Wolf extends Carnivore implements Actor {
    private static final int ENERGY_PER_STEP = 5;     // energy lost every act (K2-1b)
    private static final int MEAT_ENERGY = 100;       // energy gained from eating prey (K2-1c)
    private static final int BUILD_CAVE_ENERGY = 50;  // energy needed before the pack builds a cave (K2-3a)
    private static final int REPRODUCE_ENERGY = 150;  // energy needed to reproduce in the cave
    private static final int REPRODUCE_COST = 60;
    private static final int ROAM_CHANCE = 3;         // 1 in 3 steps is a random "search" step

    private final Random random = new Random();
    WolfPack pack;

    public Wolf(WolfPack pack) {
        this.pack = pack;
        energy = 100;
        pack.addWolf(this); // safe even if main also adds it (no duplicates)
    }

    @Override
    public void act(World world) {
        if (!world.contains(this)) return;

        // K2-1b: wolves lose energy and die when it runs out
        energy -= ENERGY_PER_STEP;
        if (energy <= 0) {
            die(world);
            return;
        }

        Location location = world.getLocation(this);
        Set<Location> nearby = getNearbyTiles(world);

        // K2-3a: the pack builds its cave once a wolf is healthy enough
        if (!pack.hasCave() && energy >= BUILD_CAVE_ENERGY) {
            pack.buildCave(world);
        }

        // K2-3a: fight wolves from other packs
        for (Location l : nearby) {
            Object o = world.getTile(l);
            if (o instanceof Wolf other && other.pack != pack && world.contains(other)) {
                attack(other, world);
                if (!world.contains(this)) return; // we lost the fight
                break; // one fight per turn
            }
        }

        // K2-1c: hunt and eat other animals
        for (Location l : nearby) {
            Object o = world.getTile(l);
            if (o instanceof Animal prey && !(o instanceof Wolf)) {
                world.delete(prey);
                energy += MEAT_ENERGY;
                move(l, world); // step onto the tile where the prey was
                return;
            }
        }

        // K2-3a: reproduce in the cave
        if (tryReproduce(world, location, nearby)) return;

        // K2-2a: move, staying close to the pack
        Location goal = (energy >= REPRODUCE_ENERGY && pack.hasCave())
                ? pack.getCave().getLocation()
                : pack.calculatePackAverageLocation(world);

        Location target = chooseStep(world, nearby, location, goal);
        if (target != null) move(target, world);
    }

    /**
     * Tries to reproduce by checking if another pack mate is nearby and they have enough energy.
     * @param world
     * @param location
     * @param nearby
     * @return
     */
    private boolean tryReproduce(World world, Location location, Set<Location> nearby) {
        if (!pack.hasCave() || energy < REPRODUCE_ENERGY) return false;
        if (!location.equals(pack.getCave().getLocation())) return false;

        boolean packMateNearby = false;
        List<Location> free = new ArrayList<>();
        for (Location l : nearby) {
            Object o = world.getTile(l);
            if (o == null) free.add(l);
            else if (o instanceof Wolf w && w.pack == pack) packMateNearby = true;
        }
        if (!packMateNearby || free.isEmpty()) return false;

        energy -= REPRODUCE_COST;
        Wolf pup = new Wolf(pack);
        world.setTile(free.get(random.nextInt(free.size())), pup);
        return true;
    }

    /**
     * Attacks another wolf giving them a 50% chance to survive or die.
     * @param other
     * @param world
     */
    private void attack(Wolf other, World world) {
        // 50/50: one of the two wolves dies
        if (random.nextBoolean()) {
            die(world);
        } else {
            other.die(world);
        }
    }

    /**
     * Removes the wolf from its pack before dying
     * @param world
     */
    @Override
    protected void die(World world) {
        pack.removeWolf(this);
        super.die(world);
    }

    /**
     * Picks a nearby tile, usually in the direction of the pack but sometimes not.
     * @param world
     * @param nearby
     * @param location
     * @param goal
     * @return
     */
    private Location chooseStep(World world, Set<Location> nearby, Location location, Location goal) {
        List<Location> free = new ArrayList<>();
        for (Location l : nearby) {
            Object o = world.getTile(l);
            if (o == null || o instanceof WolfCave) free.add(l); // wolves may walk onto the cave
        }
        if (free.isEmpty()) return null;

        if (goal == null || random.nextInt(ROAM_CHANCE) == 0) {
            return free.get(random.nextInt(free.size()));
        }

        int gx = goal.getX() - location.getX();
        int gy = goal.getY() - location.getY();
        List<Location> towards = new ArrayList<>();
        for (Location l : free) {
            int dx = l.getX() - location.getX();
            int dy = l.getY() - location.getY();
            if (gx * dx + gy * dy > 0) towards.add(l);
        }
        List<Location> pool = towards.isEmpty() ? free : towards;
        return pool.get(random.nextInt(pool.size()));
    }
}