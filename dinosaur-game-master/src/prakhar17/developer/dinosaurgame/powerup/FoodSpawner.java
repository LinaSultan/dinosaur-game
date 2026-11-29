
package prakhar17.developer.dinosaurgame.powerup;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Random;
import prakhar17.developer.dinosaurgame.utils.GameConstants;

/** Creates food from time to time and moves it across the screen. */
public class FoodSpawner implements GameConstants {

    private static final int FOOD_Y = GROUND + 60;

    private final Random random = new Random();

    private Food food;

    // Default values: Normal difficulty
    private int minFramesToWait = 15;
    private int maxFramesToWait = 39;

    private int framesToWait;

    public FoodSpawner() {
        resetSpawnTimer();
    }

    // Configure how often food appears
    public void setSpawnInterval(int minFrames, int maxFrames) {
        if (minFrames < 1 || maxFrames < minFrames) {
            throw new IllegalArgumentException("Invalid food spawn interval");
        }

        minFramesToWait = minFrames;
        maxFramesToWait = maxFrames;

        resetSpawnTimer();
    }

    // Called every frame
    public void update(int speed) {
        if (food == null) {
            framesToWait--;

            if (framesToWait <= 0) {
                createFood();
            }
        } else {
            food.move(speed);

            if (food.isOffScreen()) {
                removeFood();
            }
        }
    }

    // If the player touches the food, remove it and return it
    public Food takeIfTouching(Rectangle playerBounds) {
        if (food != null && food.getBounds().intersects(playerBounds)) {
            Food taken = food;
            removeFood();
            return taken;
        }

        return null;
    }

    public void draw(Graphics pen) {
        if (food != null) {
            food.draw(pen);
        }
    }

    public void reset() {
        food = null;
        resetSpawnTimer();
    }

    private void createFood() {
        FoodType type = FoodType.values()[random.nextInt(3)];
        food = new Food(type, GW, FOOD_Y);
    }

    private void removeFood() {
        food = null;
        resetSpawnTimer();
    }

    private void resetSpawnTimer() {
        framesToWait = minFramesToWait
                + random.nextInt(maxFramesToWait - minFramesToWait + 1);
    }
}
