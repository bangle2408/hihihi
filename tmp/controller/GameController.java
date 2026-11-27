package controller;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import model.Game;
import model.Game.TurnStep;
import model.GameResult;
import model.board.Board;
import view.GameplayView;
import view.MainMenuView;
import view.ResultView;

public final class GameController {
    private static final String MENU_CARD = "menu";
    private static final String GAME_CARD = "game";
    private static final String RESULT_CARD = "result";

    private final JFrame window;
    private final CardLayout layout = new CardLayout();
    private final JPanel screens = new JPanel(layout);
    private final MainMenuView menu = new MainMenuView();
    private final GameplayView gameplay = new GameplayView();
    private final ResultView result = new ResultView();

    private Game game;
    private boolean animating;

    public GameController(JFrame window) {
        this.window = window;
        screens.setPreferredSize(new Dimension(820, 510));
        screens.add(menu, MENU_CARD);
        screens.add(gameplay, GAME_CARD);
        screens.add(result, RESULT_CARD);
        window.setContentPane(screens);

        menu.onStart(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                startGame(menu.getStartingPlayer());
            }
        });
        menu.onHelp(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                menu.showInstructions();
            }
        });
        menu.onExit(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                requestExit();
            }
        });
        gameplay.onDirection(true, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                makeMove(true);
            }
        });
        gameplay.onDirection(false, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                makeMove(false);
            }
        });
        result.onPlayAgain(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                startGame(result.getStartingPlayer());
            }
        });
        result.onReturnToMenu(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                returnToMenu();
            }
        });
        returnToMenu();
    }

    public void requestExit() {
        if (menu.confirmExit(window)) {
            gameplay.stopAnimation();
            window.dispose();
        }
    }

    private void startGame(int startingPlayer) {
        game = new Game(startingPlayer);
        result.setStartingPlayer(startingPlayer);
        updateBoard();
        layout.show(screens, GAME_CARD);
    }

    private void makeMove(boolean clockwise) {
        if (game == null || animating || !game.playTurn(gameplay.getSelectedPit(), clockwise)) {
            return;
        }
        List<TurnStep> steps = game.getTurnSteps();
        int dropDuration = Math.max(55, Math.min(150, 6000 / steps.size()));
        animating = true;
        gameplay.beginAnimation();
        playStep(steps, 0, dropDuration);
    }

    private void playStep(List<TurnStep> steps, int index, int dropDuration) {
        if (index == steps.size()) {
            finishTurn();
            return;
        }
        TurnStep step = steps.get(index);
        Runnable next = new Runnable() {
            @Override
            public void run() {
                playStep(steps, index + 1, dropDuration);
            }
        };
        if (step.getKind() == TurnStep.PICK_UP) {
            gameplay.animatePickup(step.getPit(), step.getSmall(), next);
        } else if (step.getKind() == TurnStep.DROP) {
            gameplay.animateDrop(step.getPit(), dropDuration, next);
        } else {
            gameplay.animateCollection(step.getPit(), step.getSkippedPit(), step.getSeat(),
                step.getSmall(), step.getLarge(), step.getScore(), next);
        }
    }

    private void finishTurn() {
        animating = false;
        GameResult finalResult = game.getResult();
        if (finalResult == null) {
            updateBoard();
        } else {
            result.showResult(finalResult.getFirstScore(), finalResult.getSecondScore(), finalResult.getWinner());
            layout.show(screens, RESULT_CARD);
        }
    }

    private void updateBoard() {
        int[] small = new int[Board.PIT_COUNT];
        int[] large = new int[Board.PIT_COUNT];
        boolean[] selectable = new boolean[Board.PIT_COUNT];
        for (int pit = 0; pit < Board.PIT_COUNT; pit++) {
            small[pit] = game.getSmallPieces(pit);
            large[pit] = game.getLargePieces(pit);
            selectable[pit] = game.canStartFrom(pit);
        }
        gameplay.showBoard(small, large, selectable, game.getCurrentPlayer(), game.wasRowRefilled());
        gameplay.showScores(game.getCapturedPoints(1), game.getCapturedPoints(2));
    }

    private void returnToMenu() {
        game = null;
        layout.show(screens, MENU_CARD);
    }
}
