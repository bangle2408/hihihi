package app;

import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import controller.GameController;

public final class OAnQuanApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JFrame window = new JFrame("Ô ăn quan");
                window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
                GameController controller = new GameController(window);
                window.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent event) {
                        controller.requestExit();
                    }
                });
                window.setMinimumSize(new Dimension(750, 480));
                window.pack();
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            }
        });
    }
}
