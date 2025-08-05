public class Move {
    public int start;
    public int target;
    public Piece promoteTo;

    public Move(int start, int target, Piece promoteTo) {
        this.start = start;
        this.target = target;
        this.promoteTo = promoteTo;
    }

    private String[] letters = {"a", "b", "c", "d", "e", "f", "g", "h"};

    @Override
    public String toString() {
        return letters[start % 8] + (64 - start) / 8 + " " + letters[target % 8] + (64 - target) / 8;
    }
}
