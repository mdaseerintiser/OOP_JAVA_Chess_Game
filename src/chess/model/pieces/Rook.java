package chess.model.pieces;

import chess.model.Alliance;
import chess.model.Board;
import chess.model.Position;

import java.util.List;

/**
 * Rook piece moving any number of unobstructed squares orthogonally.
 */
public class Rook extends Piece {
    private static final int[][] ORTHOGONAL_DIRECTIONS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    public Rook(Alliance alliance, Position position) {
        super(alliance, position);
    }

    private Rook(Alliance alliance, Position position, boolean hasMoved) {
        super(alliance, position, hasMoved);
    }

    @Override
    public List<Position> getPseudoLegalMoves(Board board) {
        return getSlidingMoves(board, ORTHOGONAL_DIRECTIONS);
    }

    @Override
    public String getUnicodeSymbol() {
        return getAlliance() == Alliance.WHITE ? "\u2656" : "\u265C";
    }

    @Override
    public String getAlgebraicCode() {
        return "R";
    }

    @Override
    public Piece copy() {
        return new Rook(getAlliance(), getPosition(), hasMoved());
    }
}