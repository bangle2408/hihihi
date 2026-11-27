package view;

import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;

final class PitButton extends JButton {
    private final int endSide;
    private String name;
    private int small;
    private int large;

    PitButton(int endSide) {
        this.endSide = endSide;
        int width = endSide == 0 ? 72 : 92;
        setPreferredSize(new Dimension(width, 72));
        showSelection(false);
    }

    void showPieces(String name, int small, int large, boolean selectable) {
        this.name = name;
        showCounts(small, large);
        setEnabled(selectable);
    }

    void showCounts(int small, int large) {
        this.small = small;
        this.large = large;

        String counts = small + " small";
        if (endSide != 0) {
            counts += ", " + large + " large";
        }

        setText(counts);
        setToolTipText(name + ": " + counts);
    }

    void showSelection(boolean selected) {
        Color borderColor = selected ? Color.BLUE : Color.LIGHT_GRAY;
        setBorder(BorderFactory.createLineBorder(borderColor, 2));
    }
}
