package prakhar17.developer.dinosaurgame.state;

import prakhar17.developer.dinosaurgame.Board;

import java.awt.Graphics;

/** State pattern - Concrete State: the normal game. The world moves and the dinosaur can jump. */
public class RunningState implements GameState {

    @Override
    public void enter(Board board) {
        board.showControls(true, false, false);
    }

    @Override
    public void paint(Board board, Graphics pen) {
        boolean crashed = board.playFrame();      // move everything one step and draw it
        board.showFrame(pen);

        if (crashed) {
            board.setState(new GameOverState());
        }
    }

    @Override
    public void onSpace(Board board) {
        board.jump();
    }

    @Override
    public void onPause(Board board) {
        board.setState(new PausedState());
    }

    @Override
    public String getName() {
        return "Running";
    }
}
