package chess.ui;

import chess.model.Alliance;
import chess.model.Board;
import chess.model.Position;
import chess.model.pieces.King;
import chess.model.pieces.Piece;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.util.Collections;
import java.util.List;

/**
 * Java Swing graphical user interface for the chess game.
 * Observes {@link Board} via {@link Board.BoardListener} and renders visual effects:
 * solid piece glyphs, legal move dots, capture rings, castling badges,
 * last-move highlights, check warnings, captured piece trays, move history, and board flipping.
 */
public class SwingChess extends JFrame implements Board.BoardListener {
    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);
    private static final Color SELECTED_COLOR = new Color(246, 246, 105);
    private static final Color LAST_MOVE_LIGHT = new Color(205, 210, 106);
    private static final Color LAST_MOVE_DARK = new Color(170, 162, 58);
    private static final Color CHECK_COLOR = new Color(224, 72, 72);
    private static final Color LEGAL_DOT_COLOR = new Color(20, 85, 30, 130);
    private static final Color CAPTURE_RING_COLOR = new Color(190, 35, 35, 165);
    private static final Color CASTLE_RING_COLOR = new Color(30, 110, 200, 175);
    private static final Color SIDE_PANEL_BG = new Color(40, 44, 52);

    private final Board board;
    private final SquareButton[][] squareButtons;
    private final JLabel statusLabel;
    private final JLabel whiteCapturedLabel;
    private final JLabel blackCapturedLabel;
    private final JTextArea historyArea;
    private final Font pieceFont;

    private Position selectedPosition;
    private List<Position> highlightedMoves;
    private boolean boardFlipped;

    public SwingChess() {
        super("Java Swing Chess");
        this.board = new Board();
        this.board.addListener(this);
        this.squareButtons = new SquareButton[Board.BOARD_SIZE][Board.BOARD_SIZE];
        this.highlightedMoves = Collections.emptyList();
        this.pieceFont = resolveChessFont(46);

        this.statusLabel = new JLabel("White to move", SwingConstants.CENTER);
        this.whiteCapturedLabel = new JLabel(" ");
        this.blackCapturedLabel = new JLabel(" ");
        this.historyArea = new JTextArea();

        configureFrame();
        refreshBoardView();
    }

    private void configureFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(SIDE_PANEL_BG);

        add(buildStatusBanner(), BorderLayout.NORTH);
        add(buildBoardPanel(), BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);

        pack();
        setMinimumSize(new Dimension(880, 700));
        setLocationRelativeTo(null);
    }

    private JPanel buildStatusBanner() {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(30, 33, 39));
        banner.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        banner.add(statusLabel, BorderLayout.CENTER);
        return banner;
    }

    private JPanel buildBoardPanel() {
        JPanel boardPanel = new JPanel(new GridLayout(Board.BOARD_SIZE, Board.BOARD_SIZE));
        boardPanel.setPreferredSize(new Dimension(640, 640));
        boardPanel.setBorder(BorderFactory.createLineBorder(new Color(70, 52, 38), 4));

        for (int displayRow = 0; displayRow < Board.BOARD_SIZE; displayRow++) {
            for (int displayCol = 0; displayCol < Board.BOARD_SIZE; displayCol++) {
                final int row = displayRow;
                final int col = displayCol;
                SquareButton button = new SquareButton();
                button.setFont(pieceFont);
                button.addActionListener(e -> handleSquareClick(row, col));
                squareButtons[displayRow][displayCol] = button;
                boardPanel.add(button);
            }
        }
        return boardPanel;
    }

    private JPanel buildSidePanel() {
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setPreferredSize(new Dimension(240, 640));
        sidePanel.setBackground(SIDE_PANEL_BG);
        sidePanel.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 12));

        Font captureFont = resolveChessFont(20);
        sidePanel.add(createSectionLabel("Captured White Pieces"));
        whiteCapturedLabel.setFont(captureFont);
        whiteCapturedLabel.setForeground(new Color(235, 235, 235));
        whiteCapturedLabel.setAlignmentX(LEFT_ALIGNMENT);
        sidePanel.add(whiteCapturedLabel);
        sidePanel.add(Box.createVerticalStrut(10));

        sidePanel.add(createSectionLabel("Captured Black Pieces"));
        blackCapturedLabel.setFont(captureFont);
        blackCapturedLabel.setForeground(new Color(210, 210, 210));
        blackCapturedLabel.setAlignmentX(LEFT_ALIGNMENT);
        sidePanel.add(blackCapturedLabel);
        sidePanel.add(Box.createVerticalStrut(14));

        sidePanel.add(createSectionLabel("Move History"));
        historyArea.setEditable(false);
        historyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        historyArea.setBackground(new Color(30, 33, 39));
        historyArea.setForeground(new Color(220, 223, 228));
        historyArea.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setAlignmentX(LEFT_ALIGNMENT);
        sidePanel.add(scrollPane);
        sidePanel.add(Box.createVerticalStrut(12));

        JPanel controls = new JPanel(new GridLayout(1, 2, 8, 0));
        controls.setMaximumSize(new Dimension(240, 36));
        controls.setBackground(SIDE_PANEL_BG);
        controls.setAlignmentX(LEFT_ALIGNMENT);

        JButton newGameButton = new JButton("New Game");
        newGameButton.addActionListener(e -> resetGame());
        JButton flipButton = new JButton("Flip Board");
        flipButton.addActionListener(e -> {
            boardFlipped = !boardFlipped;
            refreshBoardView();
        });

        controls.add(newGameButton);
        controls.add(flipButton);
        sidePanel.add(controls);
        return sidePanel;
    }

    private JLabel createSectionLabel(String title) {
        JLabel label = new JLabel(title);
        label.setForeground(new Color(171, 178, 191));
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        return label;
    }

    private void handleSquareClick(int displayRow, int displayCol) {
        if (board.isGameOver()) {
            return;
        }
        Position clicked = toModelPosition(displayRow, displayCol);

        // Execute move if clicking a highlighted legal destination
        if (selectedPosition != null && highlightedMoves.contains(clicked)) {
            Board.PromotionChoice promotionChoice = Board.PromotionChoice.QUEEN;
            if (board.requiresPromotion(selectedPosition, clicked)) {
                promotionChoice = promptPromotionChoice();
            }
            Position origin = selectedPosition;
            clearSelection();
            board.executeMove(origin, clicked, promotionChoice);
            return;
        }

        // Select or switch selection to a friendly piece
        Piece clickedPiece = board.getPieceAt(clicked);
        if (clickedPiece != null && clickedPiece.getAlliance() == board.getCurrentTurn()) {
            if (clicked.equals(selectedPosition)) {
                clearSelection();
            } else {
                selectedPosition = clicked;
                highlightedMoves = board.getLegalMoves(clicked);
            }
        } else {
            clearSelection();
        }
        refreshBoardView();
    }

    private Board.PromotionChoice promptPromotionChoice() {
        String[] options = {"Queen", "Rook", "Bishop", "Knight"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Choose a piece for pawn promotion:",
                "Pawn Promotion",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
        switch (choice) {
            case 1:
                return Board.PromotionChoice.ROOK;
            case 2:
                return Board.PromotionChoice.BISHOP;
            case 3:
                return Board.PromotionChoice.KNIGHT;
            default:
                return Board.PromotionChoice.QUEEN;
        }
    }

    private void resetGame() {
        clearSelection();
        historyArea.setText("");
        board.reset();
    }

    private void clearSelection() {
        selectedPosition = null;
        highlightedMoves = Collections.emptyList();
    }

    private Position toModelPosition(int displayRow, int displayCol) {
        int modelRow = boardFlipped ? (Board.BOARD_SIZE - 1 - displayRow) : displayRow;
        int modelCol = boardFlipped ? (Board.BOARD_SIZE - 1 - displayCol) : displayCol;
        return new Position(modelRow, modelCol);
    }

    private void refreshBoardView() {
        Position checkedKing = null;
        if (board.getStatus() == Board.GameStatus.CHECK
                || board.getStatus() == Board.GameStatus.CHECKMATE) {
            checkedKing = board.findKingPosition(board.getCurrentTurn());
        }

        Piece selectedPiece = selectedPosition != null
                ? board.getPieceAt(selectedPosition)
                : null;

        for (int displayRow = 0; displayRow < Board.BOARD_SIZE; displayRow++) {
            for (int displayCol = 0; displayCol < Board.BOARD_SIZE; displayCol++) {
                Position pos = toModelPosition(displayRow, displayCol);
                SquareButton btn = squareButtons[displayRow][displayCol];
                Piece piece = board.getPieceAt(pos);

                boolean isLight = (pos.getRow() + pos.getCol()) % 2 == 0;
                Color bg = isLight ? LIGHT_SQUARE : DARK_SQUARE;

                if (pos.equals(board.getLastMoveFrom()) || pos.equals(board.getLastMoveTo())) {
                    bg = isLight ? LAST_MOVE_LIGHT : LAST_MOVE_DARK;
                }
                if (pos.equals(selectedPosition)) {
                    bg = SELECTED_COLOR;
                }
                if (pos.equals(checkedKing)) {
                    bg = CHECK_COLOR;
                }

                // Determine visual move indicator overlay
                SquareButton.MarkerType marker = SquareButton.MarkerType.NONE;
                if (highlightedMoves.contains(pos)) {
                    boolean isCastleSquare = selectedPiece instanceof King
                            && Math.abs(pos.getCol() - selectedPosition.getCol()) == 2;
                    boolean isEnPassantCapture = piece == null
                            && pos.equals(board.getEnPassantTarget());
                    if (isCastleSquare) {
                        marker = SquareButton.MarkerType.CASTLE;
                    } else if (piece != null || isEnPassantCapture) {
                        marker = SquareButton.MarkerType.CAPTURE;
                    } else {
                        marker = SquareButton.MarkerType.MOVE;
                    }
                }

                String rankLabel = (displayCol == 0)
                        ? String.valueOf(Board.BOARD_SIZE - pos.getRow())
                        : "";
                String fileLabel = (displayRow == Board.BOARD_SIZE - 1)
                        ? String.valueOf((char) ('a' + pos.getCol()))
                        : "";

                btn.configureSquare(
                        bg,
                        piece != null ? piece.getUnicodeSymbol() : "",
                        piece != null && piece.getAlliance() == Alliance.WHITE,
                        marker,
                        rankLabel,
                        fileLabel,
                        isLight ? DARK_SQUARE : LIGHT_SQUARE
                );
            }
        }

        updateSidePanels();
        updateStatusBanner();
    }

    private void updateSidePanels() {
        whiteCapturedLabel.setText(formatCapturedPieces(board.getCapturedWhitePieces()));
        blackCapturedLabel.setText(formatCapturedPieces(board.getCapturedBlackPieces()));
    }

    private String formatCapturedPieces(List<Piece> pieces) {
        if (pieces.isEmpty()) {
            return "—";
        }
        StringBuilder sb = new StringBuilder();
        for (Piece piece : pieces) {
            sb.append(piece.getUnicodeSymbol());
        }
        return sb.toString();
    }

    private void updateStatusBanner() {
        switch (board.getStatus()) {
            case CHECK:
                statusLabel.setText("CHECK! " + board.getCurrentTurn() + " to move");
                statusLabel.setForeground(new Color(255, 110, 110));
                break;
            case CHECKMATE:
                statusLabel.setText("CHECKMATE! " + board.getCurrentTurn().opposite() + " wins");
                statusLabel.setForeground(new Color(152, 195, 121));
                break;
            case STALEMATE:
                statusLabel.setText("STALEMATE — Draw");
                statusLabel.setForeground(new Color(229, 192, 123));
                break;
            case ACTIVE:
            default:
                statusLabel.setText(board.getCurrentTurn() + " to move");
                statusLabel.setForeground(Color.WHITE);
                break;
        }
    }

    @Override
    public void onBoardUpdated() {
        refreshBoardView();
    }

    @Override
    public void onMoveExecuted(String notation, Alliance mover) {
        List<String> history = board.getMoveHistory();
        if (mover == Alliance.WHITE) {
            int moveNumber = (history.size() + 1) / 2;
            historyArea.append(String.format("%2d. %-8s", moveNumber, notation));
        } else {
            historyArea.append(String.format(" %s%n", notation));
        }
        historyArea.setCaretPosition(historyArea.getDocument().getLength());

        if (board.getStatus() == Board.GameStatus.CHECK) {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    @Override
    public void onGameOver(Board.GameStatus status, Alliance winner) {
        Toolkit.getDefaultToolkit().beep();
        String message = (status == Board.GameStatus.CHECKMATE)
                ? "Checkmate! " + winner + " wins the game."
                : "Stalemate! The game ends in a draw.";

        int option = JOptionPane.showConfirmDialog(
                this,
                message + "\nPlay a new game?",
                "Game Over",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );
        if (option == JOptionPane.YES_OPTION) {
            resetGame();
        }
    }

    /** Picks an installed font capable of rendering Unicode chess symbols cleanly. */
    private static Font resolveChessFont(int size) {
        String[] preferred = {"Segoe UI Symbol", "DejaVu Sans", "Apple Symbols", "Serif"};
        String[] available = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();

        for (String candidate : preferred) {
            for (String family : available) {
                if (family.equalsIgnoreCase(candidate)) {
                    Font font = new Font(family, Font.PLAIN, size);
                    if (font.canDisplay('\u265A')) {
                        return font;
                    }
                }
            }
        }
        return new Font(Font.SERIF, Font.PLAIN, size);
    }

    /**
     * Custom-painted square button rendering solid chess glyphs via Graphics2D
     * so pieces never truncate to "..." and remain crisp on all square colors.
     */
    private static final class SquareButton extends JButton {
        enum MarkerType { NONE, MOVE, CAPTURE, CASTLE }

        private Color squareColor = LIGHT_SQUARE;
        private Color labelColor = DARK_SQUARE;
        private MarkerType marker = MarkerType.NONE;
        private String rankLabel = "";
        private String fileLabel = "";
        private String pieceSymbol = "";
        private boolean whitePiece = false;

        SquareButton() {
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
        }

        void configureSquare(Color squareColor, String symbol, boolean isWhitePiece,
                             MarkerType marker, String rankLabel, String fileLabel,
                             Color labelColor) {
            this.squareColor = squareColor;
            this.marker = marker;
            this.rankLabel = rankLabel;
            this.fileLabel = fileLabel;
            this.labelColor = labelColor;
            this.whitePiece = isWhitePiece;

            // Convert hollow White codepoints (\u2654-\u2659) to solid glyphs (\u265A-\u265F)
            if (isWhitePiece && !symbol.isEmpty()) {
                this.pieceSymbol = String.valueOf((char) (symbol.charAt(0) + 6));
            } else {
                this.pieceSymbol = symbol;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Fill square background
            g2.setColor(squareColor);
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Draw board coordinate labels
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
            g2.setColor(labelColor);
            if (!rankLabel.isEmpty()) {
                g2.drawString(rankLabel, 4, 14);
            }
            if (!fileLabel.isEmpty()) {
                g2.drawString(fileLabel, getWidth() - 12, getHeight() - 4);
            }

            // Draw legal move indicator
            int diameter = Math.min(getWidth(), getHeight());
            if (marker == MarkerType.MOVE) {
                int dot = diameter / 3;
                g2.setColor(LEGAL_DOT_COLOR);
                g2.fillOval((getWidth() - dot) / 2, (getHeight() - dot) / 2, dot, dot);
            } else if (marker == MarkerType.CAPTURE || marker == MarkerType.CASTLE) {
                int ring = (int) (diameter * 0.82);
                g2.setColor(marker == MarkerType.CASTLE ? CASTLE_RING_COLOR : CAPTURE_RING_COLOR);
                g2.setStroke(new BasicStroke(4f));
                g2.drawOval((getWidth() - ring) / 2, (getHeight() - ring) / 2, ring, ring);
            }

            // Paint centered piece glyph directly (avoids JButton "..." truncation)
            if (!pieceSymbol.isEmpty()) {
                g2.setFont(getFont());
                int textWidth = g2.getFontMetrics().stringWidth(pieceSymbol);
                int ascent = g2.getFontMetrics().getAscent();
                int descent = g2.getFontMetrics().getDescent();
                int x = (getWidth() - textWidth) / 2;
                int y = (getHeight() + ascent - descent) / 2;

                if (whitePiece) {
                    g2.setColor(new Color(35, 35, 35));
                    g2.drawString(pieceSymbol, x - 1, y);
                    g2.drawString(pieceSymbol, x + 1, y);
                    g2.drawString(pieceSymbol, x, y - 1);
                    g2.drawString(pieceSymbol, x, y + 1);
                    g2.setColor(Color.WHITE);
                } else {
                    g2.setColor(new Color(255, 255, 255, 70));
                    g2.drawString(pieceSymbol, x, y + 1);
                    g2.setColor(new Color(25, 25, 28));
                }
                g2.drawString(pieceSymbol, x, y);
            }

            g2.dispose();
        }
    }
}