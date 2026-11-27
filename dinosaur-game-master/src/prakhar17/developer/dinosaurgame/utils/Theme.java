package prakhar17.developer.dinosaurgame.utils;

import javax.swing.JButton;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.InputStream;

/**
 * One place for the whole look of the game (colours, pixel font, scenery),
 * so the game matches the "Dino Runner" report theme.
 * To change the theme later, only this file needs to be edited.
 */
public final class Theme {

    private Theme() {}

    // ---- palette taken from the report cover ----
    public static final Color SKY_TOP   = new Color(110, 178, 228);
    public static final Color SKY_LOW   = new Color(244, 232, 204);   // cream / sand
    public static final Color MOUNTAIN  = new Color(226, 190, 140);
    public static final Color ORANGE    = new Color(232, 112, 42);
    public static final Color BLUE      = new Color(31, 111, 178);
    public static final Color BROWN     = new Color(92, 58, 40);
    public static final Color SOIL      = new Color(150, 100, 62);
    public static final Color CREAM     = new Color(244, 232, 204);

    // ---- pixel font (already in /resource) ----
    private static final Font BASE_FONT = loadFont();

    public static Font pixel(float size) {
        return BASE_FONT.deriveFont(size);
    }

    private static Font loadFont() {
        try (InputStream in = Theme.class.getResourceAsStream("/resource/PressStart2P-Regular.ttf")) {
            if (in != null) {
                return Font.createFont(Font.TRUETYPE_FONT, in);
            }
        } catch (Exception ignored) {
        }
        return new Font("Monospaced", Font.BOLD, 12);
    }

    /** Sky gradient + pixel mountains + brown soil. groundY = y where the ground line is. */
    public static void paintScenery(Graphics2D g, int w, int h, int groundY) {
        g.setPaint(new GradientPaint(0, 0, SKY_TOP, 0, groundY, SKY_LOW));
        g.fillRect(0, 0, w, groundY);

        mountain(g, (int) (w * 0.12), groundY, 300, 170);
        mountain(g, (int) (w * 0.50), groundY, 260, 120);
        mountain(g, (int) (w * 0.86), groundY, 320, 190);

        g.setColor(SOIL);                                   // soil under the ground line
        g.fillRect(0, groundY, w, h - groundY);
    }

    /** Stepped (pixel-style) mountain made of rectangles. */
    private static void mountain(Graphics2D g, int centerX, int baseY, int halfWidth, int height) {
        g.setColor(MOUNTAIN);
        int step = 16;
        for (int i = 0; i * step < height; i++) {
            int half = halfWidth - (i * step * halfWidth) / height;
            g.fillRect(centerX - half, baseY - (i + 1) * step, half * 2, step);
        }
    }

    /** Title text in orange with a blue pixel shadow, like the report cover. */
    public static void drawTitle(Graphics2D g, String text, int centerX, int y, float size) {
        g.setFont(pixel(size));
        int x = centerX - g.getFontMetrics().stringWidth(text) / 2;
        g.setColor(BLUE);
        g.drawString(text, x + 4, y + 4);
        g.setColor(ORANGE);
        g.drawString(text, x, y);
    }

    /** A flat pixel-style button (never takes the keyboard focus, so SPACE still reaches the game). */
    public static JButton button(String text, Color normal, Color hover, float fontSize) {
        JButton button = new JButton(text);
        button.setFont(pixel(fontSize));
        button.setForeground(Color.WHITE);
        button.setBackground(normal);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normal);
            }
        });
        return button;
    }
}
