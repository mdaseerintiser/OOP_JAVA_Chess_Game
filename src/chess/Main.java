package chess;

import chess.ui.SwingChess;

import javax.swing.SwingUtilities;

/**
 * Application entry point launching the Swing Chess GUI on the Event Dispatch Thread.
 */
public final class Main {

    private Main() {
        // Utility entry class should not be instantiated
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SwingChess chessWindow = new SwingChess();
            chessWindow.setVisible(true);
        });
    }
}