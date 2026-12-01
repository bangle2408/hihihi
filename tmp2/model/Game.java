package model;

import model.board.Board;

public final class Game {
    private final Board board = new Board();
    private final Player[] players = {new Player(), new Player()};

    private int currentPlayer;
    private boolean rowRefilled;
    private GameResult result;

    public Game(int startingPlayer){
        if (startingPlayer != 1 && startingPlayer != 2) {
            throw new IllegalArgumentException("The starting player must be first (1) or second (2).");
        }
        this.currentPlayer = startingPlayer;
    }

    public int getCurrentPlayer(){
        return this.currentPlayer;
    }

    public int getSmallPieces(int pit){
        return board.getSmallPieces(pit);
    }

    public int getLargePieces(int pit){
        return board.getLargePieces(pit);
    }

    public int getCapturedPoints(int player) {
        return players[player-1].getCapturedPoints();
    }

    public boolean wasRowRefilled(){
        return rowRefilled;
    }

    public GameResult getResult(){
        return result;
    }

    public boolean canStartFrom(int pit){
        return result == null && board.isInRow(pit, this.currentPlayer) && board.canStartSowing(pit);
    }

    private int sow(int pit, boolean clockwise) {
        do { 
            int inHand = board.pickUpForSowing(pit);

            for (int i = 0; i<inHand; i++){
                pit = board.nextPit(pit, clockwise);
                board.sowOne(pit);
            }

            pit = board.nextPit(pit, clockwise);
        } while (board.canStartSowing(pit));

        return pit;
    }

    private void collectPit(int seat, int pit) {
        if (board.isEmpty(pit)){
            return;
        }

        Player player = players[seat - 1];
        int small = board.getSmallPieces(pit);
        int large = board.getLargePieces(pit);

        player.collect(small, large);
        board.clearPit(pit);
    }

    private void capture(int nextPit, boolean clockwise) {
        while (board.isEmpty(nextPit)) {
            int target = board.nextPit(nextPit, clockwise);
            if (board.isEmpty(target)) {return;}

            collectPit(currentPlayer, target);

            if (board.areEndPitsEmpty()) {return;}
            
            nextPit = board.nextPit(target, clockwise);
        }
    }

    private void refillRow(){
        Player player = players[currentPlayer-1];
        int lenderSeat = 3 - currentPlayer;
        Player lender =  players[lenderSeat - 1];

        int usedOwnPieces = player.takeSmallPieces(Board.ROW_SIZE);
        int borrowed = Board.ROW_SIZE - usedOwnPieces;
        int takenFromLender = lender.takeSmallPieces(borrowed);
        int missing = borrowed - takenFromLender;

        if (missing > 0) {
            board.takeSmallPiecesForLoan(lenderSeat, missing);
        }

        player.borrow(borrowed);
        board.refillRow(currentPlayer);
    }

    private void finish() {
        for (int seat = 1; seat <= players.length; seat++){
            int first = board.firstPitOfRow(seat);
            for (int pit = first; pit < first + Board.ROW_SIZE; pit++) {
                collectPit(seat, pit);
            }
        }

        int firstDebt = players[0].getBorrowedSmall();
        int secondDebt = players[1].getBorrowedSmall();
        int firstScore = players[0].getCapturedPoints() - firstDebt + secondDebt;
        int secondScore = players[1].getCapturedPoints() - secondDebt + firstDebt;

        result = new GameResult(firstScore, secondScore);
    }

    public boolean playTurn(int startingPit, boolean clockwise) {
        if (!canStartFrom(startingPit)){return false;}

        int next = sow(startingPit, clockwise);
        capture(next, clockwise);

        if (board.areEndPitsEmpty()){finish();}
        else {
            currentPlayer = 3-currentPlayer;
            rowRefilled = board.isRowEmpty(currentPlayer);
            if (rowRefilled){refillRow();}
        }
        return true;
    }
}
