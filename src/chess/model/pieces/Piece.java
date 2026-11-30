package chess.model.pieces;

import chess.model.Alliance;
import chess.model.Board;
import chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class representing any chess piece.
 * Demonstrates abstraction, encapsulation, and shared ray-casting behavior
 * for sliding pieces while delegating piece-specific movement rules to subclasses.
 */
public abstract class Piece {
    private final Alliance alliance;
    private Position position;
    private boolean hasMoved;

    protected Piece(Alliance alliance, Position position) {
        this(alliance, position, false);
    }

    protected Piece(Alliance alliance, Position position, boolean hasMoved) {
        this.alliance = alliance;
        this.position = position;
        this.hasMoved = hasMoved;
    }

    public Alliance getAlliance() {
        return alliance;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void markMoved() {
        this.hasMoved = true;
    }

    /**
     * Generates all candidate moves allowed by this piece's movement pattern
     * before filtering for king safety.
     */
    public abstract List<Position> getPseudoLegalMoves(Board board);

    /**
     * Returns all squares currently attacked by this piece.
     * Pawns and Kings override this to avoid diagonal/castling recursion edge cases.
     */
    public List<Position> getAttackSquares(Board board) {
        return getPseudoLegalMoves(board);
    }

    /** Returns the Unicode chess glyph for rendering in the Swing UI. */
    public abstract String getUnicodeSymbol();

    /** Returns the algebraic notation prefix (empty string for pawns). */
    public abstract String getAlgebraicCode();

    /** Returns a deep copy of this piece for move-simulation boards. */
    public abstract Piece copy();

    /**
     * Shared helper for sliding pieces (Rook, Bishop, Queen).
     * Traces rays outward in each direction until hitting the board edge or another piece.
     */
    protected List<Position> getSlidingMoves(Board board, int[][] directions) {
        List<Position> moves = new ArrayList<>();
        for (int[] dir : directions) {
            Position current = getPosition().offset(dir[0], dir[1]);
            while (current.isValid()) {
                Piece occupant = board.getPieceAt(current);
                if (occupant == null) {
                    moves.add(current);
                } else {
                    if (occupant.getAlliance() != getAlliance()) {
                        moves.add(current);
                    }
                    break;
                }
                current = current.offset(dir[0], dir[1]);
            }
        }
        return moves;
    }
}