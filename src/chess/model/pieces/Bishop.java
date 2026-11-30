package chess.model.pieces;

import chess.model.Alliance;
import chess.model.Board;
import chess.model.Position;

import java.util.List;

/**
 * Bishop piece moving any number of unobstructed squares diagonally.
 */
public class Bishop extends Piece {
    private static final int[][] DIAGONAL_DIRECTIONS = {
        {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    public Bishop(Alliance alliance, Position position) {
        super(alliance, position);
    }

    private Bishop(Alliance alliance, Position position, boolean hasMoved) {
        super(alliance, position, hasMoved);
    }

    @Override
    public List<Position> getPseudoLegalMoves(Board board) {
        return getSlidingMoves(board, DIAGONAL_DIRECTIONS);
    }

    @Override
    public String getUnicodeSymbol() {
        return getAlliance() == Alliance.WHITE ? "\u2657" : "\u265D";
    }

    @Override
    public String getAlgebraicCode() {
        return "B";
    }

    @Override
    public Piece copy() {
        return new Bishop(getAlliance(), getPosition(), hasMoved());
    }
}