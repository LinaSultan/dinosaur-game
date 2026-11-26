package prakhar17.developer.dinosaurgame.state;

import prakhar17.developer.dinosaurgame.Board;

import java.awt.Graphics;

/**
 * State pattern - State (the interface).
 * Everything the Board (the Context) can ask the current state to do.
 * Each concrete state (Ready, Running, Paused, GameOver) decides by itself
 * what every event means, so the Board has no if/else on the game status.
 */
public interface GameState {

    // Called once when the Board enters this state (shows / hides the buttons)
    void enter(Board board);

    // Called every frame by the Board's paintComponent
    void paint(Board board, Graphics pen);

    // SPACE key
    default void onSpace(Board board) {
    }

    // P key, ESC key, Pause button, Resume button
    default void onPause(Board board) {
    }

    // R key, Restart buttons
    default void onRestart(Board board) {
    }

    // "Change Character" button of the pause menu
    default void onChangeCharacter(Board board) {
    }

    // "End Game" button of the pause menu
    default void onEndGame(Board board) {
    }

    String getName();
}
