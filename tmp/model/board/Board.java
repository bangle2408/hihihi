package model.board;

public final class Board {
    public static final int PIT_COUNT = 12;
    public static final int ROW_SIZE = 5;
    public static final int LEFT_END = 0;
    public static final int RIGHT_END = 6;

    private final Pit[] pits = new Pit[PIT_COUNT];

    public Board() {
        for (int i = 0; i < pits.length; i++) {
            pits[i] = i == LEFT_END || i == RIGHT_END ? new EndPit() : new SquarePit();
        }
    }

    public int firstPitOfRow(int player) {
        return player == 1 ? LEFT_END + 1 : RIGHT_END + 1;
    }

    public boolean isInRow(int pit, int player) {
        int first = firstPitOfRow(player);
        return pit >= first && pit < first + ROW_SIZE;
    }

    public boolean isRowEmpty(int player) {
        int first = firstPitOfRow(player);
        for (int i = first; i < first + ROW_SIZE; i++) {
            if (!pits[i].isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public int nextPit(int pit, boolean clockwise) {
        int step = clockwise ? 1 : PIT_COUNT - 1;
        return (pit + step) % PIT_COUNT;
    }

    public boolean areEndPitsEmpty() {
        return pits[LEFT_END].isEmpty() && pits[RIGHT_END].isEmpty();
    }

    public boolean isEmpty(int pit) {
        return pits[pit].isEmpty();
    }

    public boolean canStartSowing(int pit) {
        return pits[pit].canStartSowing();
    }

    public int getSmallPieces(int pit) {
        return pits[pit].getSmallPieces();
    }

    public int getLargePieces(int pit) {
        return pits[pit].getLargePieces();
    }

    public int pickUpForSowing(int pit) {
        if (!pits[pit].canStartSowing()) {
            throw new IllegalArgumentException("A sowing pickup requires a nonempty square pit.");
        }
        return pits[pit].takeSmallPieces(pits[pit].getSmallPieces());
    }

    public void sowOne(int pit) {
        pits[pit].addSmallPiece();
    }

    public void clearPit(int pit) {
        pits[pit].clear();
    }

    public void refillRow(int player) {
        int first = firstPitOfRow(player);
        for (int i = first; i < first + ROW_SIZE; i++) {
            pits[i].addSmallPiece();
        }
    }

    public void takeSmallPiecesForLoan(int lender, int amount) {
        int first = firstPitOfRow(lender);
        for (int i = first; i < first + ROW_SIZE && amount > 0; i++) {
            amount -= pits[i].takeSmallPieces(amount);
        }
        // If both captured piles and the lender's row run short, the only remaining small pieces are in the end pits.
        amount -= pits[LEFT_END].takeSmallPieces(amount);
        pits[RIGHT_END].takeSmallPieces(amount);
    }
}
