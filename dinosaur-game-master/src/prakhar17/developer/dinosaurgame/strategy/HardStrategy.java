package prakhar17.developer.dinosaurgame.strategy;

public class HardStrategy implements DifficultyStrategy {

    @Override
    public int getGameSpeed() {
        return 65;
    }

    @Override
    public int getObstacleSpawnInterval() {
        return 1500;
    }

    @Override
    public int getFruitSpawnInterval() {
        return 45;
    }
}
