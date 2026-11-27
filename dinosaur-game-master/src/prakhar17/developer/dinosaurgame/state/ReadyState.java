package prakhar17.developer.dinosaurgame.state;

import prakhar17.developer.dinosaurgame.Board;
import prakhar17.developer.dinosaurgame.utils.Theme;

import java.awt.Graphics;
import java.awt.Graphics2D;

/** State pattern - Concrete State: the round is waiting for the player to start. Nothing moves. */
public class ReadyState implements GameState {

    @Override
    public void enter(Board board) {
        board.showControls(false, false, false);
    }

    @Override
    public void paint(Board board, Graphics pen) {
        board.paintIdleFrame();
        board.showFrame(pen);

        Graphics2D g = (Graphics2D) pen;
        int centerX = board.getWidth() / 2;

        if ((System.currentTimeMillis() / 500) % 2 == 0) {          // blinking text
            Theme.drawTitle(g, "PRESS SPACE TO START", centerX, 330, 22f);
        }
        g.setFont(Theme.pixel(10f));
        g.setColor(Theme.BROWN);
        String hint = "SPACE = JUMP    P = PAUSE";
        g.drawString(hint, centerX - g.getFontMetrics().stringWidth(hint) / 2, 415);
    }

    @Override
    public void onSpace(Board board) {
        board.setState(new RunningState());
    }

    @Override
    public String getName() {
        return "Ready";
    }
}
