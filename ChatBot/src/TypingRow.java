import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** The animated "bot is typing..." bubble. */
public class TypingRow extends JPanel {
    private static final long serialVersionUID = 1L;
    private long start = System.currentTimeMillis();

    public TypingRow() {
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(200, 50);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, 50);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int x = 18;
        int y = 6;
        int w = 74;
        int h = 34;
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 20, 20);
        g.setColor(Theme.BORDER);
        g.drawRoundRect(x, y, w, h, 20, 20);

        double t = (System.currentTimeMillis() - start) / 280.0;
        for (int i = 0; i < 3; i++) {
            double phase = Math.sin(t - i * 0.9);
            int offset = (int) Math.round(-3 * Math.max(0, phase));
            int alpha = 110 + (int) (120 * Math.max(0, phase));
            g.setColor(new Color(Theme.NEUTRAL.getRed(), Theme.NEUTRAL.getGreen(), Theme.NEUTRAL.getBlue(), Math.min(255, alpha)));
            g.fillOval(x + 18 + i * 14, y + h / 2 - 4 + offset, 8, 8);
        }
        g.dispose();
    }
}
