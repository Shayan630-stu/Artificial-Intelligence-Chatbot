import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/** One chat bubble row. The bubble, wrapped text and caption are painted by hand. */
public class MessageRow extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int PAD_X = 16;
    private static final int PAD_Y = 11;
    private static final int OUTER_X = 18;
    private static final int OUTER_Y = 6;
    private static final int RADIUS = 20;

    private final String text;
    private final boolean fromUser;
    private final String caption;
    private final Color captionColor;

    private List<String> lines = new ArrayList<>();
    private int layoutWidth = -1;
    private int bubbleW;
    private int bubbleH;

    public MessageRow(String text, boolean fromUser, String detail, Color detailColor) {
        this.text = text;
        this.fromUser = fromUser;
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        this.caption = (detail == null || detail.isEmpty()) ? time : time + "  \u00B7  " + detail;
        this.captionColor = detailColor == null ? Theme.TEXT_MUTED : detailColor;
        setOpaque(false);
    }

    public String getText()      { return text; }
    public boolean isFromUser()  { return fromUser; }
    public String getCaption()   { return caption; }

    private void layoutFor(int width) {
        if (width == layoutWidth) return;
        layoutWidth = width;
        FontMetrics fm = getFontMetrics(Theme.CHAT);
        int maxBubble = Math.max(220, Math.min(620, (int) (width * 0.72)));
        int maxText = maxBubble - 2 * PAD_X;

        lines = wrap(text, fm, maxText);
        int longest = 0;
        for (String l : lines) longest = Math.max(longest, fm.stringWidth(l));
        bubbleW = Math.max(60, longest + 2 * PAD_X);
        bubbleH = lines.size() * fm.getHeight() + 2 * PAD_Y;
    }

    private static List<String> wrap(String text, FontMetrics fm, int maxWidth) {
        List<String> out = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            if (paragraph.isEmpty()) {
                out.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ")) {
                String candidate = line.length() == 0 ? word : line + " " + word;
                if (fm.stringWidth(candidate) <= maxWidth) {
                    line = new StringBuilder(candidate);
                } else {
                    if (line.length() > 0) out.add(line.toString());
                    line = new StringBuilder();
                    while (fm.stringWidth(word) > maxWidth) {          // break very long words
                        int cut = word.length();
                        while (cut > 1 && fm.stringWidth(word.substring(0, cut)) > maxWidth) cut--;
                        out.add(word.substring(0, cut));
                        word = word.substring(cut);
                    }
                    line.append(word);
                }
            }
            out.add(line.toString());
        }
        return out;
    }

    @Override
    public Dimension getPreferredSize() {
        int w = (getParent() != null && getParent().getWidth() > 0) ? getParent().getWidth() : 640;
        layoutFor(w);
        FontMetrics cap = getFontMetrics(Theme.CAPTION);
        return new Dimension(w, bubbleH + cap.getHeight() + 4 + 2 * OUTER_Y);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        layoutFor(w);
        int x = fromUser ? w - OUTER_X - bubbleW : OUTER_X;
        int y = OUTER_Y;

        // shadow + bubble
        g.setColor(new Color(0, 0, 0, 14));
        g.fillRoundRect(x + 1, y + 2, bubbleW, bubbleH, RADIUS, RADIUS);
        g.setColor(fromUser ? Theme.PRIMARY : Color.WHITE);
        g.fillRoundRect(x, y, bubbleW, bubbleH, RADIUS, RADIUS);
        if (!fromUser) {
            g.setColor(Theme.BORDER);
            g.drawRoundRect(x, y, bubbleW, bubbleH, RADIUS, RADIUS);
        }

        // text
        g.setFont(Theme.CHAT);
        g.setColor(fromUser ? Color.WHITE : Theme.TEXT);
        FontMetrics fm = g.getFontMetrics();
        int ty = y + PAD_Y + fm.getAscent();
        for (String line : lines) {
            g.drawString(line, x + PAD_X, ty);
            ty += fm.getHeight();
        }

        // caption
        g.setFont(Theme.CAPTION);
        g.setColor(captionColor);
        FontMetrics cm = g.getFontMetrics();
        int cy = y + bubbleH + 4 + cm.getAscent();
        int cx = fromUser ? w - OUTER_X - cm.stringWidth(caption) - 4 : OUTER_X + 4;
        g.drawString(caption, cx, cy);
        g.dispose();
    }
}
