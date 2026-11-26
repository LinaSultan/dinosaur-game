package prakhar17.developer.dinosaurgame.state;

import prakhar17.developer.dinosaurgame.Board;

import java.awt.Graphics;

/** State pattern - Concrete State: the dinosaur hit an obstacle. Only restarting is possible. */
public class GameOverState implements GameState {

    @Override
    public void enter(Board board) {
        board.showControls(false, false, true);
    }

    @Override
    public void paint(Board board, Graphics pen) {
        board.showFrame(pen);                     // the last frame: dead dinosaur + GAME OVER
    }

    @Override
    public void onRestart(Board board) {
        board.restartGame();
        board.setState(new RunningState());
    }

    @Override
    public String getName() {
        return "Game Over";
    }
}
