package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

public final class ResultView extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JLabel winner = new JLabel();
    private final JLabel firstScore = new JLabel();
    private final JLabel secondScore = new JLabel();
    private final JComboBox<String> firstPlayer = new JComboBox<>(new String[]{"Người chơi 1", "Người chơi 2"});
    private final JButton playAgain = new JButton("Chơi lại");
    private final JButton returnToMenu = new JButton("Về menu");

    public ResultView() {
        super(new GridBagLayout());
        setBackground(new Color(249, 244, 231));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        winner.setFont(winner.getFont().deriveFont(Font.BOLD, 34f));
        winner.setForeground(new Color(46, 61, 48));
        winner.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel scores = new JPanel();
        scores.setOpaque(false);
        scores.add(firstScore);
        scores.add(secondScore);
        for (JLabel score : new JLabel[]{firstScore, secondScore}) {
            score.setFont(score.getFont().deriveFont(Font.BOLD, 18f));
            score.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        }

        JLabel firstLabel = new JLabel("Ván sau đi trước");
        firstLabel.setLabelFor(firstPlayer);
        JPanel setup = new JPanel();
        setup.setOpaque(false);
        setup.add(firstLabel);
        setup.add(firstPlayer);
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.add(playAgain);
        buttons.add(returnToMenu);

        content.add(winner);
        content.add(Box.createVerticalStrut(12));
        content.add(scores);
        content.add(Box.createVerticalStrut(25));
        content.add(setup);
        content.add(buttons);
        add(content);
    }

    public void showResult(int first, int second, int winningPlayer) {
        winner.setText(winningPlayer == 0 ? "Hai người hòa" : "Người chơi " + winningPlayer + " thắng");
        firstScore.setText("Người chơi 1: " + first + " điểm");
        secondScore.setText("Người chơi 2: " + second + " điểm");
    }

    public void setStartingPlayer(int player) {
        firstPlayer.setSelectedIndex(player - 1);
    }

    public int getStartingPlayer() {
        return firstPlayer.getSelectedIndex() + 1;
    }

    public void onPlayAgain(ActionListener listener) {
        playAgain.addActionListener(listener);
    }

    public void onReturnToMenu(ActionListener listener) {
        returnToMenu.addActionListener(listener);
    }
}
