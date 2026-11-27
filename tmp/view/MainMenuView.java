package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public final class MainMenuView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color PAPER = new Color(249, 244, 231);
    private static final Color INK = new Color(46, 61, 48);
    private static final String INSTRUCTIONS =
        "BÀN CHƠI\n"
        + "Hai người thay phiên nhau. Mỗi người có một hàng 5 ô dân, mỗi ô bắt đầu với 5 quân dân. "
        + "Mỗi ô quan ở đầu bàn có 1 quân quan. Một quân dân tính 1 điểm, một quân quan tính 5 điểm.\n\n"
        + "RẢI QUÂN\n"
        + "Chọn một ô dân có quân ở hàng mình và chọn chiều rải. Bốc hết quân trong ô đó rồi thả mỗi ô "
        + "một quân theo chiều đã chọn, bắt đầu từ ô kế tiếp. Cả ô quan và hàng đối phương đều nằm trên vòng rải. "
        + "Khi hết quân trên tay, nếu ô kế tiếp là ô dân có quân thì bốc ô đó và rải tiếp cùng chiều. "
        + "Nếu gặp ngay một ô quan có quân, lượt kết thúc.\n\n"
        + "ĂN QUÂN\n"
        + "Nếu ô kế tiếp trống và ô ngay sau đó có quân, ăn hết quân ở ô có quân. "
        + "Từ ô vừa ăn, lặp lại nếu vẫn gặp một ô trống rồi đến một ô có quân. "
        + "Lượt kết thúc khi không còn cặp ô như vậy.\n\n"
        + "BỔ SUNG QUÂN\n"
        + "Nếu đầu lượt cả hàng trống, đặt lại mỗi ô một quân dân từ phần đã ăn. "
        + "Nếu thiếu, mượn quân đối phương và trả khi chốt điểm. Nếu phần đã ăn của cả hai bên không đủ, "
        + "phần còn thiếu được lấy từ hàng đối phương rồi từ quân dân trong ô quan nếu cần.\n\n"
        + "KẾT THÚC\n"
        + "Ván kết thúc khi cả hai ô quan trống hoàn toàn. Mỗi người thu quân còn lại ở hàng mình, "
        + "tính điểm phần đã ăn và thanh toán quân mượn. Ai nhiều điểm hơn thì thắng, bằng điểm thì hòa.";

    private final JComboBox<String> firstPlayer = new JComboBox<>(new String[]{"Người chơi 1", "Người chơi 2"});
    private final JButton start = new JButton("Bắt đầu");
    private final JButton help = new JButton("Hướng dẫn");
    private final JButton exit = new JButton("Thoát");

    public MainMenuView() {
        super(new GridBagLayout());
        setBackground(PAPER);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel title = new JLabel("Ô ĂN QUAN");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 42f));
        title.setForeground(INK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Hai người chơi trên cùng máy");
        subtitle.setFont(subtitle.getFont().deriveFont(15f));
        subtitle.setForeground(INK);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel firstLabel = new JLabel("Người đi trước");
        firstLabel.setLabelFor(firstPlayer);
        JPanel setup = new JPanel();
        setup.setOpaque(false);
        setup.add(firstLabel);
        setup.add(firstPlayer);
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.add(help);
        actions.add(exit);

        start.setAlignmentX(Component.CENTER_ALIGNMENT);
        start.setFont(start.getFont().deriveFont(Font.BOLD, 17f));
        start.setMaximumSize(new Dimension(240, 42));
        start.setBackground(INK);
        start.setForeground(Color.WHITE);
        start.setOpaque(true);

        content.add(title);
        content.add(subtitle);
        content.add(Box.createVerticalStrut(25));
        content.add(setup);
        content.add(Box.createVerticalStrut(12));
        content.add(start);
        content.add(Box.createVerticalStrut(12));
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
        JTextArea text = new JTextArea(INSTRUCTIONS);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        text.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        text.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(text);
        scroll.setPreferredSize(new Dimension(560, 345));
        JOptionPane.showMessageDialog(this, scroll, "Hướng dẫn", JOptionPane.PLAIN_MESSAGE);
    }

    public boolean confirmExit(Component window) {
        return JOptionPane.showConfirmDialog(window, "Bạn có muốn thoát trò chơi?", "Xác nhận thoát",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
