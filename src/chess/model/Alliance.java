package chess.model;

/**
 * Represents the two opposing sides in a chess game and encapsulates
 * alliance-specific board geometry (movement direction and key ranks).
 */
public enum Alliance {
    WHITE(-1, 6, 0, 7, "White"),
    BLACK(1, 1, 7, 0, "Black");

    private final int pawnDirection;
    private final int pawnStartRow;
    private final int promotionRow;
    private final int backRankRow;
    private final String displayName;

    Alliance(int pawnDirection, int pawnStartRow, int promotionRow,
             int backRankRow, String displayName) {
        this.pawnDirection = pawnDirection;
        this.pawnStartRow = pawnStartRow;
        this.promotionRow = promotionRow;
        this.backRankRow = backRankRow;
        this.displayName = displayName;
    }

    /** Returns -1 for White (moving up row indices) and +1 for Black. */
    public int getPawnDirection() {
        return pawnDirection;
    }

    /** Returns the starting row index for pawns of this alliance. */
    public int getPawnStartRow() {
        return pawnStartRow;
    }

    /** Returns the promotion row index for pawns of this alliance. */
    public int getPromotionRow() {
        return promotionRow;
    }

    /** Returns the back-rank row index where major pieces start. */
    public int getBackRankRow() {
        return backRankRow;
    }

    /** Returns the opposing alliance. */
    public Alliance opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    @Override
    public String toString() {
        return displayName;
    }
}