import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import javax.swing.JPanel;

/** A small custom-painted donut chart with a legend. */
public class PieChart extends JPanel {
    private static final long serialVersionUID = 1L;

    private String[] labels = new String[0];
    private double[] values = new double[0];

    public PieChart() {
        setBackground(Theme.CARD);
    }

    public void setData(String[] labels, double[] values) {
        this.labels = labels;
        this.values = values;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double total = 0;
        for (double v : values) total += v;
        int w = getWidth();
        int h = getHeight();
        g.setFont(Theme.SMALL);
        FontMetrics fm = g.getFontMetrics();

        if (total <= 0) {
            g.setColor(Theme.TEXT_MUTED);
            String msg = "No messages yet";
            g.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g.dispose();
            return;
        }

        int size = Math.min(h - 16, w / 2 - 10);
        int x = 10;
        int y = (h - size) / 2;
        double start = 90;
        for (int i = 0; i < values.length; i++) {
            double extent = -values[i] / total * 360.0;
            g.setColor(Theme.PALETTE[i % Theme.PALETTE.length]);
            g.fill(new Arc2D.Double(x, y, size, size, start, extent, Arc2D.PIE));
            start += extent;
        }
        int hole = (int) (size * 0.58);
        g.setColor(Theme.CARD);
        g.fill(new Ellipse2D.Double(x + (size - hole) / 2.0, y + (size - hole) / 2.0, hole, hole));
        g.setColor(Theme.TEXT);
        g.setFont(Theme.BIG);
        String center = String.valueOf((int) total);
        g.drawString(center, x + (size - g.getFontMetrics().stringWidth(center)) / 2, y + size / 2 + 7);

        g.setFont(Theme.SMALL);
        int lx = x + size + 18;
        int ly = y + 20;
        for (int i = 0; i < values.length; i++) {
            g.setColor(Theme.PALETTE[i % Theme.PALETTE.length]);
            g.fillRoundRect(lx, ly - 10, 10, 10, 3, 3);
            g.setColor(Theme.TEXT);
            g.drawString(labels[i] + "  " + (int) values[i], lx + 16, ly);
            ly += 22;
        }
        g.dispose();
    }
}
