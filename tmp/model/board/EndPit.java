package model.board;

public final class EndPit extends Pit {
    EndPit() {
        super(0, 1);
    }

    @Override
    public boolean canStartSowing() {
        return false;
    }
}
