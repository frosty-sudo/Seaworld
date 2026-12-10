import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import itumulator.simulator.Actor;
import java.util.Set;

public class Fungus implements Actor {
    protected final static int spreadingRadius = 3;
    protected final World world;
    protected int age;
    protected final double deathAge;

    Fungus(World world, Animal animal) {
        this.world = world;
        age = 0;
        deathAge = animal.getStrength();
    }

    /**
     * Sets a fungus at the given location.
     */
    public void place() {
        world.setTile(world.getLocation(this), this);
    }

    /**
     * Infects a cadaver with fungus.
     * @param cadaver
     */
    protected void infect(Cadaver cadaver) {
        cadaver.setFungus(this);
    }

    /**
     * Finds nearby tiles and spreads the fungus to those tiles.
     * @return
     */
    public boolean spread() {
        Set<Location> nearbyTiles = world.getSurroundingTiles(world.getLocation(this), spreadingRadius);
        boolean infected = false;
        for (Location location : nearbyTiles) {
            Object tileContent = world.getTile(location);
            if (tileContent == this) continue;
            if (tileContent instanceof Cadaver cadaver) {
                infect(cadaver);
                infected = true;
            }
        }
        return infected;
    }

    /**
     * Kills the fungus.
     */
    protected void die() {
        if (!spread()) world.delete(this);
    }

    @Override
    public void act(World world) {

        if (age >= deathAge) die();
        else age++;



    }
}
