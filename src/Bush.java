import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import java.util.Random;

public class Bush implements Actor, Consumable, NonBlocking {
    protected int berries;
    protected int tries;
    protected static final int MAXTRIES = 5;
    protected static final int MAXBERRIES = 7;
    protected static double ENERGYPERBERRY = 10.0;

    Bush(World world) {
        berries = 3;
        tries = 0;
        Location l = new Helper().getRandomLocation(world);
        if (world.containsNonBlocking(l)) return;
//        world.setTile(l, this);
    }

    /**
     * Tries to grow a berry.
     */
    protected void grow() {
        if (tries >= MAXTRIES && berries < MAXBERRIES) {
            berries++;
            tries = 0;
            return;
        }

        if (new Random().nextDouble() + 0.05 * tries > 0.5) {
            berries++;
            tries = 0;
            return;
        }
    }

    /**
     * Returns berries.
     * @return
     */
    public int getBerries() {
        return berries;
    }

    /**
     * Returns an energy amount equal to the amount of berries.
     * @return
     */
    public double eat() {
        berries = 0;
        return berries * ENERGYPERBERRY;
    }

    @Override
    public void act(World world) {
        grow();
    }


}