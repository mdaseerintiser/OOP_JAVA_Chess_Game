package chess.model;

import java.util.Objects;

/**
 * Immutable coordinate on an 8x8 chessboard.
 * Row 0 corresponds to rank 8 (Black's back rank); column 0 corresponds to file 'a'.
 */
public final class Position {
    private final int row;
    private final int col;

    /**
     * Constructs a board position.
     *
     * @param row zero-based row index (0 to 7)
     * @param col zero-based column index (0 to 7)
     */
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    /** Returns true if this position lies within the 8x8 board bounds. */
    public boolean isValid() {
        return row >= 0 && row < Board.BOARD_SIZE
                && col >= 0 && col < Board.BOARD_SIZE;
    }

    /** Returns a new Position shifted by the specified row and column deltas. */
    public Position offset(int rowDelta, int colDelta) {
        return new Position(row + rowDelta, col + colDelta);
    }

    /** Converts this coordinate to standard algebraic notation (e.g., "e4"). */
    public String toAlgebraic() {
        char file = (char) ('a' + col);
        int rank = Board.BOARD_SIZE - row;
        return "" + file + rank;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Position)) {
            return false;
        }
        Position that = (Position) other;
        return row == that.row && col == that.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return toAlgebraic();
    }
}