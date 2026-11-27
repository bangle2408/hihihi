package model;

public final class GameResult {
    private final int firstScore;
    private final int secondScore;

    GameResult(int firstScore, int secondScore) {
        this.firstScore = firstScore;
        this.secondScore = secondScore;
    }

    public int getFirstScore() {
        return firstScore;
    }

    public int getSecondScore() {
        return secondScore;
    }

    public int getWinner() {
        if (firstScore == secondScore) {
            return 0;
        }
        return firstScore > secondScore ? 1 : 2;
    }
}
