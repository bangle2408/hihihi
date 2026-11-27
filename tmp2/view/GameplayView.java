package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.StrokeBorder;

public final class GameplayView extends JPanel {
    private static final String MOVE_PROMPT = "Pick a pit and the sowing direction";
    
    private final PitButton[] pits = new PitButton[12];
    private final JLabel turn = new JLabel();
    private final JLabel[] scores = {new JLabel(), new JLabel()};
    private final JLabel upperRow = new JLabel("Player 1", SwingConstants.CENTER);
    private final JLabel lowerRow = new JLabel("Player 2", SwingConstants.CENTER);
    private final JLabel prompt = new JLabel(MOVE_PROMPT, SwingConstants.CENTER);
    private final JButton clockwiseButton = new JButton("Clockwise");
    private final JButton counterclockwiseButton = new JButton("Counter Clockwise");
    private int selectedPit = -1;

    public GameplayView() {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        
        JPanel header = new JPanel(new BorderLayout());
        header.add(turn, BorderLayout.WEST);
        JPanel scorePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        scorePanel.add(scores[0]);
        scorePanel.add(scores[1]);
        header.add(scorePanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        
        for (int pit = 0; pit < pits.length; pit++) {
            final int index = pit;
            int endSide = 0;
            if (pit == 0) {
                endSide = -1;
            } else if (pit == 6) {
                endSide = 1;
            }

            pits[pit] = new PitButton(endSide);
            pits[pit].setEnabled(false);
            pits[pit].addActionListener(event -> selectPit(index));
        }

        JPanel rows = new JPanel(new GridLayout(2, 5, 6, 6));
        for (int pit = 1; pit <= 5; pit++) {
            rows.add(pits[pit]);
        }
        for (int pit = 11; pit >= 7; pit--) {
            rows.add(pits[pit]);
        }

        JPanel board = new JPanel(new BorderLayout(6, 0));
        board.add(pits[0], BorderLayout.WEST);
        board.add(rows, BorderLayout.CENTER);
        board.add(pits[6], BorderLayout.EAST);

        JPanel table = new JPanel(new BorderLayout(0, 6));
        table.add(upperRow, BorderLayout.NORTH);
        table.add(board, BorderLayout.CENTER);
        table.add(lowerRow, BorderLayout.SOUTH);
        add(table, BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout(0, 6));
        controls.add(prompt, BorderLayout.NORTH);
        JPanel directions = new JPanel();
        directions.add(counterclockwiseButton);
        directions.add(clockwiseButton);
        controls.add(directions, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);

        updateSelection();
    }

    public void showBoard(int[] small, int[] large, boolean[] selectable,
                          int currentPlayer, boolean refilled) {
        selectedPit = -1;
        turn.setText("Turn of player: " + currentPlayer);
        styleRow(upperRow, currentPlayer == 1);
        styleRow(lowerRow, currentPlayer == 2);

        for (int pit = 0; pit < pits.length; pit++) {
            String name;
            if (pit == 0) {
                name = "Left End Pit";
            } else if (pit == 6) {
                name = "Right End Pit";
            } else if (pit <= 5) {
                name = "Square Pit " + pit + ", Player 1";
            } else {
                name = "Square Pit " + (12 - pit) + ", Player 2";
            }

            pits[pit].showPieces(name, small[pit], large[pit], selectable[pit]);
        }

        updateSelection();
        prompt.setText(refilled
            ? "Row refilled, pick a Square Pit"
            : MOVE_PROMPT);
    }

    public void showScores(int firstScore, int secondScore) {
        scores[0].setText("Player 1: " + firstScore + " pts");
        scores[1].setText("Player 2: " + secondScore + " pts");
    }

    public int getSelectedPit() {
        return selectedPit;
    }

    public void onDirection(boolean clockwise, ActionListener listener) {
        JButton button = clockwise ? clockwiseButton : counterclockwiseButton;
        button.addActionListener(listener);
    }

    private void styleRow(JLabel row, boolean active) {
        row.setFont(row.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN));
    }

    private void selectPit(int pit) {
        selectedPit = pit;
        updateSelection();

        int displayNumber = pit <= 5 ? pit : 12 - pit;
        prompt.setText("Picked Square Pit " + displayNumber + ". Pick a sowing direction.");
    }

    private void updateSelection() {
        boolean hasSelection = selectedPit >= 0;
        clockwiseButton.setEnabled(hasSelection);
        counterclockwiseButton.setEnabled(hasSelection);

        for (int pit = 0; pit < pits.length; pit++) {
            pits[pit].showSelection(pit == selectedPit);
        }
    }
}
