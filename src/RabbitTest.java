import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RabbitTest {

    @Test
    void constructorInitializesRabbitState() {
        Rabbit rabbit = new Rabbit();

        assertEquals(0, rabbit.age);
        assertEquals(89.0, rabbit.energy, 0.0);
        assertFalse(rabbit.hasEaten);
    }

    @Test
    void actEatsNearbyGrassAndMovesToItsLocation() {
        World world = new World(5);
        Location rabbitLocation = new Location(2, 2);
        Location grassLocation = new Location(2, 3);
        Rabbit rabbit = new Rabbit();
        Grass grass = new Grass();
        world.setTile(rabbitLocation, rabbit);
        world.setTile(grassLocation, grass);
        world.setCurrentLocation(rabbitLocation);

        rabbit.act(world);

        assertFalse(world.contains(grass));
        assertEquals(grassLocation, world.getLocation(rabbit));
        assertTrue(rabbit.hasEaten);
        assertEquals(84.0, rabbit.energy, 0.0);
    }

    @Test
    void actRemovesRabbitAfterItExceedsMaximumLifespan() {
        World world = new World(5);
        Location location = new Location(2, 2);
        Rabbit rabbit = new Rabbit();
        rabbit.age = 13;
        rabbit.energy = 0;
        world.setTile(location, rabbit);
        world.setCurrentLocation(location);

        rabbit.act(world);

        assertThrowsExactly(IllegalArgumentException.class, () -> {
            world.isOnTile(rabbit);
        });
        assertEquals(14, rabbit.age);
    }

    @Test
    void rabbitStaysInBurrowAtNightAndExitsInMorning() {
        World world = new World(5);
        Location location = new Location(2, 2);
        Rabbit rabbit = new Rabbit();
        rabbit.energy = 0;
        rabbit.hasEaten = true;
        world.setTile(location, rabbit);
        world.setCurrentLocation(location);

        world.setDay();
        rabbit.act(world);
        assertTrue(world.isOnTile(rabbit));

        world.setNight();
        rabbit.act(world);
        assertFalse(world.isOnTile(rabbit));

        rabbit.act(world);
        assertFalse(world.isOnTile(rabbit));

        world.setDay();
        rabbit.act(world);
        assertTrue(world.isOnTile(rabbit));
        assertEquals(location, world.getLocation(rabbit));
    }

    @Test
    void rabbitUsesExistingBurrowUnderItsCurrentLocation() {
        World world = new World(5);
        Location location = new Location(2, 2);
        Rabbit rabbit = new Rabbit();
        rabbit.energy = 0;
        rabbit.hasEaten = true;
        world.setTile(location, rabbit);
        new RabbitBurrow(world, location);
        world.setCurrentLocation(location);

        world.setNight();
        rabbit.act(world);
        assertFalse(world.isOnTile(rabbit));

        rabbit.act(world);
        assertFalse(world.isOnTile(rabbit));

        world.setDay();
        rabbit.act(world);
        assertTrue(world.isOnTile(rabbit));
        assertEquals(location, world.getLocation(rabbit));
    }
}