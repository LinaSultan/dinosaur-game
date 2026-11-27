
package prakhar17.developer.dinosaurgame.components;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;
import javax.imageio.ImageIO;
import prakhar17.developer.dinosaurgame.utils.GameConstants;

public class Dinosaur implements GameConstants, Prototype, Player {

    private final BufferedImage spriteImage;
    private final BufferedImage[] dinosaurRunImages;
    private BufferedImage dinosaurDeadImage;

    private int index;
    private int y;
    private boolean isJumping;
    private boolean girl;

    public boolean isJumping() {
        return isJumping;
    }

    public Dinosaur() throws IOException {
        spriteImage = ImageIO.read(
                Objects.requireNonNull(
                        getClass().getResource("/resource/sprite-dino.png")
                )
        );

        dinosaurRunImages = new BufferedImage[4];
        dinosaurDeadImage = spriteImage.getSubimage(1690, 1, 89, 96);

        loadRunImages();

        index = 0;
        y = GROUND;
        isJumping = false;
        girl = false;
    }

    // Copy constructor used by the Prototype pattern
    private Dinosaur(Dinosaur source) {
        spriteImage = source.spriteImage;
        dinosaurRunImages = source.dinosaurRunImages.clone();
        dinosaurDeadImage = source.dinosaurDeadImage;

        index = source.index;
        y = source.y;
        isJumping = source.isJumping;
        girl = source.girl;
    }

    private void loadRunImages() {
        dinosaurRunImages[0] = spriteImage.getSubimage(1338, 1, 89, 96);
        dinosaurRunImages[1] = spriteImage.getSubimage(1425, 1, 89, 96);
        dinosaurRunImages[2] = spriteImage.getSubimage(1513, 1, 89, 96);
        dinosaurRunImages[3] = spriteImage.getSubimage(1601, 1, 89, 96);
    }

    @Override
    public Dinosaur clone() {
        return new Dinosaur(this);
    }

    public Dinosaur asGirl() {
        Dinosaur copy = clone();
        copy.girl = true;

        // ===== GIRL DINO COLOR: change the numbers (red, green, blue) =====
        Color girlColor = new Color(232, 90, 140);          // pink
        Color boyColor  = new Color(36, 122, 138);          // teal (don't change)
        for (int i = 0; i < copy.dinosaurRunImages.length; i++) {
            copy.dinosaurRunImages[i] = recolor(copy.dinosaurRunImages[i], boyColor, girlColor);
        }
        copy.dinosaurDeadImage = recolor(copy.dinosaurDeadImage, boyColor, girlColor);
        return copy;
    }

    // Returns a new image where every pixel of colour "from" becomes "to"
    private static BufferedImage recolor(BufferedImage src, Color from, Color to) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < src.getWidth(); x++) {
            for (int y = 0; y < src.getHeight(); y++) {
                int argb = src.getRGB(x, y);
                if ((argb & 0xFFFFFF) == (from.getRGB() & 0xFFFFFF)) {
                    argb = (argb & 0xFF000000) | (to.getRGB() & 0xFFFFFF);
                }
                out.setRGB(x, y, argb);
            }
        }
        return out;
    }

    public void printRun(Graphics pen) {
        if (index > 3) {
            index = 0;
        }

        BufferedImage currentRunImage = dinosaurRunImages[index];
        int x = GW - 1100;

        pen.drawImage(
                currentRunImage, x, y,
                currentRunImage.getWidth(),
                currentRunImage.getHeight(), null
        );

        drawBow(pen, x, y);
        index++;
    }

    public void printDead(Graphics pen) {
        int x = GW - 1100;

        pen.drawImage(
                dinosaurDeadImage, x, y,
                dinosaurDeadImage.getWidth(),
                dinosaurDeadImage.getHeight(), null
        );

        drawBow(pen, x, y);
    }

    public void drawPreview(Graphics pen, int x, int y, int scale) {
        Graphics2D g = (Graphics2D) pen.create();
        g.translate(x, y);
        g.scale(scale, scale);
        g.drawImage(dinosaurRunImages[0], 0, 0, null);
        drawBow(g, 0, 0);
        g.dispose();
    }

    private void drawBow(Graphics pen, int x, int y) {
        if (!girl) {
            return;
        }

        Graphics2D g = (Graphics2D) pen.create();

        g.setColor(Color.RED);

        // Bow at the upper back edge of the head
        g.fillOval(x + 38, y - 2, 8, 6);
        g.fillOval(x + 46, y - 2, 8, 6);
        g.fillOval(x + 43, y + 1, 5, 5);

        g.dispose();
    }

    public void jump() {
        if (isJumping) {
            return;
        }

        int jumpForce = 250;
        y = y - jumpForce;
        isJumping = true;
    }

    public void fall() {
        if (y < GROUND) {
            y = y - GRAVITY;
        } else if (y == GROUND) {
            isJumping = false;
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(GW - 1100, y, 89, 96);
    }

    public void reset() {
        y = GROUND;
        isJumping = false;
        index = 0;
    }

    // Added for the Decorator pattern (Stage 2): jump with a chosen force
    public void jump(int jumpForce) {
        if (isJumping) {
            return;
        }

        y = y - jumpForce;
        isJumping = true;
    }

    // Added for the Decorator pattern (Stage 2): a plain dinosaur dies when it hits an obstacle
    public boolean isInvincible() {
        return false;
    }
}
