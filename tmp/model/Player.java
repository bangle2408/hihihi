package model;

public final class Player {
    private static final int LARGE_PIECE_POINTS = 5;

    private int capturedSmall;
    private int capturedLarge;
    private int borrowedSmall;

    void collect(int small, int large) {
        capturedSmall += small;
        capturedLarge += large;
    }

    int takeSmallPieces(int maximum) {
        int taken = Math.min(capturedSmall, maximum);
        capturedSmall -= taken;
        return taken;
    }

    void borrow(int smallPieces) {
        borrowedSmall += smallPieces;
    }

    int getCapturedPoints() {
        return capturedSmall + capturedLarge * LARGE_PIECE_POINTS;
    }

    int getBorrowedSmall() {
        return borrowedSmall;
    }
}
