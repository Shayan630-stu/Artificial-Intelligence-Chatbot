import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Small dashboard card: title, big value, subtitle. */
public class StatCard extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JLabel valueLabel = new JLabel("-");
    private final JLabel subLabel = new JLabel(" ");

    public StatCard(String title, Color accent) {
        setLayout(new BorderLayout(0, 1));
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10))));
        JLabel t = new JLabel(title.toUpperCase());
        t.setFont(Theme.CAPTION);
        t.setForeground(Theme.TEXT_MUTED);
        valueLabel.setFont(Theme.BIG);
        valueLabel.setForeground(accent);
        subLabel.setFont(Theme.CAPTION);
        subLabel.setForeground(Theme.TEXT_MUTED);
        add(t, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subLabel, BorderLayout.SOUTH);
    }

    public void setValue(String value, String subtitle) {
        valueLabel.setText(value);
        subLabel.setText(subtitle == null || subtitle.isEmpty() ? " " : subtitle);
    }
}
