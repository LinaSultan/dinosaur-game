package prakhar17.developer.dinosaurgame.strategy;

public class EasyStrategy implements DifficultyStrategy {

    @Override
    public int getGameSpeed() {
        return 40;
    }

    @Override
    public int getObstacleSpawnInterval() {
        return 3000;
    }

    @Override
    public int getFruitSpawnInterval() {
        return 20;
    }
}
