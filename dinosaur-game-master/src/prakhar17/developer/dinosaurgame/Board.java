
package prakhar17.developer.dinosaurgame;

import prakhar17.developer.dinosaurgame.components.*;
import prakhar17.developer.dinosaurgame.powerup.PowerUpFacade;
import prakhar17.developer.dinosaurgame.state.GameState;
import prakhar17.developer.dinosaurgame.state.ReadyState;
import prakhar17.developer.dinosaurgame.utils.GameConstants;
import prakhar17.developer.dinosaurgame.utils.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * State pattern - Context.
 * The Board keeps the current GameState (Ready, Running, Paused or GameOver) and
 * hands every event (key, button, every frame) to it. The game itself
 * (moving and drawing the world) stays in the Board and the states decide when to use it.
 */
public class Board extends JPanel implements GameConstants {

    private Timer timer;
    private final Ground ground;
    private final Top top;
    private final Dinosaur dino;
    private Player player;                  // the dinosaur, possibly wrapped by a decorator
    private final PowerUpFacade powerUps;   // Facade: food, score and power-ups
    private final Cloud cloud;
    private final GameOver gameOver;
    private final int speed;
    private Obstacle obstacle;
    private ObstacleCreator obstacleCreator;
    private boolean nextIsBird = true;

    private GameState state;                // State pattern: the current state
    private final BufferedImage frame = new BufferedImage(GW, GH, BufferedImage.TYPE_INT_RGB);   // the last drawn frame
    private JButton restartButton;
    private JButton pauseButton;
    private PauseMenu pauseMenu;
    private final Set<Integer> heldKeys = new HashSet<>();   // keys that are being held down
    private Runnable onChangeCharacter;     // set by GameFrame: go back to the character screen

    protected Board(Dinosaur dino) throws IOException {
        speed = 50;

        top = new Top();
        this.dino = dino;
        this.player = dino;
        powerUps = new PowerUpFacade();
        ground = new Ground();
        cloud = new Cloud();
        gameOver = new GameOver();
        obstacleCreator = new CactusCreator();
        obstacle = obstacleCreator.createObstacle();

        setFocusable(true);
        setLayout(null);
        bindEvents();
        createRestartButton();
        createPauseButton();
        createPauseMenu();
        setState(new ReadyState());
        gameLoop();
    }

    // ------------------------------------------------------------------
    // State pattern: the Board only asks the current state what to do
    // ------------------------------------------------------------------

    public void setState(GameState newState) {
        state = newState;
        state.enter(this);
    }

    @Override
    protected void paintComponent(Graphics pen) {
        super.paintComponent(pen);
        state.paint(this, pen);
    }

    private void bindEvents() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (code != KeyEvent.VK_SPACE && !heldKeys.add(code)) {
                    return;                      // key is held down: ignore the repeated events (P would flicker)
                }
                switch (code) {
                    case KeyEvent.VK_SPACE -> state.onSpace(Board.this);
                    case KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> state.onPause(Board.this);
                    case KeyEvent.VK_R -> state.onRestart(Board.this);
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                heldKeys.remove(e.getKeyCode());
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                heldKeys.clear();                // a release may be missed when the window loses focus
            }
        });
    }

    // ------------------------------------------------------------------
    // What the states can ask the Board to do
    // ------------------------------------------------------------------

    /** One game step: move everything, draw it into the frame buffer. Returns true if the dinosaur crashed. */
    public boolean playFrame() {
        Graphics2D pen = frame.createGraphics();

        printBackground(pen);
        cloud.printCloud(pen);
        ground.moveGroundBySpeed(speed);

        obstacle.draw(pen);
        obstacle.move(speed);

        if (obstacle.getBounds().x + obstacle.getBounds().width < 0) {
            powerUps.onObstaclePassed();
            try {
                createNextObstacle();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        try {
            top.printTop(pen);
            ground.printGround(pen);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        if (!player.isInvincible()) {
            player = dino;                              // shield time is over: back to the plain dinosaur
        }
        powerUps.update(speed);
        powerUps.collect(player.getBounds());

        if (!player.isInvincible() && powerUps.shouldGrantShield()) {
            player = new ShieldDecorator(player);       // Decorator: wrap the dinosaur with a shield
        }

        powerUps.draw(pen);
        player.fall();

        boolean crashed = player.getBounds().intersects(obstacle.getBounds()) && !player.isInvincible();
        if (crashed) {
            gameOver.printGameOver(pen);
            player.printDead(pen);
        } else {
            player.printRun(pen);
        }

        pen.dispose();
        return crashed;
    }

    /** The "waiting to start" picture: nothing moves, the dinosaur just stands. */
    public void paintIdleFrame() {
        Graphics2D pen = frame.createGraphics();

        printBackground(pen);
        cloud.printCloud(pen);
        try {
            top.printTop(pen);
            ground.printGround(pen);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        powerUps.draw(pen);
        dino.drawPreview(pen, GW - 1100, GROUND, 1);

        pen.dispose();
    }

    /** Puts the last drawn frame on the screen. */
    public void showFrame(Graphics pen) {
        pen.drawImage(frame, 0, 0, null);
    }

    public void jump() {
        player.jump(powerUps.getJumpForce());
    }

    /** The game was paused for pausedTime ms: the shield and the powers must not run out during it. */
    public void giveBackPausedTime(long pausedTime) {
        powerUps.extendTimers(pausedTime);
        player.extendTime(pausedTime);
    }

    public void restartGame() {
        try {
            obstacleCreator = new CactusCreator();
            obstacle = obstacleCreator.createObstacle();
            nextIsBird = true;
            player = dino;          // drop any shield
            dino.reset();
            powerUps.reset();
            ground.reset();
            requestFocusInWindow();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /** Pause menu: Change Character. */
    public void changeCharacter() {
        timer.stop();
        if (onChangeCharacter != null) {
            onChangeCharacter.run();
        }
    }

    /** Pause menu: End Game. */
    public void endGame() {
        System.exit(0);
    }

    public void setOnChangeCharacter(Runnable onChangeCharacter) {
        this.onChangeCharacter = onChangeCharacter;
    }

    /** Each state chooses which controls are visible. */
    public void showControls(boolean pause, boolean menu, boolean restart) {
        pauseButton.setVisible(pause);
        pauseMenu.setVisible(menu);
        restartButton.setVisible(restart);
    }

    // ------------------------------------------------------------------
    // Drawing helpers, game loop, buttons
    // ------------------------------------------------------------------

    private void printBackground(Graphics pen) {
        Theme.paintScenery((Graphics2D) pen, GW, GH, GH - 100);   // sky, mountains, soil
    }

    private void gameLoop() {
        timer = new Timer(DELAY, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                repaint();
            }
        });
        timer.start();
    }

    private void createNextObstacle() throws IOException {
        if (nextIsBird) {
            obstacleCreator = new BirdCreator();
        } else {
            obstacleCreator = new CactusCreator();
        }

        obstacle = obstacleCreator.createObstacle();
        nextIsBird = !nextIsBird;
    }

    private void createRestartButton() {
        restartButton = Theme.button("RESTART", Theme.ORANGE, new Color(245, 140, 70), 14f);
        restartButton.setVisible(false);
        restartButton.addActionListener(e -> state.onRestart(this));
        add(restartButton);
    }

    private void createPauseButton() {
        pauseButton = Theme.button("II", Theme.ORANGE, new Color(245, 140, 70), 14f);
        pauseButton.setMargin(new Insets(0, 0, 0, 0));      // small button: no extra space around the text
        pauseButton.setVisible(false);
        pauseButton.addActionListener(e -> state.onPause(this));
        add(pauseButton);
    }

    private void createPauseMenu() {
        pauseMenu = new PauseMenu(
                () -> state.onPause(this),          // Resume
                () -> state.onRestart(this),        // Restart
                () -> state.onChangeCharacter(this),    // Change Character
                () -> state.onEndGame(this));           // End Game
        add(pauseMenu);
    }

    @Override
    public void doLayout() {
        int w = getWidth();
        int h = getHeight();
        restartButton.setBounds((w - 190) / 2, 350, 190, 45);
        pauseButton.setBounds(w - 75, 5, 48, 34);                                  // top right corner
        pauseMenu.setBounds((w - PauseMenu.W) / 2, (h - PauseMenu.H) / 2, PauseMenu.W, PauseMenu.H);
    }
}
