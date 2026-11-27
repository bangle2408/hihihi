package model;

import java.util.ArrayList;
import java.util.List;
import model.board.Board;

public final class Game {
    private final Board board = new Board();
    private final Player[] players = {new Player(), new Player()};
    private final List<TurnStep> turnSteps = new ArrayList<>();

    private int currentPlayer;
    private boolean rowRefilled;
    private GameResult result;

    public Game(int startingPlayer) {
        if (startingPlayer != 1 && startingPlayer != 2) {
            throw new IllegalArgumentException("The starting player must be 1 or 2.");
        }
        currentPlayer = startingPlayer;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public int getSmallPieces(int pit) {
        return board.getSmallPieces(pit);
    }

    public int getLargePieces(int pit) {
        return board.getLargePieces(pit);
    }

    public int getCapturedPoints(int player) {
        return players[player - 1].getCapturedPoints();
    }

    public boolean wasRowRefilled() {
        return rowRefilled;
    }

    public GameResult getResult() {
        return result;
    }

    public List<TurnStep> getTurnSteps() {
        return new ArrayList<>(turnSteps);
    }

    public boolean canStartFrom(int pit) {
        return result == null && board.isInRow(pit, currentPlayer) && board.canStartSowing(pit);
    }

    public boolean playTurn(int startingPit, boolean clockwise) {
        turnSteps.clear();
        if (!canStartFrom(startingPit)) {
            return false;
        }

        int next = sow(startingPit, clockwise);
        capture(next, clockwise);
        if (board.areEndPitsEmpty()) {
            finish();
        } else {
            currentPlayer = 3 - currentPlayer;
            rowRefilled = board.isRowEmpty(currentPlayer);
            if (rowRefilled) {
                refillRow();
            }
        }
        return true;
    }

    private int sow(int pit, boolean clockwise) {
        do {
            int inHand = board.pickUpForSowing(pit);
            turnSteps.add(new TurnStep(TurnStep.PICK_UP, pit, inHand, 0, currentPlayer, -1, 0));
            for (int i = 0; i < inHand; i++) {
                pit = board.nextPit(pit, clockwise);
                board.sowOne(pit);
                turnSteps.add(new TurnStep(TurnStep.DROP, pit, 1, 0, currentPlayer, -1, 0));
            }
            pit = board.nextPit(pit, clockwise);
        } while (board.canStartSowing(pit));
        return pit;
    }

    private void capture(int nextPit, boolean clockwise) {
        while (board.isEmpty(nextPit)) {
            int target = board.nextPit(nextPit, clockwise);
            if (board.isEmpty(target)) {
                return;
            }
            collectPit(currentPlayer, target, nextPit);
            if (board.areEndPitsEmpty()) {
                return;
            }
            nextPit = board.nextPit(target, clockwise);
        }
    }

    private void refillRow() {
        Player player = players[currentPlayer - 1];
        int lenderSeat = 3 - currentPlayer;
        Player lender = players[lenderSeat - 1];
        int borrowed = Board.ROW_SIZE - player.takeSmallPieces(Board.ROW_SIZE);
        int missing = borrowed - lender.takeSmallPieces(borrowed);
        if (missing > 0) {
            board.takeSmallPiecesForLoan(lenderSeat, missing);
        }
        player.borrow(borrowed);
        board.refillRow(currentPlayer);
    }

    private void collectPit(int seat, int pit, int skippedPit) {
        if (board.isEmpty(pit)) {
            return;
        }
        Player player = players[seat - 1];
        int small = board.getSmallPieces(pit);
        int large = board.getLargePieces(pit);
        player.collect(small, large);
        board.clearPit(pit);
        turnSteps.add(new TurnStep(TurnStep.COLLECT, pit, small, large, seat, skippedPit,
            player.getCapturedPoints()));
    }

    private void finish() {
        for (int seat = 1; seat <= players.length; seat++) {
            int first = board.firstPitOfRow(seat);
            for (int pit = first; pit < first + Board.ROW_SIZE; pit++) {
                collectPit(seat, pit, -1);
            }
        }
        int firstDebt = players[0].getBorrowedSmall();
        int secondDebt = players[1].getBorrowedSmall();
        result = new GameResult(
            players[0].getCapturedPoints() - firstDebt + secondDebt,
            players[1].getCapturedPoints() - secondDebt + firstDebt);
    }

    public static final class TurnStep {
        public static final int PICK_UP = 0;
        public static final int DROP = 1;
        public static final int COLLECT = 2;

        private final int kind;
        private final int pit;
        private final int small;
        private final int large;
        private final int seat;
        private final int skippedPit;
        private final int score;

        private TurnStep(int kind, int pit, int small, int large, int seat, int skippedPit, int score) {
            this.kind = kind;
            this.pit = pit;
            this.small = small;
            this.large = large;
            this.seat = seat;
            this.skippedPit = skippedPit;
            this.score = score;
        }

        public int getKind() {
            return kind;
        }

        public int getPit() {
            return pit;
        }

        public int getSmall() {
            return small;
        }

        public int getLarge() {
            return large;
        }

        public int getSeat() {
            return seat;
        }

        public int getSkippedPit() {
            return skippedPit;
        }

        public int getScore() {
            return score;
        }
    }
}
