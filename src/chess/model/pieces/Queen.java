package chess.model.pieces;

import chess.model.Alliance;
import chess.model.Board;
import chess.model.Position;

import java.util.List;

/**
 * Queen piece combining orthogonal and diagonal sliding movement.
 */
public class Queen extends Piece {
    private static final int[][] ALL_DIRECTIONS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1},
        {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    public Queen(Alliance alliance, Position position) {
        super(alliance, position);
    }

    private Queen(Alliance alliance, Position position, boolean hasMoved) {
        super(alliance, position, hasMoved);
    }

    @Override
    public List<Position> getPseudoLegalMoves(Board board) {
        return getSlidingMoves(board, ALL_DIRECTIONS);
    }

    @Override
    public String getUnicodeSymbol() {
        return getAlliance() == Alliance.WHITE ? "\u2655" : "\u265B";
    }

    @Override
    public String getAlgebraicCode() {
        return "Q";
    }

    @Override
    public Piece copy() {
        return new Queen(getAlliance(), getPosition(), hasMoved());
    }
}