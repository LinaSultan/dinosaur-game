
package prakhar17.developer.dinosaurgame;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.swing.*;
import prakhar17.developer.dinosaurgame.components.Dinosaur;
import prakhar17.developer.dinosaurgame.strategy.*;
import prakhar17.developer.dinosaurgame.utils.GameConstants;
import prakhar17.developer.dinosaurgame.utils.Theme;

public class GameFrame extends JFrame implements GameConstants {

    private static final Font PIXEL = Theme.pixel(12f);

    public GameFrame() {
        setSize(GW, GH);
        setTitle(TITLE);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        showCharacterSelection();
        setVisible(true);
    }

    private static class MenuPanel extends JPanel {

        private final BufferedImage cloud;
        private final BufferedImage cactusSmall;
        private final BufferedImage cactusBig;
        private final BufferedImage ground;

        MenuPanel() throws IOException {
            BufferedImage sprite = ImageIO.read(
                    Objects.requireNonNull(
                            GameFrame.class.getResource("/resource/sprite-dino.png")));

            ground = ImageIO.read(
                    Objects.requireNonNull(
                            GameFrame.class.getResource("/resource/ground-dino.png")));

            cloud = sprite.getSubimage(164, 0, 96, 31);
            cactusSmall = sprite.getSubimage(445, 1, 35, 72);
            cactusBig = sprite.getSubimage(651, 1, 51, 98);
        }

        @Override
        protected void paintComponent(Graphics pen) {
            super.paintComponent(pen);

            Graphics2D g = (Graphics2D) pen;
            int w = getWidth();
            int h = getHeight();
            int groundY = h - 70;

            Theme.paintScenery(g, w, h, groundY);

            g.drawImage(cloud, 40, 40, 192, 62, null);
            g.drawImage(cloud, w - 232, 90, 192, 62, null);

            int srcW = Math.min(ground.getWidth(), w);
            g.drawImage(
                    ground,
                    0, groundY, w, groundY + 48,
                    0, 0, srcW, 24,
                    null
            );

            g.drawImage(cactusBig, 60, groundY + 10 - 98, null);
            g.drawImage(cactusSmall, 125, groundY + 10 - 72, null);
            g.drawImage(cactusSmall, w - 160, groundY + 10 - 72, null);
            g.drawImage(cactusBig, w - 115, groundY + 10 - 98, null);
        }
    }

    // Character selection screen
    private void showCharacterSelection() {
        try {
            Dinosaur boy = new Dinosaur();
            Dinosaur girl = new Dinosaur().asGirl();

            JPanel panel = new MenuPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

            JLabel title = new JLabel("DINO RUNNER") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setFont(getFont());

                    int baseline = getInsets().top
                            + g2.getFontMetrics().getAscent();

                    Theme.drawTitle(
                            g2,
                            getText(),
                            (getWidth() - 8) / 2,
                            baseline,
                            getFont().getSize2D()
                    );
                }
            };

            title.setBorder(
                    BorderFactory.createEmptyBorder(0, 0, 8, 8));

            title.setFont(PIXEL.deriveFont(40f));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel message = new JLabel("CHOOSE YOUR CHARACTER");
            message.setFont(PIXEL.deriveFont(12f));
            message.setForeground(Theme.BLUE);
            message.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel row = new JPanel(
                    new FlowLayout(FlowLayout.CENTER, 40, 0));

            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
            row.setAlignmentX(Component.CENTER_ALIGNMENT);

            row.add(new CharacterCard(
                    boy,
                    "Boy",
                    () -> showDifficultySelection(false)
            ));

            row.add(new CharacterCard(
                    girl,
                    "Girl",
                    () -> showDifficultySelection(true)
            ));

            panel.add(Box.createVerticalGlue());
            panel.add(title);
            panel.add(Box.createVerticalStrut(15));
            panel.add(message);
            panel.add(Box.createVerticalStrut(30));
            panel.add(row);
            panel.add(Box.createVerticalGlue());

            setContentPane(panel);
            revalidate();
            repaint();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Difficulty selection screen
    private void showDifficultySelection(boolean girl) {
        try {
            JPanel panel = new MenuPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

            JLabel title = new JLabel("CHOOSE DIFFICULTY");
            title.setFont(PIXEL.deriveFont(25f));
            title.setForeground(Theme.BLUE);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel message = new JLabel("SELECT YOUR LEVEL");
            message.setFont(PIXEL.deriveFont(12f));
            message.setForeground(Theme.BROWN);
            message.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel row = new JPanel(
                    new FlowLayout(FlowLayout.CENTER, 20, 0));

            row.setOpaque(false);

            JButton easyButton = createDifficultyButton("EASY");
            JButton normalButton = createDifficultyButton("NORMAL");
            JButton hardButton = createDifficultyButton("HARD");

            easyButton.addActionListener(e ->
                    startGame(girl, new EasyStrategy()));

            normalButton.addActionListener(e ->
                    startGame(girl, new NormalStrategy()));

            hardButton.addActionListener(e ->
                    startGame(girl, new HardStrategy()));

            row.add(easyButton);
            row.add(normalButton);
            row.add(hardButton);

            panel.add(Box.createVerticalGlue());
            panel.add(title);
            panel.add(Box.createVerticalStrut(15));
            panel.add(message);
            panel.add(Box.createVerticalStrut(30));
            panel.add(row);
            panel.add(Box.createVerticalGlue());

            setContentPane(panel);
            revalidate();
            repaint();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Create difficulty buttons
    private JButton createDifficultyButton(String text) {
        JButton button = new JButton(text);

        button.setFont(PIXEL.deriveFont(14f));
        button.setForeground(Theme.BROWN);
        button.setBackground(Theme.CREAM);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(125, 55));

        return button;
    }

    // Start game with selected character and difficulty
    private void startGame(boolean girl, DifficultyStrategy strategy) {
        try {
            Dinosaur prototype = new Dinosaur();

            Dinosaur selectedDinosaur = girl
                    ? prototype.asGirl()
                    : prototype.clone();

            Board board = new Board(selectedDinosaur, strategy);

            board.setOnChangeCharacter(this::showCharacterSelection);

            setContentPane(board);
            revalidate();
            board.requestFocusInWindow();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Character selection card
    private static class CharacterCard extends JPanel {

        private final Dinosaur dino;
        private final String name;
        private boolean hover = false;

        CharacterCard(Dinosaur dino, String name, Runnable onSelect) {
            this.dino = dino;
            this.name = name;

            setOpaque(false);
            setPreferredSize(new Dimension(220, 280));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    onSelect.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics pen) {
            super.paintComponent(pen);

            Graphics2D g = (Graphics2D) pen;

            g.setColor(hover
                    ? new Color(255, 246, 224)
                    : Theme.CREAM);

            g.fillRoundRect(
                    0, 0, getWidth() - 1, getHeight() - 1,
                    20, 20
            );

            g.setColor(hover ? Theme.ORANGE : Theme.BLUE);
            g.setStroke(new BasicStroke(4));

            g.drawRoundRect(
                    1, 1, getWidth() - 3, getHeight() - 3,
                    20, 20
            );

            dino.drawPreview(
                    g,
                    (getWidth() - 178) / 2,
                    40,
                    2
            );

            g.setColor(Theme.BROWN);
            g.setFont(PIXEL.deriveFont(18f));

            int textWidth = g.getFontMetrics().stringWidth(name);

            g.drawString(
                    name,
                    (getWidth() - textWidth) / 2,
                    262
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameFrame::new);
    }
}
