package model.board;

public final class SquarePit extends Pit {
    SquarePit() {
        super(5, 0);
    }

    @Override
    public boolean canStartSowing() {
        return !isEmpty();
    }

}
