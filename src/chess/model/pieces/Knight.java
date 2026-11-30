package chess.model.pieces;

import chess.model.Alliance;
import chess.model.Board;
import chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Knight piece moving in an L-shape and leaping over intervening pieces.
 */
public class Knight extends Piece {
    private static final int[][] KNIGHT_OFFSETS = {
        {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
        {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };

    public Knight(Alliance alliance, Position position) {
        super(alliance, position);
    }

    private Knight(Alliance alliance, Position position, boolean hasMoved) {
        super(alliance, position, hasMoved);
    }

    @Override
    public List<Position> getPseudoLegalMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        for (int[] offset : KNIGHT_OFFSETS) {
            Position target = getPosition().offset(offset[0], offset[1]);
            if (target.isValid()) {
                Piece occupant = board.getPieceAt(target);
                if (occupant == null || occupant.getAlliance() != getAlliance()) {
                    moves.add(target);
                }
            }
        }
        return moves;
    }

    @Override
    public String getUnicodeSymbol() {
        return getAlliance() == Alliance.WHITE ? "\u2658" : "\u265E";
    }

    @Override
    public String getAlgebraicCode() {
        return "N";
    }

    @Override
    public Piece copy() {
        return new Knight(getAlliance(), getPosition(), hasMoved());
    }
}