package prakhar17.developer.dinosaurgame.strategy;

public class NormalStrategy implements DifficultyStrategy {

    @Override
    public int getGameSpeed() {
        return 50;
    }

    @Override
    public int getObstacleSpawnInterval() {
        return 0;
    }

    @Override
    public int getFruitSpawnInterval() {
        return 27;
    }
}
