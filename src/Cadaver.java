import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import java.util.Random;

class Cadaver implements Consumable, Actor {
    private int age;
    private final int deathAge;
    private double ENERGYRETURN;
    private final World world;
    private Fungus funguy;
    private Animal animal;

    public Cadaver(World world, Animal animal) {
        this(world, animal, null);
    }

    public Cadaver(World world, Animal animal, Fungus funguy) {
        this.world = world;
        ENERGYRETURN = animal.getStrength() * 10;
        this.age = 0;
        this.deathAge = (int) Math.round(animal.getStrength()) * 2 + new Random().nextInt(-4, 4);
        this.funguy = funguy;
        this.animal = animal;
    }

    public void setFungus(Fungus funguy) {
        this.funguy = funguy;
    }
    public Fungus getFungus() { return funguy; }

    public double eat() {
        die();
        return ENERGYRETURN;
    }

    public double energyReturn() {
        return ENERGYRETURN;
    }

    public void die() {
        Location location = world.getLocation(this);
        world.delete(this);
        if (funguy != null) {
            Fungus spores = new Fungus(world, animal);
            world.setTile(location, spores);
            spores.spread();
        }
    }

    @Override
    public void act(World world) {
        ENERGYRETURN = Math.max(0, ENERGYRETURN - age * 2);
        if (age >= deathAge) die();
        age += (funguy != null) ? 2 : 1;
    }
}
