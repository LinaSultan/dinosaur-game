package prakhar17.developer.dinosaurgame.state;

import prakhar17.developer.dinosaurgame.Board;

import java.awt.Color;
import java.awt.Graphics;

/**
 * State pattern - Concrete State: the game is stopped. The last frame stays on the screen
 * under a semi-transparent layer, and the pause menu (Resume / Restart /
 * Change Character / End Game) is shown on top of it.
 */
public class PausedState implements GameState {

    private final long pausedAt = System.currentTimeMillis();   // to give the power-up time back

    @Override
    public void enter(Board board) {
        board.showControls(false, true, false);
    }

    @Override
    public void paint(Board board, Graphics pen) {
        board.showFrame(pen);                                    // frozen last frame
        pen.setColor(new Color(0, 0, 0, 130));                   // semi-transparent layer
        pen.fillRect(0, 0, board.getWidth(), board.getHeight());
    }

    @Override
    public void onPause(Board board) {                           // = Resume
        board.giveBackPausedTime(System.currentTimeMillis() - pausedAt);
        board.setState(new RunningState());
    }

    @Override
    public void onRestart(Board board) {
        board.restartGame();
        board.setState(new RunningState());
    }

    @Override
    public void onChangeCharacter(Board board) {
        board.changeCharacter();
    }

    @Override
    public void onEndGame(Board board) {
        board.endGame();
    }

    @Override
    public String getName() {
        return "Paused";
    }
}
