import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/** A rounded, outlined "suggestion chip" button. */
public class Chip extends JButton {
    private static final long serialVersionUID = 1L;

    public Chip(String fullText) {
        super();
        setToolTipText(fullText);
        setFont(Theme.SMALL);
        setForeground(Theme.PRIMARY);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        FontMetrics fm = getFontMetrics(Theme.SMALL);
        String shown = fullText;
        int max = 300;
        if (fm.stringWidth(shown) > max) {
            while (shown.length() > 4 && fm.stringWidth(shown + "...") > max) shown = shown.substring(0, shown.length() - 1);
            shown += "...";
        }
        setText(shown);
        setPreferredSize(new Dimension(fm.stringWidth(shown) + 32, 32));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getModel().isRollover() ? Theme.PRIMARY_LT : Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
        g2.setColor(Theme.PRIMARY);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
        g2.dispose();
        super.paintComponent(g);
    }
}
