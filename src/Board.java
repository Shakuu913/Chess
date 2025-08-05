import java.util.ArrayList;
import java.util.Iterator;
import java.util.Stack;

public class Board implements Cloneable {
    private Piece[] board;
    public ArrayList<Move> legalMoves;
    public int turn;
    public boolean isCheck = false;
    public int colorOnFront;
    private Stack<Board> moveHistory;

    public double endGameValue = 0;
    public int whiteKingPos = 60, blackKingPos = 4;

    public Board(int turn, int colorOnFront) {
        board = new Piece[64];
        legalMoves = new ArrayList<>();
        moveHistory = new Stack<>();
        this.turn = turn;
        this.colorOnFront = colorOnFront;
        isCheck = isInCheck();
    }

    public void setUp() {
        board[0] = new Piece(PieceType.ROOK, -1);
        board[1] = new Piece(PieceType.KNIGHT, -1);
        board[2] = new Piece(PieceType.BISHOP, -1);
        board[3] = new Piece(PieceType.QUEEN, -1);
        board[4] = new Piece(PieceType.KING, -1);
        board[5] = new Piece(PieceType.BISHOP, -1);
        board[6] = new Piece(PieceType.KNIGHT, -1);
        board[7] = new Piece(PieceType.ROOK, -1);

        for (int i = 8; i < 16; i++) {
            board[i] = new Piece(PieceType.PAWN, -1);
        }

        for (int i = 48; i < 56; i++) {
            board[i] = new Piece(PieceType.PAWN, 1);
        }

        board[56] = new Piece(PieceType.ROOK, 1);
        board[57] = new Piece(PieceType.KNIGHT, 1);
        board[58] = new Piece(PieceType.BISHOP, 1);
        board[59] = new Piece(PieceType.QUEEN, 1);
        board[60] = new Piece(PieceType.KING, 1);
        board[61] = new Piece(PieceType.BISHOP, 1);
        board[62] = new Piece(PieceType.KNIGHT, 1);
        board[63] = new Piece(PieceType.ROOK, 1);
    }

    public Piece getPieceAt(int i) {
        return board[i];
    }

    public void makeMove(Move move) {
        Piece temp = board[move.start];

        whiteKingPos = getKingX(1);
        blackKingPos = getKingX(-1);

        if (temp != null) endGameValue = endGameWeight();

        if (temp.type == PieceType.KING && temp.color == 1 && move.target == move.start + 2) {
            // Kingside castling

            if (board[move.start + 3] != null)
                board[move.start + 3].hasMoved = true;
            board[move.target - 1] = board[move.start + 3];
            board[move.start + 3] = null;
        } else if (temp.type == PieceType.KING && temp.color == 1 && move.target == move.start - 2) {
            // Queenside castling
            if (board[move.start - 4] != null)
                board[move.start - 4].hasMoved = true;
            board[move.target + 1] = board[move.start - 4];
            board[move.start - 4] = null;
        }

        // Handle castling for Black
        if (temp.type == PieceType.KING && temp.color == -1 && move.target == move.start + 2) {
            // Kingside castling
            if (board[move.start + 3] != null)
                board[move.start + 3].hasMoved = true;
            board[move.target - 1] = board[move.start + 3];
            board[move.start + 3] = null;
        } else if (temp.type == PieceType.KING && temp.color == -1 && move.target == move.start - 2) {
            // Queenside castling
            if (board[move.start - 4] != null)
                board[move.start - 4].hasMoved = true;
            board[move.target + 1] = board[move.start - 4];
            board[move.start - 4] = null;
        }

        board[move.start] = null;
        temp.hasMoved = true;

        if (move.promoteTo != null)
            temp = move.promoteTo;

        board[move.target] = temp;
    }

    private int getKingX(int color) {
        for (int i = 0; i < 63; ++i)
            if (board[i] != null && board[i].type == PieceType.KING && board[i].color == color) return i;
        return -1;
    }

    public void undoMove() {
        if (!moveHistory.isEmpty()) {
            Board previousState = moveHistory.pop();
            this.board = previousState.board.clone();
            this.legalMoves = new ArrayList<>(previousState.legalMoves);
            this.turn = previousState.turn;
            this.colorOnFront = previousState.colorOnFront;
            this.isCheck = previousState.isCheck;
        }
    }

    public void swapMoves() {
        turn *= -1;
        isCheck = isInCheck();
    }

    public void generateMoves() {
        legalMoves = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            if (board[i] != null) {
                generateMoveForPiece(legalMoves, i);
            }
        }
        removeIllegalMoves();
    }

    private void removeIllegalMoves() {
        Piece[] boardCopy = board.clone();
        boolean[] hasMovedBackup = new boolean[64];

        // Backup hasMoved state
        for (int i = 0; i < 64; i++) {
            if (board[i] != null) {
                hasMovedBackup[i] = board[i].hasMoved;
            }
        }

        Iterator<Move> iterator = legalMoves.iterator();

        while (iterator.hasNext()) {
            Move move = iterator.next();
            makeMove(move);

            if (isInCheck()) {
                iterator.remove();
            }

            board = boardCopy.clone();
            for (int i = 0; i < 64; i++) {
                if (board[i] != null) {
                    board[i].hasMoved = hasMovedBackup[i];
                }
            }
        }
    }

    public void generateMoveForPiece(ArrayList<Move> legalMoves, int pos) {
        Piece piece = board[pos];
        int color = piece.color;
        int target;

        switch (piece.type) {
            case PAWN -> {
                // One move forward
                int dir = color * -1;
                target = addNums(pos, 0, dir);
                if (isEmpty(target)) {
                    legalMoves.add(new Move(pos, target, null));

                    if (target / 8 == 0 || target / 8 == 7) {
                        legalMoves.removeLast();
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.KNIGHT, color)));
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.BISHOP, color)));
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.ROOK, color)));
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.QUEEN, color)));
                    }
                }

                // Second move forward if at start
                if (isEmpty(target) && isEmpty(target + 8 * dir)) {
                    target = addNums(pos, 0, 2 * dir);
                    if (pos / 8 == (-dir == 1 ? 6 : 1)) {
                        legalMoves.add(new Move(pos, target, null));
                    }
                }

                // Captures
                target = addNums(pos, 1, dir);
                if (isOpponent(piece, target)) {
                    legalMoves.add(new Move(pos, target, null));
                    if (target / 8 == 0 || target / 8 == 7) {
                        legalMoves.removeLast();
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.KNIGHT, color)));
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.BISHOP, color)));
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.ROOK, color)));
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.QUEEN, color)));
                    }
                }

                target = addNums(pos, -1, dir);
                if (isOpponent(piece, target)) {
                    legalMoves.add(new Move(pos, target, null));
                    if (target / 8 == 0 || target / 8 == 7) {
                        legalMoves.removeLast();
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.KNIGHT, color)));
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.BISHOP, color)));
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.ROOK, color)));
                        legalMoves.add(new Move(pos, target, new Piece(PieceType.QUEEN, color)));
                    }
                }
            }
            case KNIGHT -> {
                // Knight movement
                int[][] dirs = new int[][] {
                        { 1, 2 }, { 2, 1 }, { 1, -2 }, { 2, -1 },
                        { -1, 2 }, { -2, 1 }, { -1, -2 }, { -2, -1 }
                };

                for (int[] dir : dirs) {
                    target = addNums(pos, dir[0], dir[1]);
                    if (target != -1 && (board[target] == null || board[target].color != color)) {
                        legalMoves.add(new Move(pos, target, null));
                    }
                }
            }
            case BISHOP -> {
                // Bishop movement
                int[][] dirs = new int[][] { { 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 } };

                for (int[] dir : dirs) {
                    for (int i = 1; i < 8; i++) {
                        target = addNums(pos, dir[0] * i, dir[1] * i);
                        if (target == -1)
                            break;

                        if (isEmpty(target)) {
                            legalMoves.add(new Move(pos, target, null));
                        } else {
                            if (isOpponent(piece, target)) {
                                legalMoves.add(new Move(pos, target, null));
                            }
                            break;
                        }
                    }
                }
            }
            case ROOK -> {
                // Rook movement
                int[][] dirs = new int[][] { { 1, 0 }, { -1, 0 }, { 0, -1 }, { 0, 1 } };

                for (int[] dir : dirs) {
                    for (int i = 1; i < 8; i++) {
                        target = addNums(pos, dir[0] * i, dir[1] * i);
                        if (target == -1)
                            break;

                        if (isEmpty(target)) {
                            legalMoves.add(new Move(pos, target, null));
                        } else {
                            if (isOpponent(piece, target)) {
                                legalMoves.add(new Move(pos, target, null));
                            }
                            break;
                        }
                    }
                }
            }
            case QUEEN -> {
                // Queen movement
                int[][] dirs = new int[][] { { 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 },
                        { 1, 0 }, { -1, 0 }, { 0, -1 }, { 0, 1 } };

                for (int[] dir : dirs) {
                    for (int i = 1; i < 8; i++) {
                        target = addNums(pos, dir[0] * i, dir[1] * i);
                        if (target == -1)
                            break;

                        if (isEmpty(target)) {
                            legalMoves.add(new Move(pos, target, null));
                        } else {
                            if (isOpponent(piece, target)) {
                                legalMoves.add(new Move(pos, target, null));
                            }
                            break;
                        }
                    }
                }
            }
            case KING -> {
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        if (i == 0 && j == 0)
                            continue;

                        target = addNums(pos, i, j);

                        if (isEmpty(target) || isOpponent(piece, target)) {
                            legalMoves.add(new Move(pos, target, null));
                        }
                    }
                }

                if (!piece.hasMoved && board[pos + 3] != null && !isCheck) {
                    if (!board[pos + 3].hasMoved) {
                        if (board[pos + 1] == null && board[pos + 2] == null) {
                            legalMoves.add(new Move(pos, pos + 2, null));
                        }
                    }
                }
                if (!piece.hasMoved && board[pos - 4] != null && !isCheck) {
                    if (!board[pos - 4].hasMoved) {
                        if (board[pos - 1] == null && board[pos - 2] == null && board[pos - 3] == null) {
                            legalMoves.add(new Move(pos, pos - 2, null));
                        }
                    }
                }
            }
        }
    }

    public boolean isEmpty(int target) {
        return target >= 0 && target < 64 && board[target] == null;
    }

    public boolean isOpponent(Piece piece, int target) {
        return target != -1 && board[target] != null && board[target].color != piece.color;
    }

    public int addNums(int pos, int targetX, int targetY) {
        int n = pos % 8 + targetX;
        int m = pos / 8 + targetY;

        if (n >= 0 && n < 8 && m >= 0 && m < 8)
            return pos + targetY * 8 + targetX;
        else
            return -1;
    }

    // CHECK LOGIC
    public boolean isInCheck() {
        int kingPosition = findKingPosition(turn);

        for (int i = 0; i < 64; i++) {
            assert board != null;
            Piece piece = board[i];
            if (piece != null && piece.color == -turn) {
                ArrayList<Move> opponentMoves = new ArrayList<>();
                generateMoveForPiece(opponentMoves, i);
                for (Move move : opponentMoves) {
                    if (move.target == kingPosition) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private int findKingPosition(int color) {
        for (int i = 0; i < 64; i++) {
            Piece piece = board[i];
            if (piece != null && piece.type == PieceType.KING && piece.color == color) {
                return i;
            }
        }
        return -1;
    }

    public boolean isGameOver() {
        return isCheckmate() || isDraw();
    }

    public boolean isCheckmate() {
        if (!isCheck)
            return false;

        int size = 0;
        for (Move move : legalMoves) {
            if (board[move.start] != null && board[move.start].color == turn)
                size++;
        }

        return size == 0;
    }

    public boolean isDraw() {
        if (isCheck)
            return false;

        int size = 0;
        for (Move move : legalMoves) {
            if (board[move.start] != null && board[move.start].color == turn)
                size++;
        }

        int count = 0;
        for (Piece piece : board) {
            if (piece != null) {
                if (piece.type == PieceType.ROOK || piece.type == PieceType.QUEEN || piece.type == PieceType.PAWN) {
                    count++;
                }
            }
        }

        return count <= 0 || size == 0;
    }

    public double evaluate() {
        if (isCheckmate())
            return 100000 * turn;

        double score = 0;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board[j * 8 + i];
                if (piece != null) {
                    score += piece.value;
                    score += piece.getTable(1)[j][i] * piece.color / 10.;
                }
            }
        }

        return score;
    }

    public double addEndGameScore() {
        double materialScore = 0;
        for (Piece piece : board) {
            if (piece != null) {
                materialScore += piece.value;
            }
        }

        if (endGameValue <= 0.75) return 0;

        double kingDist = kingDistance();
        double total = 0;

        if (materialScore <= 0) total += kingDist;
        else total -= kingDist;

        int enemyKingPos = (turn == 1) ? blackKingPos : whiteKingPos;
        int row = getRow(enemyKingPos), col = getCol(enemyKingPos);

        boolean onEdge = (row == 0 || row == 7 || col == 0 || col == 7);
        if (onEdge) total += 3;
        else total -= 2 * (3 - Math.min(Math.min(row, 7 - row), Math.min(col, 7 - col)));

        return total * turn;
    }



    public double kingDistance() {
        double a = Math.pow(getRow(whiteKingPos) - getRow(blackKingPos), 2), b = (Math.pow(getCol(whiteKingPos) - getCol(blackKingPos), 2));
        return Math.sqrt(a + b);
    }

    private int getRow(int i) { return i / 8; }
    private int getCol(int i) { return i % 8; }

    public double endGameWeight() {
        double score = 0;

        for (int i = 0; i < 8; i++) {   
            for (int j = 0; j < 8; j++) {
                Piece piece = board[j * 8 + i];
                if (piece != null) {
                    score += piece.value * piece.color / 100.;
                }
            }
        }

        return 1 - (score / 78);
    }

    public String toString() {
        String ans = "";
        for (int i = 0; i < 64; ++i) {
            if (board[i] == null) {
                ans += ".";
                continue;
            }
            ans += board[i].toString();
        }
        return ans;
    }

    @Override
    public Board clone() {
        try {
            Board clonedBoard = (Board) super.clone();

            clonedBoard.board = new Piece[64];
            for (int i = 0; i < board.length; i++) {
                if (board[i] != null) {
                    clonedBoard.board[i] = board[i].clone();
                }
            }

            clonedBoard.legalMoves = new ArrayList<>(this.legalMoves);

            clonedBoard.turn = this.turn;
            clonedBoard.colorOnFront = this.colorOnFront;
            clonedBoard.isCheck = this.isCheck;
            clonedBoard.moveHistory = this.moveHistory;

            return clonedBoard;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}