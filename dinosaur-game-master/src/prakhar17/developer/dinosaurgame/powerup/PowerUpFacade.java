
package prakhar17.developer.dinosaurgame.powerup;

import java.awt.Graphics;
import java.awt.Rectangle;
import prakhar17.developer.dinosaurgame.utils.GameConstants;

/**
 * Facade pattern.
 * Provides one simple interface for the food, score and power-up system.
 */
public class PowerUpFacade implements GameConstants {

    private static final int NORMAL_JUMP_FORCE = 250;
    private static final int HIGH_JUMP_FORCE = 325;

    private ScoreManager scoreManager;
    private FoodSpawner foodSpawner;
    private PowerManager powerManager;
    private Hud hud;

    public PowerUpFacade() {
        scoreManager = new ScoreManager();
        foodSpawner = new FoodSpawner();
        powerManager = new PowerManager();
        hud = new Hud();
    }

    // Configure food appearance frequency
    public void setFoodSpawnInterval(int minFrames, int maxFrames) {
        foodSpawner.setSpawnInterval(minFrames, maxFrames);
    }

    // Every frame: create and move food
    public void update(int speed) {
        foodSpawner.update(speed);
    }

    // Check if the player touched food
    public void collect(Rectangle playerBounds) {
        Food food = foodSpawner.takeIfTouching(playerBounds);

        if (food != null) {
            collectFood(food);
        }
    }

    // Apply the collected food effect
    public void collectFood(Food food) {
        if (food.getType() == FoodType.APPLE) {
            addPoints(ScoreManager.APPLE_POINTS);
        }

        powerManager.activate(food.getType());
    }

    // The player passed an obstacle
    public void onObstaclePassed() {
        addPoints(ScoreManager.OBSTACLE_POINTS);
    }

    // Get the jump force
    public int getJumpForce() {
        if (powerManager.isHigherJumpActive()) {
            return HIGH_JUMP_FORCE;
        }

        return NORMAL_JUMP_FORCE;
    }

    // Check whether a shield should be granted
    public boolean shouldGrantShield() {
        return scoreManager.shieldEarned();
    }

    public int getScore() {
        return scoreManager.getScore();
    }

    public void draw(Graphics pen) {
        foodSpawner.draw(pen);
        hud.draw(pen, scoreManager.getScore(), powerManager);
    }

    // Extend active power timers when the game was paused
    public void extendTimers(long pausedTime) {
        powerManager.extendTimers(pausedTime);
    }

    public void reset() {
        scoreManager.reset();
        foodSpawner.reset();
        powerManager.reset();
    }

    // Apply the banana's double-score effect
    private void addPoints(int points) {
        scoreManager.add(
                points * powerManager.getScoreMultiplier()
        );
    }
}
