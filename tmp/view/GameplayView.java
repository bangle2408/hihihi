package view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public final class GameplayView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color INK = new Color(44, 58, 45);
    private static final Color PAPER = new Color(249, 244, 231);
    private static final Color BOARD_WOOD = new Color(123, 81, 54);
    private static final Color SMALL_PIECE = new Color(108, 126, 101);
    private static final Color LARGE_PIECE = new Color(155, 102, 39);
    private static final String MOVE_PROMPT = "Chọn một ô dân ở hàng của bạn, rồi chọn chiều rải.";

    private final PitButton[] pits = new PitButton[12];
    private final JLabel turn = new JLabel();
    private final JLabel[] scores = {new JLabel(), new JLabel()};
    private final int[] shownScores = new int[2];
    private final JLabel upperRow = new JLabel("Người chơi 1", SwingConstants.CENTER);
    private final JLabel lowerRow = new JLabel("Người chơi 2", SwingConstants.CENTER);
    private final JLabel prompt = new JLabel(MOVE_PROMPT, SwingConstants.CENTER);
    private final JButton clockwiseButton = new JButton("↻  Thuận chiều");
    private final JButton counterclockwiseButton = new JButton("↺  Ngược chiều");
    private int selectedPit = -1;
    private int handPit;
    private int inHand;
    private transient Motion motion;
    private Timer animationTimer;

    public GameplayView() {
        super(new BorderLayout(0, 12));
        setBackground(PAPER);
        setBorder(BorderFactory.createEmptyBorder(24, 20, 22, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        turn.setFont(turn.getFont().deriveFont(Font.BOLD, 24f));
        turn.setForeground(INK);
        JPanel scorePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 5));
        scorePanel.setOpaque(false);
        for (JLabel score : scores) {
            score.setFont(score.getFont().deriveFont(14f));
            score.setForeground(INK);
            scorePanel.add(score);
        }
        header.add(turn, BorderLayout.WEST);
        header.add(scorePanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        for (int pit = 0; pit < pits.length; pit++) {
            final int index = pit;
            pits[pit] = new PitButton(pit == 0 ? -1 : pit == 6 ? 1 : 0);
            pits[pit].addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    selectPit(index);
                }
            });
        }
        JPanel board = new JPanel(new BorderLayout(8, 0));
        board.setBackground(BOARD_WOOD);
        board.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        board.add(pits[0], BorderLayout.WEST);
        board.add(pits[6], BorderLayout.EAST);

        JPanel rows = new JPanel(new GridLayout(2, 5, 8, 8));
        rows.setOpaque(false);
        for (int pit = 1; pit <= 5; pit++) {
            rows.add(pits[pit]);
        }
        // The lower row runs right to left in the board's clockwise order.
        for (int pit = 11; pit >= 7; pit--) {
            rows.add(pits[pit]);
        }
        board.add(rows, BorderLayout.CENTER);
        board.setMinimumSize(board.getPreferredSize());

        JPanel table = new JPanel(new BorderLayout(0, 6));
        table.setOpaque(false);
        table.add(upperRow, BorderLayout.NORTH);
        table.add(board, BorderLayout.CENTER);
        table.add(lowerRow, BorderLayout.SOUTH);
        JPanel tableSpace = new JPanel(new GridBagLayout());
        tableSpace.setOpaque(false);
        tableSpace.add(table);
        add(tableSpace, BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout(0, 5));
        controls.setOpaque(false);
        controls.add(prompt, BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.add(counterclockwiseButton);
        buttons.add(clockwiseButton);
        controls.add(buttons, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);
        updateSelection();
    }

    public void showBoard(int[] small, int[] large, boolean[] selectable, int currentPlayer, boolean refilled) {
        selectedPit = -1;
        turn.setText("Lượt người chơi " + currentPlayer);
        styleRow(upperRow, currentPlayer == 1);
        styleRow(lowerRow, currentPlayer == 2);
        for (int pit = 0; pit < pits.length; pit++) {
            String name;
            if (pit == 0 || pit == 6) {
                name = pit == 0 ? "Ô quan bên trái" : "Ô quan bên phải";
            } else {
                name = pit <= 5 ? "Ô dân " + pit + ", người chơi 1" : "Ô dân " + (12 - pit) + ", người chơi 2";
            }
            pits[pit].showPieces(name, small[pit], large[pit], selectable[pit]);
        }
        updateSelection();
        prompt.setText(refilled ? "Mỗi ô trong hàng của bạn đã được bổ sung một quân dân. Hãy chọn ô."
            : MOVE_PROMPT);
    }

    public void showScores(int firstScore, int secondScore) {
        showScore(1, firstScore);
        showScore(2, secondScore);
    }

    public int getSelectedPit() {
        return selectedPit;
    }

    public void onDirection(boolean clockwise, ActionListener listener) {
        JButton button = clockwise ? clockwiseButton : counterclockwiseButton;
        button.addActionListener(listener);
    }

    public void beginAnimation() {
        selectedPit = -1;
        inHand = 0;
        for (PitButton pit : pits) {
            pit.setEnabled(false);
        }
        updateSelection();
    }

    public void animatePickup(int pit, int small, Runnable next) {
        PitButton source = pits[pit];
        source.showCounts(0, 0);
        highlight(pit, -1);
        prompt.setText("Bốc " + small + " quân dân.");
        animate(new Motion(source, source, -13, -38, small, 0), 180, 0, new Runnable() {
            @Override
            public void run() {
                handPit = pit;
                inHand = small;
                showHand();
            }
        }, next);
    }

    public void animateDrop(int pit, int duration, Runnable next) {
        PitButton destination = pits[pit];
        highlight(pit, -1);
        animate(new Motion(pits[handPit], destination, -38, -13, 1, 0), duration, 0, new Runnable() {
            @Override
            public void run() {
                destination.showCounts(destination.small + 1, destination.large);
                handPit = pit;
                inHand--;
                showHand();
            }
        }, next);
    }

    public void animateCollection(int pit, int skippedPit, int player, int small, int large, int score, Runnable next) {
        PitButton source = pits[pit];
        highlight(pit, skippedPit);
        source.showCounts(0, 0);
        int points = score - shownScores[player - 1];
        String action = skippedPit >= 0 ? "Ăn quân" : "Thu quân cuối ván";
        prompt.setText(action + " về người chơi " + player + "…");
        animate(new Motion(source, scores[player - 1], -12, 0, small, large), 330, 140, new Runnable() {
            @Override
            public void run() {
                showScore(player, score);
                prompt.setText(action + " · Người chơi " + player + " +" + points + " điểm");
            }
        }, next);
    }

    public void stopAnimation() {
        if (animationTimer != null) {
            animationTimer.stop();
            animationTimer = null;
        }
        motion = null;
        repaint();
    }

    private void showHand() {
        prompt.setText("Còn " + inHand + " quân trên tay.");
    }

    private void showScore(int player, int points) {
        shownScores[player - 1] = points;
        scores[player - 1].setText("Người " + player + ": " + points + " điểm");
    }

    private void animate(Motion piece, int duration, int hold, Runnable landed, Runnable next) {
        motion = piece;
        long start = System.nanoTime();
        animationTimer = new Timer(16, new ActionListener() {
            private boolean arrived;

            @Override
            public void actionPerformed(ActionEvent event) {
                Timer timer = (Timer) event.getSource();
                if (timer != animationTimer) {
                    return;
                }
                long elapsed = (System.nanoTime() - start) / 1_000_000;
                if (!arrived && elapsed >= duration) {
                    arrived = true;
                    motion = null;
                    landed.run();
                } else if (!arrived) {
                    piece.progress = elapsed / (double) duration;
                }
                repaint();
                if (elapsed >= duration + hold) {
                    timer.stop();
                    animationTimer = null;
                    next.run();
                }
            }
        });
        repaint();
        animationTimer.start();
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        if (motion == null) {
            return;
        }

        Point from = centerOf(motion.from, motion.fromY);
        Point to = centerOf(motion.to, motion.toY);
        double t = motion.progress;
        int x = (int) Math.round(from.x + (to.x - from.x) * t);
        int y = (int) Math.round(from.y + (to.y - from.y) * t - 14 * Math.sin(Math.PI * t));

        Graphics2D drawing = (Graphics2D) graphics.create();
        drawing.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int visible = Math.min(motion.small, 5);
        for (int i = 0; i < visible; i++) {
            drawMovingPiece(drawing, x + (i * 8 - (visible - 1) * 4), y + (i % 2) * 5, 10, SMALL_PIECE);
        }
        if (motion.large > 0) {
            drawMovingPiece(drawing, x, y - (visible == 0 ? 0 : 8), 16, LARGE_PIECE);
        }
        drawing.dispose();
    }

    private Point centerOf(JComponent component, int offsetY) {
        return SwingUtilities.convertPoint(component, component.getWidth() / 2,
            component.getHeight() / 2 + offsetY, this);
    }

    private void drawMovingPiece(Graphics2D drawing, int x, int y, int size, Color color) {
        drawing.setColor(color);
        drawing.fillOval(x - size / 2, y - size / 2, size, size);
        drawing.setColor(Color.WHITE);
        drawing.drawOval(x - size / 2, y - size / 2, size, size);
    }

    private void highlight(int first, int second) {
        for (int pit = 0; pit < pits.length; pit++) {
            pits[pit].showSelection(pit == first || pit == second);
        }
    }

    private void styleRow(JLabel row, boolean active) {
        row.setFont(row.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN, 14f));
        row.setForeground(active ? INK : new Color(95, 87, 75));
    }

    private void selectPit(int pit) {
        selectedPit = pit;
        updateSelection();
        prompt.setText("Đã chọn ô dân " + (pit <= 5 ? pit : 12 - pit) + ". Hãy chọn chiều rải.");
    }

    private void updateSelection() {
        clockwiseButton.setEnabled(selectedPit >= 0);
        counterclockwiseButton.setEnabled(selectedPit >= 0);
        highlight(selectedPit, -1);
    }

    private static final class Motion {
        private final JComponent from;
        private final JComponent to;
        private final int fromY;
        private final int toY;
        private final int small;
        private final int large;
        private double progress;

        Motion(JComponent from, JComponent to, int fromY, int toY, int small, int large) {
            this.from = from;
            this.to = to;
            this.fromY = fromY;
            this.toY = toY;
            this.small = small;
            this.large = large;
        }
    }

    private static final class PitButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final int endSide;
        private String name;
        private int small;
        private int large;
        private boolean highlighted;

        PitButton(int endSide) {
            this.endSide = endSide;
            setPreferredSize(new Dimension(88, 88));
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
        }

        void showPieces(String name, int small, int large, boolean selectable) {
            this.name = name;
            showCounts(small, large);
            setEnabled(selectable);
        }

        void showCounts(int small, int large) {
            this.small = small;
            this.large = large;
            String summary = name + ": " + small + " dân" + (endSide == 0 ? "" : ", " + large + " quan");
            setToolTipText(summary);
            getAccessibleContext().setAccessibleName(summary);
            repaint();
        }

        void showSelection(boolean selected) {
            highlighted = selected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D drawing = (Graphics2D) graphics.create();
            drawing.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            Shape shape;
            if (endSide == 0) {
                shape = new RoundRectangle2D.Double(3, 3, width - 6, height - 6, 13, 13);
            } else if (endSide < 0) {
                shape = new Arc2D.Double(3, 3, 2 * (width - 6), height - 6, 90, 180, Arc2D.PIE);
            } else {
                shape = new Arc2D.Double(9 - width, 3, 2 * (width - 6), height - 6, -90, 180, Arc2D.PIE);
            }
            drawing.setColor(highlighted ? new Color(249, 225, 155)
                : isEnabled() ? new Color(252, 239, 201) : new Color(232, 213, 178));
            drawing.fill(shape);
            drawing.setStroke(new BasicStroke(highlighted || hasFocus() ? 2.5f : 1f));
            drawing.setColor(highlighted || hasFocus() ? INK : new Color(104, 69, 49));
            drawing.draw(shape);

            int middle = height / 2;
            int visible = Math.min(small, 12);
            drawing.setColor(SMALL_PIECE);
            for (int i = 0; i < visible; i++) {
                int row = i / 6;
                int inRow = Math.min(6, visible - row * 6);
                int x = width / 2 - (inRow * 10 - 3) / 2 + (i % 6) * 10;
                drawing.fillOval(x, middle - 17 + row * 10, 7, 7);
            }
            if (large > 0) {
                drawing.setColor(LARGE_PIECE);
                drawing.fillOval(width / 2 - 7, middle - 38, 14, 14);
            }
            drawing.setColor(INK);
            drawing.setFont(getFont().deriveFont(Font.BOLD, 14f));
            drawCentered(drawing, small + " dân", width, middle + 20);
            if (endSide != 0) {
                drawing.setFont(getFont().deriveFont(12f));
                drawCentered(drawing, large + " quan", width, middle + 39);
            }
            drawing.dispose();
        }

        private void drawCentered(Graphics2D drawing, String text, int width, int baseline) {
            drawing.drawString(text, (width - drawing.getFontMetrics().stringWidth(text)) / 2, baseline);
        }
    }
}
