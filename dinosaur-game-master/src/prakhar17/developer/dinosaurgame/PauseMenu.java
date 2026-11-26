package prakhar17.developer.dinosaurgame;

import prakhar17.developer.dinosaurgame.utils.Theme;

import javax.swing.*;
import java.awt.*;

/** The semi-transparent menu shown in the Paused state. */
class PauseMenu extends JPanel {

    static final int W = 380;
    static final int H = 400;

    PauseMenu(Runnable onResume, Runnable onRestart, Runnable onChangeCharacter, Runnable onEndGame) {
        setLayout(null);
        setOpaque(false);
        setSize(W, H);
        setVisible(false);

        addButton("RESUME", Theme.ORANGE, new Color(245, 140, 70), 105, onResume);
        addButton("RESTART", Theme.BLUE, new Color(60, 140, 210), 175, onRestart);
        addButton("CHANGE CHARACTER", Theme.BLUE, new Color(60, 140, 210), 245, onChangeCharacter);
        addButton("END GAME", Theme.BROWN, new Color(135, 90, 62), 315, onEndGame);
    }

    private void addButton(String text, Color normal, Color hover, int y, Runnable action) {
        JButton button = Theme.button(text, normal, hover, 13f);
        button.setBounds((W - 300) / 2, y, 300, 50);
        button.addActionListener(e -> action.run());
        add(button);
    }

    @Override
    protected void paintComponent(Graphics pen) {
        Graphics2D g = (Graphics2D) pen;

        g.setColor(new Color(244, 232, 204, 225));                // semi-transparent card
        g.fillRoundRect(0, 0, W - 1, H - 1, 24, 24);
        g.setColor(Theme.BLUE);
        g.setStroke(new BasicStroke(4));
        g.drawRoundRect(2, 2, W - 5, H - 5, 24, 24);

        Theme.drawTitle(g, "PAUSED", W / 2, 70, 28f);
    }
}
