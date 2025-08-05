public class Piece implements Cloneable {
    public PieceType type;
    public final int color;
    public boolean hasMoved = false;
    public double value;
    private double[][] table;

    private static final double[][] PAWN_TABLE = {
            {0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0},
            {5.0, 5.0, 5.0, 5.0, 5.0, 5.0, 5.0, 5.0},
            {1.0, 1.5, 2.0, 2.5, 2.5, 2.0, 1.5, 1.0},
            {0.5, 1.0, 1.5, 2.0, 2.0, 1.5, 1.0, 0.5},
            {0.2, 0.5, 1.0, 1.5, 1.5, 1.0, 0.5, 0.2},
            {0.1, 0.2, 0.5, 1.0, 1.0, 0.5, 0.2, 0.1},
            {0.1, 0.1, 0.2, 0.2, 0.2, 0.2, 0.1, 0.1},
            {0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0}
    };

    private static final double[][] KNIGHT_TABLE = {
            {-5.0, -4.0, -3.0, -3.0, -3.0, -3.0, -4.0, -5.0},
            {-4.0, -2.0, 0.0, 1.0, 1.0, 0.0, -2.0, -4.0},
            {-3.0, 0.5, 1.5, 2.0, 2.0, 1.5, 0.5, -3.0},
            {-3.0, 1.0, 2.0, 3.0, 3.0, 2.0, 1.0, -3.0},
            {-3.0, 1.0, 2.0, 3.0, 3.0, 2.0, 1.0, -3.0},
            {-3.0, 0.5, 1.5, 2.0, 2.0, 1.5, 0.5, -3.0},
            {-4.0, -2.0, 0.0, 1.0, 1.0, 0.0, -2.0, -4.0},
            {-5.0, -4.0, -3.0, -3.0, -3.0, -3.0, -4.0, -5.0}
    };

    private static final double[][] BISHOP_TABLE = {
            {-2.0, -1.0, -1.0, -1.0, -1.0, -1.0, -1.0, -2.0},
            {-1.0, 0.0, 0.5, 1.0, 1.0, 0.5, 0.0, -1.0},
            {-1.0, 0.5, 1.0, 1.5, 1.5, 1.0, 0.5, -1.0},
            {-1.0, 1.0, 1.5, 2.0, 2.0, 1.5, 1.0, -1.0},
            {-1.0, 1.0, 1.5, 2.0, 2.0, 1.5, 1.0, -1.0},
            {-1.0, 0.5, 1.0, 1.5, 1.5, 1.0, 0.5, -1.0},
            {-1.0, 0.0, 0.5, 1.0, 1.0, 0.5, 0.0, -1.0},
            {-2.0, -1.0, -1.0, -1.0, -1.0, -1.0, -1.0, -2.0}
    };

    private static final double[][] ROOK_TABLE = {
            {0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5},
            {1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0},
            {0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0},
            {0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0},
            {0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0},
            {0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0},
            {1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0},
            {0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5}
    };

    private static final double[][] QUEEN_TABLE = {
            {-2.0, -1.0, -1.0, 0.0, 0.0, -1.0, -1.0, -2.0},
            {-1.0, 0.0, 0.0, 1.0, 1.0, 0.0, 0.0, -1.0},
            {-1.0, 0.0, 1.0, 1.0, 1.0, 1.0, 0.0, -1.0},
            {0.0, 0.0, 1.0, 1.5, 1.5, 1.0, 0.0, 0.0},
            {0.0, 0.0, 1.0, 1.5, 1.5, 1.0, 0.0, 0.0},
            {-1.0, 0.0, 1.0, 1.0, 1.0, 1.0, 0.0, -1.0},
            {-1.0, 0.0, 0.0, 1.0, 1.0, 0.0, 0.0, -1.0},
            {-2.0, -1.0, -1.0, 0.0, 0.0, -1.0, -1.0, -2.0}
    };

    private static final double[][] KING_TABLE = {
            {-3.0, -4.0, -4.0, -5.0, -5.0, -4.0, -4.0, -3.0},
            {-3.0, -4.0, -4.0, -50.0, -50.0, -4.0, -4.0, -3.0},
            {-3.0, -4.0, -4.0, -5.0, -5.0, -4.0, -4.0, -3.0},
            {-2.0, -3.0, -3.0, -4.0, -4.0, -3.0, -3.0, -2.0},
            {-1.0, -2.0, -2.0, -3.0, -3.0, -2.0, -2.0, -1.0},
            {0.0, -1.0, -1.0, -1.0, -1.0, -1.0, -1.0, 0.0},
            {-2.0, -2.0, -2.0, -3.0, -3.0, -2.0, -2.0, -2.0},
            {0.1, 1.0, 10.0, -2.0, 2.0, 1.0, 12.0, 1.0}
    };

    public Piece(PieceType type, int color) {
        this.type = type;
        this.color = color;

        value = switch (type) {
            case PAWN -> 1;
            case BISHOP, KNIGHT -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            case KING -> 0;
        } * color;
    }

    private void rotateTable() {
        double[][] rotated = new double[8][8];
        for (int row = 0; row < 8; row++) {
            rotated[row] = table[7 - row];
        }
        table = rotated;
    }

    public double[][] getTable(int colorOnFront) {
        table = switch (type) {
            case PAWN -> PAWN_TABLE;
            case KNIGHT -> KNIGHT_TABLE;
            case BISHOP -> BISHOP_TABLE;
            case ROOK -> ROOK_TABLE;
            case QUEEN -> QUEEN_TABLE;
            case KING -> KING_TABLE;
        };

        if (color * colorOnFront == -1) {
            rotateTable();
        }

        return table;
    }

    @Override
    public Piece clone() {
        try {
            return (Piece) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @Override
    public String toString() {
        String p = switch (type) {
            case PAWN -> "p";
            case BISHOP -> "b";
            case KNIGHT -> "n";
            case ROOK -> "r";
            case QUEEN -> "q";
            case KING -> "k";
            case null -> ".";
        };

        if (color == 1) p = p.toUpperCase();

        return p;
    }
}
