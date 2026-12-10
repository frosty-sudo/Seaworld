

import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;

public class RabbitBurrow implements NonBlocking {

    Location location;
    World world;

    List<Rabbit> rabbits = new ArrayList<>();
    List<RabbitBurrow> exits = new ArrayList<>();

    // Fil initialisere et hul (tilfældig placering)
    public RabbitBurrow(World world) {
        this.world = world;
        Location location = new Helper().getRandomLocation(world);
        this.location = location;
        if (world.containsNonBlocking(location)) return;
//        world.setTile(location, this);
        exits.add(this);
    }

    // Kaniner graver huller
    public RabbitBurrow(World world, Location location) {     // Rabbit rabbit
        this.world = world;
        this.location = location;
        if (world.containsNonBlocking(location)) return;
        world.setTile(location, this);
        exits.add(this);
        // rabbits.add(rabbit);
    }

    public void addExit(Location location) {
        if (!world.containsNonBlocking(location)) {
            RabbitBurrow rb = new RabbitBurrow(world, location); // rabbit
            exits.add(rb);
        }
    }

    public void addRabbit(Rabbit rabbit) {
        if (!rabbits.contains(rabbit)) rabbits.add(rabbit);
    }

    public void removeRabbit(Rabbit rabbit) {
        rabbits.remove(rabbit);
    }

    public Location getLocation() { return location; }

    public List<RabbitBurrow> getExits() { return exits; }

}
