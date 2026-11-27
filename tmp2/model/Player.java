package model;

public final class Player {
    private final static int LARGE_PIECE_POINTS=5;
    private int capturedSmall;
    private int capturedLarge;
    private int borrowedSmall;

    void collect(int small, int large) {
        this.capturedLarge += large;
        this.capturedSmall += small;
    }

    int takeSmallPieces(int maximum){ 
        int taken = Math.min(maximum, this.capturedSmall);
        this.capturedSmall -= taken;
        return taken;
    }

    void borrow(int smallPieces){
        this.borrowedSmall += smallPieces;
    }

    int getCapturedPoints(){
        return this.capturedLarge*LARGE_PIECE_POINTS + this.capturedSmall;
    }

    int getBorrowedSmall(){
        return this.borrowedSmall;
    }
}
