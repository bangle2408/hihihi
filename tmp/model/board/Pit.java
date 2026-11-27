package model.board;

public abstract class Pit {
    private int smallPieces;
    private int largePieces;

    protected Pit(int smallPieces, int largePieces) {
        this.smallPieces = smallPieces;
        this.largePieces = largePieces;
    }

    public abstract boolean canStartSowing();

    final boolean isEmpty() {
        return smallPieces == 0 && largePieces == 0;
    }

    final int getSmallPieces() {
        return smallPieces;
    }

    final int getLargePieces() {
        return largePieces;
    }

    final void addSmallPiece() {
        smallPieces++;
    }

    final int takeSmallPieces(int maximum) {
        int taken = Math.min(smallPieces, maximum);
        smallPieces -= taken;
        return taken;
    }

    final void clear() {
        smallPieces = 0;
        largePieces = 0;
    }
}
