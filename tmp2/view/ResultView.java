package view;

import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public final class ResultView extends JPanel {
    private final JLabel winner = new JLabel("", SwingConstants.CENTER);
    private final JLabel firstScore = new JLabel();
    private final JLabel secondScore = new JLabel();
    private final JComboBox<String> firstPlayer = new JComboBox<>(new String[] {"Player 1", "Player 2"});
    private final JButton playAgain = new JButton("Play Again");
    private final JButton returnToMenu = new JButton("Return to Main Menu");

    public ResultView(){
        super(new GridBagLayout());
        winner.setFont(winner.getFont().deriveFont(30f));

        JPanel scores = new JPanel();
        scores.add(firstScore);
        scores.add(secondScore);

        JLabel firstLabel = new JLabel("Go first next game");
        firstLabel.setLabelFor(firstPlayer);
        JPanel setup = new JPanel();
        setup.add(firstLabel);
        setup.add(firstPlayer);

        JPanel actions = new JPanel();
        actions.add(playAgain);
        actions.add(returnToMenu);

        JPanel content = new JPanel(new GridLayout(4, 1, 0, 8));
        content.add(winner);
        content.add(scores);
        content.add(setup);
        content.add(actions);
        add(content);
    }

    public void showResult(int first, int second, int winningPlayer) {
        if (winningPlayer == 0) {
            winner.setText("Draw");
        } else {
            winner.setText("Winner is player " + winningPlayer);
        }

        firstScore.setText("First Player: " + first + " pts");
        secondScore.setText("Second Player: " + second + " pts");
    }

    public void setStartingPlayer(int player) {
        firstPlayer.setSelectedIndex(player-1);
    }
    
    public int getStartingPlayer() {
        return firstPlayer.getSelectedIndex()+1;
    }

    public void onPlayAgain(ActionListener listener) {
        playAgain.addActionListener(listener);
    }

    public void onReturnToMenu(ActionListener listener) {
        returnToMenu.addActionListener(listener);
    }
}
