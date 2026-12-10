import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import java.util.Set;

public class Cordyceps extends Fungus implements Actor {

    public Cordyceps(World world, Animal animal) {
        super(world, animal);
    }

    private void infect(Animal animal) {
    }

    @Override
    public boolean spread() {
        Set<Location> nearbyTiles = world.getSurroundingTiles(world.getLocation(this), spreadingRadius);
        for (Location location : nearbyTiles) {
            Object tileContent = world.getTile(location);
            if (tileContent instanceof Cadaver cadaver) {
                infect(cadaver);
                return true;
            } else if (tileContent instanceof Animal animal) {
                infect(animal);
                return true;
            }
        }
        return false;
    }
}
