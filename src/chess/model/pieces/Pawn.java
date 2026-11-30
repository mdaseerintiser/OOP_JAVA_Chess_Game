package chess.model.pieces;

import chess.model.Alliance;
import chess.model.Board;
import chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Pawn piece supporting single advance, initial double advance,
 * diagonal capture, and en passant.
 */
public class Pawn extends Piece {

    public Pawn(Alliance alliance, Position position) {
        super(alliance, position);
    }

    private Pawn(Alliance alliance, Position position, boolean hasMoved) {
        super(alliance, position, hasMoved);
    }

    @Override
    public List<Position> getPseudoLegalMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        int direction = getAlliance().getPawnDirection();

        // Single step forward
        Position oneStep = getPosition().offset(direction, 0);
        if (oneStep.isValid() && board.getPieceAt(oneStep) == null) {
            moves.add(oneStep);

            // Double step from starting rank
            if (getPosition().getRow() == getAlliance().getPawnStartRow()) {
                Position twoSteps = getPosition().offset(2 * direction, 0);
                if (twoSteps.isValid() && board.getPieceAt(twoSteps) == null) {
                    moves.add(twoSteps);
                }
            }
        }

        // Diagonal captures and en passant
        int[] captureCols = {-1, 1};
        for (int colDelta : captureCols) {
            Position diagonal = getPosition().offset(direction, colDelta);
            if (!diagonal.isValid()) {
                continue;
            }
            Piece target = board.getPieceAt(diagonal);
            if (target != null && target.getAlliance() != getAlliance()) {
                moves.add(diagonal);
            } else if (diagonal.equals(board.getEnPassantTarget())) {
                moves.add(diagonal);
            }
        }

        return moves;
    }

    @Override
    public List<Position> getAttackSquares(Board board) {
        List<Position> attacks = new ArrayList<>();
        int direction = getAlliance().getPawnDirection();
        int[] captureCols = {-1, 1};
        for (int colDelta : captureCols) {
            Position diagonal = getPosition().offset(direction, colDelta);
            if (diagonal.isValid()) {
                attacks.add(diagonal);
            }
        }
        return attacks;
    }

    @Override
    public String getUnicodeSymbol() {
        return getAlliance() == Alliance.WHITE ? "\u2659" : "\u265F";
    }

    @Override
    public String getAlgebraicCode() {
        return "";
    }

    @Override
    public Piece copy() {
        return new Pawn(getAlliance(), getPosition(), hasMoved());
    }
}