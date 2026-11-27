package model.board;

public abstract class Pit {
    private int smallPieces;
    private int largePieces;

    protected Pit(int smallPieces, int largePieces) {
        this.smallPieces = smallPieces;
        this.largePieces = largePieces;
    }

    public abstract boolean canStartSowing();

    final boolean isEmpty(){
        if (this.smallPieces <= 0 && this.largePieces <= 0){
            return true;
        }

        return false;
    }

    final void addSmallPiece(){
        this.smallPieces += 1;
    }

    final int takeSmallPieces(int amount) {
        int taken = Math.min(amount, this.smallPieces);
        this.smallPieces -= taken;
        return taken;
    }
    
    final void clear() {
        this.smallPieces = 0;
        this.largePieces = 0;
    }

    final int getLargePieces(){
        return this.largePieces;
    }

    final int getSmallPieces(){
        return this.smallPieces;
    }
}
