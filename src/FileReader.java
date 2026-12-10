import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;

import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Random;
import java.util.Scanner;

public class FileReader {
    protected Program p;

    /**
     * Reads a file name and starts a program.
     * @param filePlace
     */
    public FileReader(String filePlace) {
        p = startWorldWithFile(filePlace);
    }


    /**
     * Starts the actual simulation on a new window.
     */
    public void runSimulation() {
        p.setDisplayInformation(Rabbit.class, new DisplayInformation(Color.yellow, "rabbit-large"));
        p.setDisplayInformation(Grass.class, new DisplayInformation(Color.green, "grass"));
        p.setDisplayInformation(RabbitBurrow.class, new DisplayInformation(Color.ORANGE, "hole-small"));
        p.setDisplayInformation(Bear.class, new DisplayInformation(Color.RED, "bear"));
        p.setDisplayInformation(Bush.class, new DisplayInformation(Color.YELLOW, "bush-berries"));
        p.setDisplayInformation(Wolf.class, new DisplayInformation(Color.RED, "wolf"));
        p.setDisplayInformation(WolfCave.class, new DisplayInformation(Color.RED, "hole"));
        p.setDisplayInformation(Fungus.class, new DisplayInformation(Color.RED, "fungi"));
        p.setDisplayInformation(Cordyceps.class, new DisplayInformation(Color.RED, "fungi"));

        p.show();
    }

    /**
     * Loads a file and returns a program with the given file.
     * @param fileName
     * @return
     */
    private static Program startWorldWithFile(String fileName) {
        File f = new File(String.format("Data/%s", fileName));

        try (Scanner myReader = new Scanner(f)) {
            Program p = new Program(Integer.parseInt(myReader.nextLine()), 800, 75);
            World w = p.getWorld();

            while (myReader.hasNextLine()) {
                String[] s = myReader.nextLine().split(" ");
                if (s.length == 1) {
                    continue;
                }
                String entity = s[0];

                String rawAmount = s[1];
                int amount;
                if (rawAmount.contains("-")) {
                    Random r = new Random();
                    String[] between = rawAmount.split("-");

                    amount = r.nextInt(Integer.parseInt(between[0]), Integer.parseInt(between[1]));
                } else {
                    amount = Integer.parseInt(rawAmount);
                }

                Object entityClass = null;
                WolfPack pack = new WolfPack();
                for (int i = 0; i < amount; i++) {
                    switch (entity) {
                        case "rabbit":
                            entityClass = new Rabbit();
                            break;
                        case "grass":
                            entityClass = new Grass();
                            break;
                        case "wolf":
                            entityClass = new Wolf(pack);
                            break;
                        case "burrow":
                            entityClass = new RabbitBurrow(w);
                            break;
                        case "bear":
                            Random random = new Random();
                            Location territory = new Location(random.nextInt(w.getSize()), random.nextInt(w.getSize()));
                            if (s.length == 3) {
                                String[] rawCoords = s[2].split(",");
                                territory = new Location(Integer.parseInt(rawCoords[0].substring(1)), Integer.parseInt(rawCoords[1].substring(0, rawCoords[1].length()-1)));
                            }
                            entityClass = new Bear(w, territory);
                            break;
                        case "berry":
                            entityClass = new Bush(w);
                            break;
                        default:
                            System.out.println("Cannot resolve the system: " + entity);
                    }
                    Random random = new Random();
                    int xCord = random.nextInt(w.getSize());
                    int yCord = random.nextInt(w.getSize());
                    Location l = new Location(xCord, yCord);

                    while (w.getTile(l) != null) {
                        xCord = random.nextInt(w.getSize());
                        yCord = random.nextInt(w.getSize());
                        l = new Location(xCord, yCord);
                    }
                    w.setTile(l, entityClass);
                }
            }
            return p;

        } catch (FileNotFoundException e) {
            System.out.println(String.format("File not found with error message: %s", e.getMessage()));
//            throw e;
            return null;
        }
    }
}
