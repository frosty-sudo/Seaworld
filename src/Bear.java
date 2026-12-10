import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.*;

public class Bear extends Carnivore implements Actor {

    private static final int TERRITORYRADIUS = 2;
    private Set<Location> territory;
    private World world;
    private Location spawn;
    private int age;
    private int deathAge;

    public Bear(World w) {
        this(w, new Helper().getRandomLocation(w));
    }

    public Bear(World w, Location location) {
        age = 0;
        deathAge = new Random().nextInt(10) + 20;
        super.energy = 100.0;
        super.strength = 10.0;
        world = w;
        Location spawn = new Helper().getRandomLocation(w);
        this.spawn = spawn;
//        w.setTile(spawn, this);
        territory = w.getSurroundingTiles(location, TERRITORYRADIUS);
        territory.add(location);
    }

    private boolean checkSurroundings(Set<Location> surroundings) {
        for (Location location : surroundings) {
            Object tileContent = world.getTile(location);
            if (tileContent instanceof Animal preyAnimal) {
                if (tileContent == this) continue;
                hunt(location, preyAnimal);
                return true;
            } else if (tileContent instanceof Bush bush) {
                super.move(location, world);
                if (bush.getBerries() > 2) eat(bush);
                return true;
           } else if (tileContent instanceof Consumable consumable) {
                super.move(location, world);
                eat(consumable);
                return true;
           }
        }
        return false;
    }

    /**
     * Hunts and attempts to kill prey.
     * @param l
     * @param prey
     */
    private void hunt(Location l, Animal prey) {
        super.move(l, world);
        if (huntSuccess(prey)) {
            prey.die(world);
        }
    }

    /**
     * Eats a consumable.
     * @param consumable
     */
    private void eat(Consumable consumable) {
        energy += consumable.eat();
    }

    /**
     * Calculates if the hunt of prey is a success.
     * @param prey
     * @return
     */
    private boolean huntSuccess(Animal prey) {
        if ((this.strength - 5) > prey.strength) return true;
        return (this.strength - prey.strength) < 0 ? !((new Random().nextInt(5) + 1) >= prey.strength) : (new Random().nextInt(5) + 1) >= strength;
    }

    /**
     * Walks around its territory.
     */
    private void walk() {
        if (territory.contains(world.getLocation(this))) super.wander(world);
        else super.move(spawn, world);
        checkSurroundings(world.getSurroundingTiles());
    }


    @Override
    public void act(World w) {
        if (!w.contains(this)) return;

        if (energy <= 0 || age >= deathAge) {
            super.die(w);
            return;
        }
        if (!checkSurroundings(territory)) walk();

        age++;
    }
}
