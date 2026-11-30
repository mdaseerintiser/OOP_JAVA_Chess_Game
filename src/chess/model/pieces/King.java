package chess.model.pieces;

import chess.model.Alliance;
import chess.model.Board;
import chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * King piece supporting one-square movement in all directions
 * as well as kingside and queenside castling.
 */
public class King extends Piece {
    private static final int[][] KING_OFFSETS = {
        {-1, -1}, {-1, 0}, {-1, 1},
        {0, -1},           {0, 1},
        {1, -1},  {1, 0},  {1, 1}
    };

    public King(Alliance alliance, Position position) {
        super(alliance, position);
    }

    private King(Alliance alliance, Position position, boolean hasMoved) {
        super(alliance, position, hasMoved);
    }

    @Override
    public List<Position> getPseudoLegalMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        for (Position adjacent : getAttackSquares(board)) {
            Piece occupant = board.getPieceAt(adjacent);
            if (occupant == null || occupant.getAlliance() != getAlliance()) {
                moves.add(adjacent);
            }
        }

        // Castling: king must not have moved and must not currently be in check
        if (!hasMoved() && !board.isInCheck(getAlliance())) {
            addCastlingMoves(board, moves);
        }
        return moves;
    }

    @Override
    public List<Position> getAttackSquares(Board board) {
        List<Position> attacks = new ArrayList<>();
        for (int[] offset : KING_OFFSETS) {
            Position target = getPosition().offset(offset[0], offset[1]);
            if (target.isValid()) {
                attacks.add(target);
            }
        }
        return attacks;
    }

    private void addCastlingMoves(Board board, List<Position> moves) {
        int row = getPosition().getRow();
        Alliance enemy = getAlliance().opposite();

        // Kingside castling (e -> g, rook on h -> f)
        Piece kingsideRook = board.getPieceAt(new Position(row, 7));
        if (isEligibleCastlingRook(kingsideRook)) {
            Position transit = new Position(row, 5);
            Position destination = new Position(row, 6);
            if (board.getPieceAt(transit) == null
                    && board.getPieceAt(destination) == null
                    && !board.isSquareAttacked(transit, enemy)
                    && !board.isSquareAttacked(destination, enemy)) {
                moves.add(destination);
            }
        }

        // Queenside castling (e -> c, rook on a -> d)
        Piece queensideRook = board.getPieceAt(new Position(row, 0));
        if (isEligibleCastlingRook(queensideRook)) {
            Position knightSquare = new Position(row, 1);
            Position destination = new Position(row, 2);
            Position transit = new Position(row, 3);
            if (board.getPieceAt(knightSquare) == null
                    && board.getPieceAt(destination) == null
                    && board.getPieceAt(transit) == null
                    && !board.isSquareAttacked(transit, enemy)
                    && !board.isSquareAttacked(destination, enemy)) {
                moves.add(destination);
            }
        }
    }

    private boolean isEligibleCastlingRook(Piece piece) {
        return piece instanceof Rook
                && piece.getAlliance() == getAlliance()
                && !piece.hasMoved();
    }

    @Override
    public String getUnicodeSymbol() {
        return getAlliance() == Alliance.WHITE ? "\u2654" : "\u265A";
    }

    @Override
    public String getAlgebraicCode() {
        return "K";
    }

    @Override
    public Piece copy() {
        return new King(getAlliance(), getPosition(), hasMoved());
    }
}