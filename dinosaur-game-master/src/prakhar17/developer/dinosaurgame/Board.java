
package prakhar17.developer.dinosaurgame;

import prakhar17.developer.dinosaurgame.components.*;
import prakhar17.developer.dinosaurgame.powerup.PowerUpFacade;
import prakhar17.developer.dinosaurgame.state.GameState;
import prakhar17.developer.dinosaurgame.state.ReadyState;
import prakhar17.developer.dinosaurgame.strategy.DifficultyStrategy;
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
 * Strategy pattern - controls game difficulty.
 */
public class Board extends JPanel implements GameConstants {

    private Timer timer;

    private final Ground ground;
    private final Top top;
    private final Dinosaur dino;

    private Player player;

    private final PowerUpFacade powerUps;
    private final Cloud cloud;
    private final GameOver gameOver;

    // Strategy pattern
    private final DifficultyStrategy difficultyStrategy;
    private final int speed;

    private Obstacle obstacle;
    private ObstacleCreator obstacleCreator;

    private boolean nextIsBird = true;

    // Obstacle spawn control
    private int obstacleFramesToWait = 0;

    private GameState state;

    private final BufferedImage frame =
            new BufferedImage(GW, GH, BufferedImage.TYPE_INT_RGB);

    private JButton restartButton;
    private JButton pauseButton;
    private PauseMenu pauseMenu;

    private final Set<Integer> heldKeys = new HashSet<>();

    private Runnable onChangeCharacter;

    // Constructor with selected difficulty
    protected Board(Dinosaur dino, DifficultyStrategy strategy)
            throws IOException {

        this.dino = dino;

        // Strategy pattern: get settings from selected strategy
        this.difficultyStrategy = strategy;
        this.speed = strategy.getGameSpeed();

        this.player = dino;

        top = new Top();

        powerUps = new PowerUpFacade();

        // Configure food appearance according to difficulty
        int fruitInterval = strategy.getFruitSpawnInterval();

        powerUps.setFoodSpawnInterval(
                fruitInterval,
                fruitInterval
        );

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
    // State pattern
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
                    return;
                }

                switch (code) {

                    case KeyEvent.VK_SPACE ->
                            state.onSpace(Board.this);

                    case KeyEvent.VK_P, KeyEvent.VK_ESCAPE ->
                            state.onPause(Board.this);

                    case KeyEvent.VK_R ->
                            state.onRestart(Board.this);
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
                heldKeys.clear();
            }
        });
    }

    // ------------------------------------------------------------------
    // Game logic
    // ------------------------------------------------------------------

    /**
     * One game step.
     * Returns true if the dinosaur crashed.
     */
    public boolean playFrame() {

        Graphics2D pen = frame.createGraphics();

        printBackground(pen);

        cloud.printCloud(pen);

        ground.moveGroundBySpeed(speed);

        // Move and draw the current obstacle
        if (obstacle != null) {

            obstacle.draw(pen);
            obstacle.move(speed);

            // Check whether the obstacle left the screen
            if (obstacle.getBounds().x
                    + obstacle.getBounds().width < 0) {

                powerUps.onObstaclePassed();

                obstacle = null;

                // Set the waiting time according to difficulty
                obstacleFramesToWait =
                        getObstacleDelayFrames();
            }
        }

        // Create the next obstacle after the waiting time
        if (obstacle == null) {

            if (obstacleFramesToWait > 0) {
                obstacleFramesToWait--;
            }

            if (obstacleFramesToWait <= 0) {
                try {
                    createNextObstacle();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        try {
            top.printTop(pen);
            ground.printGround(pen);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Shield handling
        if (!player.isInvincible()) {
            player = dino;
        }

        // Food and power-up system
        powerUps.update(speed);

        powerUps.collect(player.getBounds());

        if (!player.isInvincible()
                && powerUps.shouldGrantShield()) {

            player = new ShieldDecorator(player);
        }

        powerUps.draw(pen);

        player.fall();

        // Collision detection
        boolean crashed = obstacle != null
                && player.getBounds().intersects(obstacle.getBounds())
                && !player.isInvincible();

        if (crashed) {

            gameOver.printGameOver(pen);
            player.printDead(pen);

        } else {

            player.printRun(pen);
        }

        pen.dispose();

        return crashed;
    }

    /**
     * Convert the obstacle interval from milliseconds to frames.
     */
    private int getObstacleDelayFrames() {

        int interval =
                difficultyStrategy.getObstacleSpawnInterval();

        if (interval <= 0) {
            return 0;
        }

        return Math.max(1, interval / DELAY);
    }

    /**
     * The waiting-to-start picture.
     */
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

        dino.drawPreview(
                pen,
                GW - 1100,
                GROUND,
                1
        );

        pen.dispose();
    }

    /**
     * Draw the last frame on the screen.
     */
    public void showFrame(Graphics pen) {
        pen.drawImage(frame, 0, 0, null);
    }

    public void jump() {
        player.jump(powerUps.getJumpForce());
    }

    /**
     * Extend active timers when the game was paused.
     */
    public void giveBackPausedTime(long pausedTime) {

        powerUps.extendTimers(pausedTime);

        player.extendTime(pausedTime);
    }

    // ------------------------------------------------------------------
    // Restart
    // ------------------------------------------------------------------

    public void restartGame() {

        try {

            obstacleCreator = new CactusCreator();

            obstacle = obstacleCreator.createObstacle();

            nextIsBird = true;

            obstacleFramesToWait = 0;

            player = dino;

            dino.reset();

            powerUps.reset();

            ground.reset();

            requestFocusInWindow();

        } catch (IOException e) {

            throw new RuntimeException(e);
        }
    }

    // ------------------------------------------------------------------
    // Pause menu actions
    // ------------------------------------------------------------------

    public void changeCharacter() {

        timer.stop();

        if (onChangeCharacter != null) {
            onChangeCharacter.run();
        }
    }

    public void endGame() {
        System.exit(0);
    }

    public void setOnChangeCharacter(Runnable onChangeCharacter) {
        this.onChangeCharacter = onChangeCharacter;
    }

    /**
     * Show or hide game controls.
     */
    public void showControls(
            boolean pause,
            boolean menu,
            boolean restart) {

        pauseButton.setVisible(pause);

        pauseMenu.setVisible(menu);

        restartButton.setVisible(restart);
    }

    // ------------------------------------------------------------------
    // Drawing helpers and game loop
    // ------------------------------------------------------------------

    private void printBackground(Graphics pen) {

        Theme.paintScenery(
                (Graphics2D) pen,
                GW,
                GH,
                GH - 100
        );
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

    // Factory Method: create the next obstacle
    private void createNextObstacle() throws IOException {

        if (nextIsBird) {

            obstacleCreator = new BirdCreator();

        } else {

            obstacleCreator = new CactusCreator();
        }

        obstacle = obstacleCreator.createObstacle();

        nextIsBird = !nextIsBird;
    }

    // ------------------------------------------------------------------
    // Buttons
    // ------------------------------------------------------------------

    private void createRestartButton() {

        restartButton = Theme.button(
                "RESTART",
                Theme.ORANGE,
                new Color(245, 140, 70),
                14f
        );

        restartButton.setVisible(false);

        restartButton.addActionListener(
                e -> state.onRestart(this)
        );

        add(restartButton);
    }

    private void createPauseButton() {

        pauseButton = Theme.button(
                "II",
                Theme.ORANGE,
                new Color(245, 140, 70),
                14f
        );

        pauseButton.setMargin(
                new Insets(0, 0, 0, 0)
        );

        pauseButton.setVisible(false);

        pauseButton.addActionListener(
                e -> state.onPause(this)
        );

        add(pauseButton);
    }

    private void createPauseMenu() {

        pauseMenu = new PauseMenu(

                () -> state.onPause(this),

                () -> state.onRestart(this),

                () -> state.onChangeCharacter(this),

                () -> state.onEndGame(this)
        );

        add(pauseMenu);
    }

    @Override
    public void doLayout() {

        int w = getWidth();

        int h = getHeight();

        restartButton.setBounds(
                (w - 190) / 2,
                350,
                190,
                45
        );

        pauseButton.setBounds(
                w - 75,
                5,
                48,
                34
        );

        pauseMenu.setBounds(
                (w - PauseMenu.W) / 2,
                (h - PauseMenu.H) / 2,
                PauseMenu.W,
                PauseMenu.H
        );
    }
}
