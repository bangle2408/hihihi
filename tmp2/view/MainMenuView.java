package view;

import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

public final class MainMenuView extends JPanel {
    private static final String INSTRUCTIONS = """
    How to play Ô ăn quan

    Setup

    Ô ăn quan is a two-player game. The board has two rows of five square pits and one semicircular end pit at each end. Each player controls the row of five square pits in front of them.

    Put five small pieces in each square pit and one large piece in each end pit. Decide who goes first, then take turns.

    Sowing pieces

    1. Pick a square pit in your row that has pieces and scoop them all up.
    2. Choose a direction around the board. Starting with the next pit in that direction, drop one piece into each pit you pass until your hand is empty. Both rows and both end pits are part of the loop.
    3. After dropping your last piece, look one pit ahead in the same direction. If it's a square pit with pieces in it, scoop them all up and keep sowing. If it's empty, check whether you can capture. If it's an end pit with pieces in it, your turn ends.

    Capturing pieces

    If the next pit is empty and the one right after it has pieces, skip the empty pit and take all the pieces from the other pit. Set the captured pieces aside for scoring. You can capture pieces from square pits and end pits.

    After a capture, look ahead from the pit you just emptied, still going in the same direction. If you see another empty pit followed by a pit with pieces, capture again. Your turn ends when that pattern stops. Your turn also ends if the first two pits ahead after sowing are both empty.

    For example, if the next four pits after your last drop contain 0, 4, 0 and 3 pieces, take the four pieces from the second pit, then the three from the fourth.

    When your row is empty

    If all five pits in your row are empty at the start of your turn, use up to five small pieces from the ones you've captured. If you're short, borrow the missing pieces from your opponent's captured small pieces. If you're still short, take the remaining small pieces from your opponent's row, then from the left and right end pits as needed.

    Put one piece in each pit, then choose a pit to start your move. Any captured pieces you put back come out of your total. Repay borrowed pieces when you tally the final scores.

    Ending the game and scoring

    The game ends when both end pits are empty. An end pit with small pieces in it still counts as occupied.

    Collect any pieces left in your five square pits, add them to your captured pieces and repay any pieces you borrowed. Each small piece is worth 1 point and each large piece is worth 5 points. The player with more points wins. Equal scores are a tie.
    """;
    private final JComboBox<String> firstPlayer = new JComboBox<>(new String[] {"Player 1", "Player 2"});
    private final JButton start = new JButton("Start");
    private final JButton help = new JButton("Help");
    private final JButton exit = new JButton("Exit");

    public MainMenuView(){
        super(new GridBagLayout());

        JLabel title = new JLabel("O AN QUAN", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(32f));

        JLabel firstLabel = new JLabel("First to go");
        firstLabel.setLabelFor(firstPlayer);
        JPanel setup = new JPanel();
        setup.add(firstLabel);
        setup.add(firstPlayer);

        JPanel actions = new JPanel();
        actions.add(start);
        actions.add(help);
        actions.add(exit);

        JPanel content = new JPanel(new GridLayout(3,1,0,12));
        content.add(title);
        content.add(setup);
        content.add(actions);
        add(content);
    }

    public int getStartingPlayer() {
        return firstPlayer.getSelectedIndex() + 1;
    }

    public void onStart(ActionListener listener) {
        start.addActionListener(listener);
    }

    public void onHelp(ActionListener listener) {
        help.addActionListener(listener);
    }

    public void onExit(ActionListener listener) {
        exit.addActionListener(listener);
    }

    public void showInstructions() {
        JTextArea text = new JTextArea(INSTRUCTIONS, 15, 45);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setCaretPosition(0);
        
        JOptionPane.showMessageDialog(this, new JScrollPane(text), "Instruction", JOptionPane.PLAIN_MESSAGE);
    }

    public boolean confirmExit(Component window){
        int answer = JOptionPane.showConfirmDialog(window, "Do you really want to quit?", "Confirm Exit", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }
}
