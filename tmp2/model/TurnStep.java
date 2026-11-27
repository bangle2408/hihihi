package model;

public final class TurnStep {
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

    TurnStep(int kind, int pit, int small, int large, int seat, int skippedPit, int score) {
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