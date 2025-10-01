/* Top Comments:
 * 1) Description: We have a field and we should find the mines 
 * 2) @Author: Arshiya Khayatzadeh
 * 3) @Date: 4/10/2025
 * 4) @Version: 1.3 (Updated to use BetterRobot)
 */

import becker.robots.*;
import java.util.*;
import java.io.*;

public class Khayatzadehmines {
    // Mine class remains the same
    static class Mine {
        int street;
        int avenue;

        Mine(int street, int avenue) {
            this.street = street;
            this.avenue = avenue;
        }
    }

    // === BetterRobot Class ===
    static class BetterRobot extends Robot {
        public BetterRobot(City city, int street, int avenue, Direction dir) {
            super(city, street, avenue, dir);
        }

        // Turn around (180 degrees)
        public void turnAround() {
            this.turnLeft();
            this.turnLeft();
        }

        // Turn right (3 left turns)
        public void turnRight() {
            for (int i = 0; i < 3; i++) {
                this.turnLeft();
            }
        }

        // Move N steps
        public void moveN(int n) {
            for (int i = 0; i < n; i++) {
                if (this.frontIsClear()) {
                    this.move();
                }
            }
        }

        // Move back one step while maintaining direction
        public void moveBack() {
            this.turnAround();
            if (this.frontIsClear()) {
                this.move();
            }
            this.turnAround();
        }

        // Pick Things along N steps
        public void pickRow(int n) {
            for (int i = 0; i < n; i++) {
                while (this.canPickThing()) {
                    this.pickThing();
                }
                if (this.frontIsClear()) {
                    this.move();
                }
            }
        }

        // Put Things along N steps
        public void putRow(int n) {
            for (int i = 0; i < n; i++) {
                if (this.countThingsInBackpack() > 0) {
                    this.putThing();
                }
                if (this.frontIsClear()) {
                    this.move();
                }
            }
        }

        // Optional: Get current speed
        public int getRobotSpeed() {
            return (int) this.getSpeed();
        }

        // Optional: Set speed
        public void setRobotSpeed(int speed) {
            this.setSpeed(speed);
        }
    }

    // === ClearMines Logic ===
    static class ClearMines {
        private BetterRobot robot;
        private ArrayList<Mine> mines = new ArrayList<>();
        private boolean movingEast = true;

        public ClearMines(BetterRobot robot) {
            this.robot = robot;
        }

        public void clearStreet() {
            while (true) {
                checkAndPickMine();
                if (robot.frontIsClear()) {
                    robot.move();
                } else {
                    checkAndPickMine(); // last tile
                    break;
                }
            }
        }

        private void checkAndPickMine() {
            while (robot.canPickThing()) {
                robot.pickThing();
                int street = robot.getStreet();
                int avenue = robot.getAvenue();
                mines.add(new Mine(street, avenue));
            }
        }

        public void clearMines() {
            while (true) {
                clearStreet();
                if (movingEast) {
                    robot.turnRight();
                    if (!robot.frontIsClear()) break;
                    robot.move();
                    robot.turnRight();
                } else {
                    robot.turnLeft();
                    if (!robot.frontIsClear()) break;
                    robot.move();
                    robot.turnLeft();
                }
                movingEast = !movingEast;
            }
            displayMineArray();
            saveMinesToFile();
        }

        public void displayMineArray() {
            mines.sort(Comparator.comparingInt(m -> m.street));
            System.out.println("Mine  Number\tRow (Street)\tColumn (Avenue)");
            int count = 1;
            for (Mine m : mines) {
                System.out.printf("%-13d%-16d%d\n", count, m.street, m.avenue);
                count++;
            }
            System.out.println("Total number of mines is: " + mines.size());
        }

        private void saveMinesToFile() {
            try (PrintWriter writer = new PrintWriter(new FileWriter("mines.txt"))) {
                for (Mine m : mines) {
                    writer.println(m.street + " " + m.avenue);
                }
                System.out.println("Mines have been saved to file.");
            } catch (IOException e) {
                System.out.println("Error saving mines: " + e.getMessage());
            }
        }

        public void loadMinesFromFile() {
            try (BufferedReader reader = new BufferedReader(new FileReader("mines.txt"))) {
                String line;
                mines.clear();
                while ((line = reader.readLine()) != null) {
                    System.out.println("Reading line: " + line); // Debug
                    String[] parts = line.split(" ");
                    int street = Integer.parseInt(parts[0]);
                    int avenue = Integer.parseInt(parts[1]);
                    mines.add(new Mine(street, avenue));
                }
                System.out.println("Mines loaded from file.");
            } catch (IOException e) {
                System.out.println("Error reading mines: " + e.getMessage());
            }
        }

        public void placeMinesBack() {
            for (Mine m : mines) {
                moveTo(m.street, m.avenue);
                new Thing(robot.getCity(), m.street, m.avenue);
            }
        }

        private void moveTo(int street, int avenue) {
            while (robot.getStreet() != street) {
                if (robot.getStreet() < street)
                    face(Direction.SOUTH);
                else
                    face(Direction.NORTH);
                robot.move();
            }
            while (robot.getAvenue() != avenue) {
                if (robot.getAvenue() < avenue)
                    face(Direction.EAST);
                else
                    face(Direction.WEST);
                robot.move();
            }
        }

        private void face(Direction dir) {
            while (robot.getDirection() != dir) {
                robot.turnLeft();
            }
        }
    }

    // === Build the field ===
    public static void buildWalls(City city, int startStreet, int endStreet, int startAve, int endAve) {
        for (int s = startStreet; s <= endStreet; s++) {
            new Wall(city, s, startAve, Direction.WEST);
            new Wall(city, s, endAve, Direction.EAST);
        }
        for (int a = startAve; a <= endAve; a++) {
            new Wall(city, startStreet, a, Direction.NORTH);
            new Wall(city, endStreet, a, Direction.SOUTH);
        }
    }

    public static void buildThings(City city, int startStreet, int endStreet, int startAve, int endAve, int numberOfMines) {
        Random rand = new Random();
        Set<String> usedLocations = new HashSet<>();

        while (usedLocations.size() < numberOfMines) {
            int s = rand.nextInt(endStreet - startStreet + 1) + startStreet;
            int a = rand.nextInt(endAve - startAve + 1) + startAve;
            String key = s + "," + a;
            if (!usedLocations.contains(key)) {
                usedLocations.add(key);
                new Thing(city, s, a);
            }
        }
    }

    // === MAIN CLASS ===
    public static void main(String[] args) {
        City newmarket = new City();
        Random rand = new Random();

        int startStreet = 1;
        int startAve = 1;
        int height = rand.nextInt(5) + 5;
        int width = rand.nextInt(5) + 5;
        int endStreet = startStreet + height - 1;
        int endAve = startAve + width - 1;
        int totalTiles = height * width;
        int numberOfMines = rand.nextInt(totalTiles / 2) + 5;

        System.out.println("Minefield size: " + height + "x" + width);
        System.out.println("Number of mines: " + numberOfMines);

        buildWalls(newmarket, startStreet, endStreet, startAve, endAve);
        buildThings(newmarket, startStreet, endStreet, startAve, endAve, numberOfMines);

        BetterRobot karel = new BetterRobot(newmarket, startStreet, startAve, Direction.EAST);
        karel.setRobotSpeed(5); // Optional

        ClearMines cleaner = new ClearMines(karel);

        long startTime = System.currentTimeMillis();
        cleaner.clearMines();
        long endTime = System.currentTimeMillis();

        System.out.println("Done clearing mines.");
        System.out.println("Time taken: " + (endTime - startTime) + " milliseconds");

        System.out.println("Now you can modify the mines.txt file. Press 'Enter' to continue.");
        try {
            System.in.read();
        } catch (IOException e) {
            e.printStackTrace();
        }

        cleaner.loadMinesFromFile();
        cleaner.placeMinesBack();
    }
}
