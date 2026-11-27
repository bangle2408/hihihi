package model.board;

public final class Board {
    public static final int PIT_COUNT=12;
    public static final int ROW_SIZE = 5;
    public static final int LEFT_END = 0;
    public static final int RIGHT_END= 6;

    private final Pit[] pits = new Pit[PIT_COUNT];

    public Board(){
        pits[LEFT_END] = new EndPit();
        pits[RIGHT_END] = new EndPit();

        for (int i = 0; i < PIT_COUNT; i++) {
            if (i != LEFT_END && i != RIGHT_END) {
                pits[i] = new SquarePit();
            }
        }
    }

    public int firstPitOfRow(int player) {
        return player==1 ? LEFT_END + 1 : RIGHT_END + 1;
    }

    public boolean isInRow(int pit, int player) {
        int first = firstPitOfRow(player);
        return (pit >= first && pit < first+ROW_SIZE);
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
        if (clockwise) {
            return (pit + 1)%PIT_COUNT;
        }

        return (pit+PIT_COUNT-1)%PIT_COUNT;
    }

    public boolean areEndPitsEmpty() {
        return (isEmpty(LEFT_END) && isEmpty(RIGHT_END));
    }

    public boolean isEmpty(int pit){
        return pits[pit].isEmpty();
    }

    public boolean canStartSowing(int pit){
        return pits[pit].canStartSowing();
    }

    public int getSmallPieces(int pit){
        return pits[pit].getSmallPieces();
    }

    public int getLargePieces(int pit){
        return pits[pit].getLargePieces();
    }

    public int pickUpForSowing(int pit){
        if (!canStartSowing(pit)){
            throw new IllegalArgumentException("A sowing pickup requires a nonempty square pit");
        }
        return pits[pit].takeSmallPieces(pits[pit].getSmallPieces());
    }

    public void sowOne(int pit){
        pits[pit].addSmallPiece();
    }

    public void clearPit(int pit){
        pits[pit].clear();
    }

    public void refillRow(int player){
        int first = firstPitOfRow(player);
        for (int i = first; i<first+ROW_SIZE; i++){
            pits[i].addSmallPiece();
        }
    }

    public void takeSmallPiecesForLoan(int lender, int amount){
        int first = firstPitOfRow(lender);
        for (int i = first; i<first+ROW_SIZE && amount > 0;i++){
            amount -= pits[i].takeSmallPieces(amount);
        }
        amount -= pits[LEFT_END].takeSmallPieces(amount);
        pits[RIGHT_END].takeSmallPieces(amount);
    }
}
