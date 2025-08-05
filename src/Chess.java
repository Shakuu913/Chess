import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;
import javax.imageio.ImageIO;

public class Chess extends JFrame implements MouseListener, MouseMotionListener {
    private static final int posXOfBoard = 10, posYOfBoard = 10;
    private static final int tileSize = 100;
    private static final int WIDTH = tileSize * 8 + posXOfBoard * 2,
            HEIGHT = tileSize * 8 + posYOfBoard * 2;

    private static int colorOnFront;

    private static Board board;
    private BufferedImage[][] pieceImages;

    private static Piece mousePiece;
    private static int mousePiecePos = -1;
    private static int mouseX, mouseY;

    // Animation variables
    private static Piece pieceOnAnimation = null;
    private static int pieceOnAnimationPos = -1;
    private static int targetX, targetY;
    private static double animationSpeed, disFromTarget, dirFromTarget;
    private static final int TICK = 9;
    private static Move animatingMove;

    private static Move lastMove;
    private static String whitePlayer, blackPlayer;

    private boolean isGameActive = true;
    private String gameEndText = "";

    private static final Openings openings = new Openings();

    public Chess() {
        setUndecorated(true);
        loadPieceImages();

        ChessPanel chessPanel = new ChessPanel();
        chessPanel.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        chessPanel.addMouseListener(this);
        chessPanel.addMouseMotionListener(this);

        add(chessPanel);
        pack();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    System.exit(0);
                }
            }
        });

        GameMode selectedMode = selectGameModeWithPanel();

        if (selectedMode == GameMode.PVP || selectedMode == GameMode.PVB) whitePlayer = "Player";
        if (selectedMode == GameMode.BVP || selectedMode == GameMode.BVB) whitePlayer = "Stitch";
        if (selectedMode == GameMode.PVP || selectedMode == GameMode.BVP) blackPlayer = "Player";
        if (selectedMode == GameMode.BVB || selectedMode == GameMode.PVB) blackPlayer = "Stitch";

        colorOnFront = selectedMode == GameMode.BVP ? -1 : 1;
        board = new Board(1, colorOnFront);

        board.setUp();
        board.generateMoves();


        Timer timer = new Timer(16, _ -> {
            if (isGameActive) {
                chessPanel.repaint();
            }
        });
        timer.start();

    }

    boolean stitchMove = false;

    private class ChessPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D pen = (Graphics2D) g;

            pen.setColor(new Color(207, 138, 73).darker());
            pen.fillRect(0, 0, Chess.WIDTH, Chess.HEIGHT);

            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 8; j++) {
                    Color originalColor = ((i + j) % 2 == 1 ? new Color(207, 138, 73) :
                            new Color(255, 205, 156));

                    double multiply = lastMove != null && (lastMove.start == j * 8 + i ||
                            lastMove.target == j * 8 + i) ? 1.1 : 1;

                    int red = Math.min(255, (int) (originalColor.getRed() * multiply));
                    int green = Math.min(255, (int) (originalColor.getGreen() * multiply));

                    pen.setColor(new Color(red, green, originalColor.getBlue()));
                    pen.fillRect(i * tileSize + posXOfBoard, j * tileSize + posYOfBoard, tileSize, tileSize);

                    Piece piece = board.getPieceAt(j * 8 + i);
                    if (piece != null) {
                        if (j * 8 + i != pieceOnAnimationPos) {
                            float alpha = (((j * 8) + i) == mousePiecePos) ? 0.15f : 1f;
                            AlphaComposite alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha);
                            pen.setComposite(alphaComposite);

                            pen.drawImage(pieceImages[piece.color == 1 ? 0 : 1][piece.type.ordinal()],
                                    i * tileSize + posXOfBoard,
                                    j * tileSize + posYOfBoard,
                                    tileSize,
                                    tileSize,
                                    null);

                            pen.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                        }
                    }
                }
            }


            if (mousePiece != null) {
                for (Move legalMove : board.legalMoves) {
                    pen.setColor(board.getPieceAt(legalMove.target) == null ?
                            new Color(0, 0, 0, 90) : new Color(0, 255, 0, 120
                    ));
                    if (legalMove.start == mousePiecePos) {
                        int circleX = legalMove.target % 8 * tileSize + tileSize / 2;
                        int circleY = legalMove.target / 8 * tileSize + tileSize / 2;
                        pen.fillOval(circleX, circleY, 20, 20);
                    }
                }


                pen.drawImage(pieceImages[mousePiece.color == 1 ? 0 : 1][mousePiece.type.ordinal()],
                        mouseX - tileSize / 2, mouseY - tileSize / 2,
                        tileSize,
                        tileSize,
                        null);
            }

            if (pieceOnAnimation != null) {
                double currentX = targetX - Math.cos(dirFromTarget) * disFromTarget;
                double currentY = targetY - Math.sin(dirFromTarget) * disFromTarget;

                pen.drawImage(pieceImages[pieceOnAnimation.color == 1 ? 0 : 1][pieceOnAnimation.type.ordinal()],
                        (int) currentX, (int) currentY,
                        tileSize, tileSize, null);

                disFromTarget -= animationSpeed;

                if (disFromTarget <= 0) {
                    disFromTarget = 0;
                    doMoveWithActions(animatingMove);
                    pieceOnAnimation = null;
                }
            }

            pen.setFont(new Font("Arial", Font.BOLD, 50));

            if (Objects.equals(gameEndText, "White wins by checkmate!"))
                pen.setColor(Color.WHITE);
            else if (Objects.equals(gameEndText, "Black wins by checkmate!"))
                pen.setColor(Color.BLACK);
            else
                pen.setColor(Color.GRAY);

            FontMetrics fm = pen.getFontMetrics();
            int textX = (Chess.WIDTH - fm.stringWidth(gameEndText)) / 2;
            int textY = (Chess.HEIGHT / 2) - 20;

            pen.drawString(gameEndText, textX, textY);

            if (stitchMove) {
                doMoveWithAnimation(findBestMove());
                stitchMove = false;
            }

            if (pieceOnAnimation == null && !board.isGameOver()) {
                if (Objects.equals(whitePlayer, "Stitch") && board.turn == 1) {
                    stitchMove = true;
                } else if (Objects.equals(blackPlayer, "Stitch") && board.turn == -1) {
                    stitchMove = true;
                }
            }
        }
    }

    private void loadPieceImages() {
        pieceImages = new BufferedImage[2][6];

        String[] pieceNames = {"Pawn", "Knight", "Bishop", "Rook", "Queen", "King"};

        for (int color = -1; color <= 1; color++) {
            for (int type = 0; type < pieceNames.length; type++) {
                if (color == 0) continue;

                String colorName = color == 1 ? "white" : "black";
                String imagePath = "chessFigureImages/" + colorName + pieceNames[type] + ".png";

                try {
                    pieceImages[color == 1 ? 0 : 1][type] = ImageIO.read(new File(imagePath));
                } catch (Exception e) {
                    throw new RuntimeException();
                }
            }
        }
    }

    private static final String PLAYER_ICON_PATH = "icons/player.png";
    private static final String BOT_ICON_PATH = "icons/stitch.png";

    private GameMode selectGameModeWithPanel() {
        JDialog dialog = new JDialog((Frame) null, "Select Game Mode", true);
        dialog.setLayout(new GridLayout(1, 2));
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(null);

        JLabel whitePlayerLabel = createScaledLabel();
        JLabel blackPlayerLabel = createScaledLabel();

        whitePlayerLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleIcon(whitePlayerLabel);
            }
        });

        blackPlayerLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleIcon(blackPlayerLabel);
            }
        });

        dialog.add(whitePlayerLabel);
        dialog.add(blackPlayerLabel);

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);

        boolean isWhitePlayerHuman = whitePlayerLabel.getClientProperty("iconPath").equals(PLAYER_ICON_PATH);
        boolean isBlackPlayerHuman = blackPlayerLabel.getClientProperty("iconPath").equals(PLAYER_ICON_PATH);

        if (isWhitePlayerHuman && isBlackPlayerHuman) return GameMode.PVP;
        if (isWhitePlayerHuman) return GameMode.PVB;
        if (isBlackPlayerHuman) return GameMode.BVP;
        return GameMode.BVB;
    }

    private JLabel createScaledLabel() {
        ImageIcon originalIcon = new ImageIcon(Chess.PLAYER_ICON_PATH);
        Image scaledImage = originalIcon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaledImage);

        JLabel label = new JLabel(scaledIcon);
        label.putClientProperty("iconPath", Chess.PLAYER_ICON_PATH);
        return label;
    }

    private void toggleIcon(JLabel label) {
        String currentPath = (String) label.getClientProperty("iconPath");
        String newPath = currentPath.equals(PLAYER_ICON_PATH) ? BOT_ICON_PATH : PLAYER_ICON_PATH;

        ImageIcon newIcon = new ImageIcon(new ImageIcon(newPath).getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH));
        label.setIcon(newIcon);
        label.putClientProperty("iconPath", newPath);
    }


    @Override
    public void mousePressed(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();

        if (mouseX >= posXOfBoard && mouseX <= (WIDTH - posXOfBoard) &&
                mouseY >= posYOfBoard && mouseY <= (HEIGHT - posYOfBoard)) {

            int tileX = (mouseX - posXOfBoard) / tileSize;
            int tileY = (mouseY - posYOfBoard) / tileSize;

            if (board.getPieceAt(tileY * 8 + tileX) != null &&
                    board.getPieceAt(tileY * 8 + tileX).color == board.turn &&
                    (board.getPieceAt(tileY * 8 + tileX).color == 1 && Objects.equals(whitePlayer, "Player")
                            || board.getPieceAt(tileY * 8 + tileX).color == -1 && Objects.equals(blackPlayer, "Player"))
            ) {

                mousePiecePos = tileY * 8 + tileX;

                if (board.getPieceAt(mousePiecePos) != null) {
                    mousePiece = board.getPieceAt(mousePiecePos);
                } else {
                    mousePiece = null;
                }
            }
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (mousePiece != null) {
            if (mouseX >= posXOfBoard && mouseX <= (WIDTH - posXOfBoard) &&
                    mouseY >= posYOfBoard && mouseY <= (HEIGHT - posYOfBoard)) {

                int target = (mouseY - posYOfBoard) / tileSize * 8 + (mouseX - posXOfBoard) / tileSize;

                boolean a = mousePiece.type == PieceType.PAWN;
                boolean b = mousePiece.color == 1 ? (target / 8 == 0) : (target / 8 == 7);

                Piece promoteTo = (a && b) ? new Piece(PieceType.QUEEN, mousePiece.color) : null;
                Move move = new Move(mousePiecePos, target, promoteTo);
                if (in(board.legalMoves, move)) {
                    doMoveWithActions(move);
                }
            }
            mousePiece = null;
            mousePiecePos = -1;
        }
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
        repaint();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
    }

    public static void main(String[] args) {
        Chess frame = new Chess();

        frame.setTitle("Chess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setFocusable(true);
        frame.requestFocusInWindow();
        frame.setVisible(true);
    }

    private boolean in(ArrayList<Move> legalMoves, Move move) {
        if (legalMoves.isEmpty()) return true;
        for (Move moveX : legalMoves) {
            if (moveX.start == move.start && moveX.target == move.target) return true;
        }
        return false;
    }

    private void doMoveWithAnimation(Move move) {
        if (move != null) {
            pieceOnAnimation = board.getPieceAt(move.start);
            pieceOnAnimationPos = move.start;

            int startX = pieceOnAnimationPos % 8;
            int startY = pieceOnAnimationPos / 8;

            targetX = (move.target % 8) * tileSize + posXOfBoard;
            targetY = (move.target / 8) * tileSize + posYOfBoard;

            dirFromTarget = Math.atan2(targetY - (startY * tileSize + posYOfBoard), targetX - (startX * tileSize + posXOfBoard));
            disFromTarget = Math.hypot(targetX - (startX * tileSize + posYOfBoard), targetY - (startY * tileSize + posYOfBoard));

            animationSpeed = disFromTarget / TICK;

            animatingMove = move;
        }
    }

    private void doMoveWithActions(Move move) {
        if (move == null) return;

        if (isCastling(move)) playSound("Sounds/castle.wav");
        else if (move.promoteTo != null) playSound("Sounds/promote.wav");
        else if (board.getPieceAt(move.target) == null) playSound("Sounds/move-self.wav");
        else playSound("Sounds/capture.wav");

        board.makeMove(move);
        board.swapMoves();
        board.generateMoves();

        if (board.isGameOver()) {
            isGameActive = false;
            mousePiece = null;
            String message;
            if (board.isCheckmate()) {
                message = (board.turn == 1) ? "Black wins by checkmate!" : "White wins by checkmate!";
            } else {
                message = "The game ended in a draw!";
            }
            gameEndText = message;
        }

        if (board.isCheck) playSound("Sounds/move-check.wav");

        lastMove = move;
    }

    private void playSound(String soundFilePath) {
        try {
            File soundFile = new File(soundFilePath);
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            throw new RuntimeException();
        }
    }

    public boolean isCastling(Move move) {
        return move != null && board.getPieceAt(move.start) != null &&
                board.getPieceAt(move.start).type == PieceType.KING &&
                (Math.abs(move.target - move.start) == 2);
    }

    // AI

    private static Move chosenMove;
    private static int plyCounter;

    private static boolean bookMoves = true;

    private static Move findBestMove() {
        if (bookMoves) {
            Move openingMove = openings.get(board.toString());
            if (openingMove != null) {
                System.out.println(board.evaluate());
                return openingMove;
            }
            else bookMoves = false;
        }

        chosenMove = null;
        double time = System.currentTimeMillis();
        System.out.println(Search(board,5, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
        System.out.println(board.endGameWeight());
        System.out.println(plyCounter + " plies searched in " + (System.currentTimeMillis() - time) + " millis");

        plyCounter = 0;

        if (chosenMove == null) {
            for (int i = 0; i < board.legalMoves.size(); i++)
                if (board.getPieceAt(board.legalMoves.get(i).start).color == board.turn) {
                    chosenMove = board.legalMoves.get(i);
                    break;
                }
        }
        return chosenMove;
    }

    private static double Search(Board board, int depth, double alpha, double beta) {
        if (depth == 0) {
            return board.evaluate();
        }

        if (board.isCheckmate()) {
            return (100000 + depth) * board.turn;
        }

        board.generateMoves();

        if (board.isDraw()) {
            return 0;
        }

        ArrayList<Move> legalMoves = board.legalMoves;
        legalMoves.sort((move1, move2) -> {
            double eval1 = estimatingEvalForMove(board, move1);
            double eval2 = estimatingEvalForMove(board, move2);
            if (board.getPieceAt(move1.target) != null) return -1;
            if (board.getPieceAt(move2.target) != null) return 1;
            return Double.compare(eval2, eval1);
        });

        boolean isMaximizing = board.turn == 1;

        double bestEval = isMaximizing ? -100000 - depth : 100000 + depth;
        Move currentBestMove = null;

        for (Move move : legalMoves) {
            if (board.getPieceAt(move.start) != null && board.getPieceAt(move.start).color == board.turn) {
                Board boardClone = board.clone();
                boardClone.makeMove(move);
                boardClone.swapMoves();

                double evaluate = Search(boardClone, depth - 1, alpha, beta);
                plyCounter++;

                if (isMaximizing) {
                    if (evaluate > bestEval) {
                        bestEval = evaluate;
                        currentBestMove = move;
                    }
                    alpha = Math.max(alpha, bestEval);
                } else {
                    if (evaluate < bestEval) {
                        bestEval = evaluate;
                        currentBestMove = move;
                    }
                    beta = Math.min(beta, bestEval);
                }

                if (beta <= alpha) {
                    break;
                }
            }
        }

        chosenMove = currentBestMove;
        return bestEval;
    }

    private static double estimatingEvalForMove(Board board, Move move) {
        double score = 0;

        Piece targetPiece = board.getPieceAt(move.target);

        if (targetPiece != null) {
            score += Math.abs(targetPiece.value);
        }

        return score;
    }
}