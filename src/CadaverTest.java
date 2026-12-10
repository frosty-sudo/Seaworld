import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CadaverTest {

    @Test
    void bearDeathSpawnsCadaverAtTheBearsLocation() {
        World world = new World(5);
        Location location = new Location(2, 2);
        Bear bear = new Bear(world, location);
        bear.energy = 0;

        bear.act(world);

        assertInstanceOf(Cadaver.class, world.getTile(location));
    }

    @Test
    void cadaverEnergyOutputDependsOnAnimalStrength() {
        World world = new World(5);
        Cadaver weakCadaver = new Cadaver(world, animalWithStrength(2));
        Cadaver strongCadaver = new Cadaver(world, animalWithStrength(8));

        assertEquals(20, weakCadaver.energyReturn(), 0.0);
        assertEquals(80, strongCadaver.energyReturn(), 0.0);
    }

    @Test
    void carnivoresEatCadaversButHerbivoresDoNot() {
        World world = new World(10);
        Location bearLocation = new Location(2, 2);
        Location cadaverLocation = new Location(2, 3);
        Bear bear = new Bear(world, bearLocation);
        Cadaver bearFood = new Cadaver(world, animalWithStrength(3));
        world.setTile(cadaverLocation, bearFood);
        world.setCurrentLocation(bearLocation);

        bear.act(world);

        assertFalse(world.contains(bearFood));
        assertEquals(130, bear.energy, 0.0);

        Location rabbitLocation = new Location(0, 0);
        Location rabbitFoodLocation = new Location(0, 1);
        Rabbit rabbit = new Rabbit();
        Cadaver rabbitFood = new Cadaver(world, animalWithStrength(3));
        world.setTile(rabbitLocation, rabbit);
        world.setTile(rabbitFoodLocation, rabbitFood);
        world.setCurrentLocation(rabbitLocation);
        double energyBeforeActing = rabbit.energy;

        rabbit.act(world);

        assertTrue(world.contains(rabbitFood));
        assertEquals(energyBeforeActing - 5, rabbit.energy, 0.0);
    }

    @Test
    void cadaverEnergyOutputDropsAsItAges() {
        World world = new World(5);
        Cadaver cadaver = new Cadaver(world, animalWithStrength(10));
        world.setTile(new Location(2, 2), cadaver);
        double initialEnergy = cadaver.energyReturn();

        cadaver.act(world);
        cadaver.act(world);

        assertTrue(cadaver.energyReturn() < initialEnergy);
    }

    @Test
    void fungusMakesCadaverAgeFaster() {
        World world = new World(5);
        Animal animal = animalWithStrength(10);
        Cadaver infected = new Cadaver(world, animal);
        Cadaver uninfected = new Cadaver(world, animal);
        infected.setFungus(new Fungus(world, animal));
        world.setTile(new Location(1, 1), infected);
        world.setTile(new Location(3, 3), uninfected);

        infected.act(world);
        infected.act(world);
        uninfected.act(world);
        uninfected.act(world);

        assertTrue(infected.energyReturn() < uninfected.energyReturn());
    }

    @Test
    void dyingFungalCadaverSpreadsFungusToNearbyCadaver() {
        World world = new World(7);
        Animal animal = animalWithStrength(10);
        Fungus funguy = new Fungus(world, animal);
        Cadaver infected = new Cadaver(world, animal, funguy);
        Cadaver nearby = new Cadaver(world, animal);
        Cadaver uninfectedControl = new Cadaver(world, animal);
        world.setTile(new Location(6, 6), infected);
        world.setTile(new Location(5, 5), nearby);
        world.setTile(new Location(0, 0), uninfectedControl);


        infected.die();
        
        nearby.act(world);
        nearby.act(world);
        uninfectedControl.act(world);
        uninfectedControl.act(world);

        assertTrue(nearby.getFungus() != null);
        assertTrue(uninfectedControl.getFungus() == null);
    }

    @Test
    void cadaverLifespanIncreasesWithAnimalStrength() {
        assertTrue(lifespanForStrength(8) > lifespanForStrength(2));
    }

    private static Animal animalWithStrength(double strength) {
        Animal animal = new Wolf(new WolfPack());
        animal.strength = strength;
        return animal;
    }

    private static int lifespanForStrength(double strength) {
        World world = new World(3);
        Cadaver cadaver = new Cadaver(world, animalWithStrength(strength));
        world.setTile(new Location(1, 1), cadaver);
        int acts = 0;

        while (world.contains(cadaver) && acts < 150) {
            cadaver.act(world);
            acts++;
        }

        assertFalse(world.contains(cadaver), "Cadaver should eventually die");
        return acts;
    }
}
