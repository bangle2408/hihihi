package model;

public final class GameResult {
    private final int firstScore;
    private final int secondScore;

    GameResult(int first, int second){
        this.firstScore = first;
        this.secondScore = second;
    }

    public int getFirstScore(){
        return this.firstScore;
    }

    public int getSecondScore(){
        return this.secondScore;
    }

    public int getWinner(){
        if (this.firstScore == this.secondScore) {return 0;}
        else if (this.firstScore > this.secondScore) {return 1;}
        return 2;
    }
}
