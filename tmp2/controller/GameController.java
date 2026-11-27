package controller;

import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import model.Game;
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

    public GameController(JFrame window) {
        this.window = window;
        screens.setPreferredSize(new Dimension(820, 510));
        screens.add(menu, MENU_CARD);
        screens.add(gameplay, GAME_CARD);
        screens.add(result, RESULT_CARD);
        window.setContentPane(screens);

        menu.onStart(event -> startGame(menu.getStartingPlayer()));
        menu.onHelp(event -> menu.showInstructions());
        menu.onExit(event -> requestExit());

        gameplay.onDirection(true, event -> makeMove(true));
        gameplay.onDirection(false, event -> makeMove(false));
        
        result.onPlayAgain(event -> startGame(result.getStartingPlayer()));
        result.onReturnToMenu(event -> returnToMenu());

        returnToMenu();
    }

    private void startGame(int startingPlayer) {
        game = new Game(startingPlayer);
        result.setStartingPlayer(startingPlayer);
        updateBoard();
        layout.show(screens, GAME_CARD);
    }

    private void updateBoard() {
        int[] small = new int[Board.PIT_COUNT];
        int[] large = new int[Board.PIT_COUNT];
        boolean[] selectable = new boolean[Board.PIT_COUNT];

        for (int pit = 0; pit < Board.PIT_COUNT; pit ++){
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

    public void requestExit() {
        if (menu.confirmExit(window)){
            window.dispose();
        }
    }

    private void makeMove(boolean clockwise) {
        if (game == null) {
            return;
        }

        int startingPit = gameplay.getSelectedPit();
        if (!game.playTurn(startingPit, clockwise)) {
            return;
        }
        finishTurn();
    }

    private void finishTurn() {
        GameResult finalResult = game.getResult();
        if (finalResult == null) {
            updateBoard();
            return;
        }

        result.showResult(finalResult.getFirstScore(), finalResult.getSecondScore(),finalResult.getWinner()); 
        layout.show(screens, RESULT_CARD);
    }
    
}
