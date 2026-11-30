package chess.model;

import chess.model.pieces.Bishop;
import chess.model.pieces.King;
import chess.model.pieces.Knight;
import chess.model.pieces.Pawn;
import chess.model.pieces.Piece;
import chess.model.pieces.Queen;
import chess.model.pieces.Rook;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Core chess rules engine and board state manager.
 * Handles turn progression, legal move filtering, check, checkmate, stalemate,
 * castling, en passant, pawn promotion, and notifies UI observers via BoardListener.
 */
public class Board {
    public static final int BOARD_SIZE = 8;

    /** Observer interface decoupling game logic from any GUI implementation. */
    public interface BoardListener {
        void onBoardUpdated();

        void onMoveExecuted(String notation, Alliance mover);

        void onGameOver(GameStatus status, Alliance winner);
    }

    /** Current state of the game. */
    public enum GameStatus {
        ACTIVE,
        CHECK,
        CHECKMATE,
        STALEMATE
    }

    /** Piece choices available during pawn promotion. */
    public enum PromotionChoice {
        QUEEN,
        ROOK,
        BISHOP,
        KNIGHT
    }

    private final Piece[][] grid;
    private Alliance currentTurn;
    private Position enPassantTarget;
    private Position lastMoveFrom;
    private Position lastMoveTo;
    private GameStatus status;
    private final List<Piece> capturedWhitePieces;
    private final List<Piece> capturedBlackPieces;
    private final List<String> moveHistory;
    private final List<BoardListener> listeners;

    /** Constructs a new board initialized to the standard chess starting position. */
    public Board() {
        this(true);
    }

    /** Internal constructor used when cloning boards for move simulation. */
    private Board(boolean initializePieces) {
        this.grid = new Piece[BOARD_SIZE][BOARD_SIZE];
        this.capturedWhitePieces = new ArrayList<>();
        this.capturedBlackPieces = new ArrayList<>();
        this.moveHistory = new ArrayList<>();
        this.listeners = new ArrayList<>();
        this.currentTurn = Alliance.WHITE;
        this.status = GameStatus.ACTIVE;
        if (initializePieces) {
            initializeStandardBoard();
        }
    }

    public void addListener(BoardListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /** Resets the board, captures, and history to a fresh game. */
    public void reset() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                grid[row][col] = null;
            }
        }
        capturedWhitePieces.clear();
        capturedBlackPieces.clear();
        moveHistory.clear();
        enPassantTarget = null;
        lastMoveFrom = null;
        lastMoveTo = null;
        currentTurn = Alliance.WHITE;
        status = GameStatus.ACTIVE;
        initializeStandardBoard();
        notifyBoardUpdated();
    }

    private void initializeStandardBoard() {
        setupBackRank(Alliance.BLACK);
        setupPawns(Alliance.BLACK);
        setupPawns(Alliance.WHITE);
        setupBackRank(Alliance.WHITE);
    }

    private void setupBackRank(Alliance alliance) {
        int row = alliance.getBackRankRow();
        grid[row][0] = new Rook(alliance, new Position(row, 0));
        grid[row][1] = new Knight(alliance, new Position(row, 1));
        grid[row][2] = new Bishop(alliance, new Position(row, 2));
        grid[row][3] = new Queen(alliance, new Position(row, 3));
        grid[row][4] = new King(alliance, new Position(row, 4));
        grid[row][5] = new Bishop(alliance, new Position(row, 5));
        grid[row][6] = new Knight(alliance, new Position(row, 6));
        grid[row][7] = new Rook(alliance, new Position(row, 7));
    }

    private void setupPawns(Alliance alliance) {
        int row = alliance.getPawnStartRow();
        for (int col = 0; col < BOARD_SIZE; col++) {
            grid[row][col] = new Pawn(alliance, new Position(row, col));
        }
    }

    public Piece getPieceAt(Position position) {
        if (position == null || !position.isValid()) {
            return null;
        }
        return grid[position.getRow()][position.getCol()];
    }

    public Alliance getCurrentTurn() {
        return currentTurn;
    }

    public Position getEnPassantTarget() {
        return enPassantTarget;
    }

    public Position getLastMoveFrom() {
        return lastMoveFrom;
    }

    public Position getLastMoveTo() {
        return lastMoveTo;
    }

    public GameStatus getStatus() {
        return status;
    }

    public List<Piece> getCapturedWhitePieces() {
        return Collections.unmodifiableList(capturedWhitePieces);
    }

    public List<Piece> getCapturedBlackPieces() {
        return Collections.unmodifiableList(capturedBlackPieces);
    }

    public List<String> getMoveHistory() {
        return Collections.unmodifiableList(moveHistory);
    }

    public boolean isGameOver() {
        return status == GameStatus.CHECKMATE || status == GameStatus.STALEMATE;
    }

    /**
     * Returns all strictly legal destination squares for the piece at {@code from},
     * excluding any move that leaves the moving side's king in check.
     */
    public List<Position> getLegalMoves(Position from) {
        Piece piece = getPieceAt(from);
        if (piece == null || piece.getAlliance() != currentTurn || isGameOver()) {
            return Collections.emptyList();
        }
        return filterSafeMoves(piece);
    }

    private List<Position> filterSafeMoves(Piece piece) {
        List<Position> legalMoves = new ArrayList<>();
        for (Position candidate : piece.getPseudoLegalMoves(this)) {
            Board simulation = copyBoard();
            simulation.applyMoveInternal(piece.getPosition(), candidate, PromotionChoice.QUEEN);
            if (!simulation.isInCheck(piece.getAlliance())) {
                legalMoves.add(candidate);
            }
        }
        return legalMoves;
    }

    /** Returns true if moving from {@code from} to {@code to} triggers pawn promotion. */
    public boolean requiresPromotion(Position from, Position to) {
        Piece piece = getPieceAt(from);
        if (!(piece instanceof Pawn)) {
            return false;
        }
        return to.getRow() == piece.getAlliance().getPromotionRow()
                && getLegalMoves(from).contains(to);
    }

    /**
     * Executes a legal move, updates special rules (castling, en passant, promotion),
     * evaluates check/checkmate/stalemate, and notifies all listeners.
     *
     * @return true if the move was legal and executed
     */
    public boolean executeMove(Position from, Position to, PromotionChoice promotionChoice) {
        if (isGameOver()) {
            return false;
        }
        Piece movingPiece = getPieceAt(from);
        if (movingPiece == null || movingPiece.getAlliance() != currentTurn) {
            return false;
        }
        if (!getLegalMoves(from).contains(to)) {
            return false;
        }

        Alliance mover = currentTurn;
        boolean isCastling = movingPiece instanceof King
                && Math.abs(to.getCol() - from.getCol()) == 2;
        boolean isPromotion = movingPiece instanceof Pawn
                && to.getRow() == mover.getPromotionRow();
        PromotionChoice effectivePromotion = promotionChoice != null
                ? promotionChoice
                : PromotionChoice.QUEEN;

        Piece captured = applyMoveInternal(from, to, effectivePromotion);
        if (captured != null) {
            if (captured.getAlliance() == Alliance.WHITE) {
                capturedWhitePieces.add(captured);
            } else {
                capturedBlackPieces.add(captured);
            }
        }

        lastMoveFrom = from;
        lastMoveTo = to;
        currentTurn = mover.opposite();
        updateGameStatus();

        String notation = buildNotation(
                movingPiece, from, to, captured != null,
                isCastling, isPromotion, effectivePromotion);
        moveHistory.add(notation);

        notifyMoveExecuted(notation, mover);
        notifyBoardUpdated();

        if (isGameOver()) {
            Alliance winner = (status == GameStatus.CHECKMATE) ? mover : null;
            notifyGameOver(status, winner);
        }
        return true;
    }

    private Piece applyMoveInternal(Position from, Position to, PromotionChoice promotionChoice) {
        Piece movingPiece = grid[from.getRow()][from.getCol()];
        Piece captured = grid[to.getRow()][to.getCol()];

        // Handle en passant capture
        if (movingPiece instanceof Pawn
                && enPassantTarget != null
                && to.equals(enPassantTarget)) {
            int capturedPawnRow = from.getRow();
            captured = grid[capturedPawnRow][to.getCol()];
            grid[capturedPawnRow][to.getCol()] = null;
        }

        // Handle castling rook relocation
        if (movingPiece instanceof King && Math.abs(to.getCol() - from.getCol()) == 2) {
            int row = from.getRow();
            boolean isKingside = to.getCol() > from.getCol();
            int rookFromCol = isKingside ? 7 : 0;
            int rookToCol = isKingside ? 5 : 3;
            Piece rook = grid[row][rookFromCol];
            grid[row][rookFromCol] = null;
            grid[row][rookToCol] = rook;
            if (rook != null) {
                rook.setPosition(new Position(row, rookToCol));
                rook.markMoved();
            }
        }

        // Move primary piece
        grid[from.getRow()][from.getCol()] = null;
        grid[to.getRow()][to.getCol()] = movingPiece;
        movingPiece.setPosition(to);
        movingPiece.markMoved();

        // Update en passant square if a pawn advanced two ranks
        if (movingPiece instanceof Pawn && Math.abs(to.getRow() - from.getRow()) == 2) {
            int skippedRow = (from.getRow() + to.getRow()) / 2;
            enPassantTarget = new Position(skippedRow, from.getCol());
        } else {
            enPassantTarget = null;
        }

        // Handle pawn promotion
        if (movingPiece instanceof Pawn
                && to.getRow() == movingPiece.getAlliance().getPromotionRow()) {
            Piece promoted = createPromotedPiece(
                    promotionChoice, movingPiece.getAlliance(), to);
            promoted.markMoved();
            grid[to.getRow()][to.getCol()] = promoted;
        }

        return captured;
    }

    private Piece createPromotedPiece(PromotionChoice choice, Alliance alliance, Position pos) {
        switch (choice) {
            case ROOK:
                return new Rook(alliance, pos);
            case BISHOP:
                return new Bishop(alliance, pos);
            case KNIGHT:
                return new Knight(alliance, pos);
            case QUEEN:
            default:
                return new Queen(alliance, pos);
        }
    }

    /** Returns true if {@code target} is attacked by any piece of {@code attacker}. */
    public boolean isSquareAttacked(Position target, Alliance attacker) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = grid[row][col];
                if (piece != null && piece.getAlliance() == attacker) {
                    if (piece.getAttackSquares(this).contains(target)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Returns the position of the specified alliance's king, or null if absent. */
    public Position findKingPosition(Alliance alliance) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = grid[row][col];
                if (piece instanceof King && piece.getAlliance() == alliance) {
                    return piece.getPosition();
                }
            }
        }
        return null;
    }

    /** Returns true if the specified alliance's king is currently under attack. */
    public boolean isInCheck(Alliance alliance) {
        Position kingPos = findKingPosition(alliance);
        return kingPos != null && isSquareAttacked(kingPos, alliance.opposite());
    }

    private boolean hasAnyLegalMoves(Alliance alliance) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = grid[row][col];
                if (piece != null && piece.getAlliance() == alliance) {
                    if (!filterSafeMoves(piece).isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void updateGameStatus() {
        boolean inCheck = isInCheck(currentTurn);
        boolean hasMoves = hasAnyLegalMoves(currentTurn);

        if (!hasMoves) {
            status = inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        } else if (inCheck) {
            status = GameStatus.CHECK;
        } else {
            status = GameStatus.ACTIVE;
        }
    }

    private Board copyBoard() {
        Board clone = new Board(false);
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if (grid[row][col] != null) {
                    clone.grid[row][col] = grid[row][col].copy();
                }
            }
        }
        clone.currentTurn = this.currentTurn;
        clone.enPassantTarget = this.enPassantTarget;
        return clone;
    }

    private String buildNotation(Piece piece, Position from, Position to, boolean isCapture,
                                 boolean isCastling, boolean isPromotion,
                                 PromotionChoice promotionChoice) {
        StringBuilder sb = new StringBuilder();
        if (isCastling) {
            sb.append(to.getCol() > from.getCol() ? "O-O" : "O-O-O");
        } else {
            if (piece instanceof Pawn) {
                if (isCapture) {
                    sb.append(from.toAlgebraic().charAt(0));
                }
            } else {
                sb.append(piece.getAlgebraicCode());
            }
            if (isCapture) {
                sb.append('x');
            }
            sb.append(to.toAlgebraic());
            if (isPromotion) {
                sb.append('=').append(getPromotionCode(promotionChoice));
            }
        }

        if (status == GameStatus.CHECKMATE) {
            sb.append('#');
        } else if (status == GameStatus.CHECK) {
            sb.append('+');
        }
        return sb.toString();
    }

    private String getPromotionCode(PromotionChoice choice) {
        switch (choice) {
            case ROOK:
                return "R";
            case BISHOP:
                return "B";
            case KNIGHT:
                return "N";
            case QUEEN:
            default:
                return "Q";
        }
    }

    private void notifyBoardUpdated() {
        for (BoardListener listener : listeners) {
            listener.onBoardUpdated();
        }
    }

    private void notifyMoveExecuted(String notation, Alliance mover) {
        for (BoardListener listener : listeners) {
            listener.onMoveExecuted(notation, mover);
        }
    }

    private void notifyGameOver(GameStatus finalStatus, Alliance winner) {
        for (BoardListener listener : listeners) {
            listener.onGameOver(finalStatus, winner);
        }
    }
}