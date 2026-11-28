import java.awt.Color;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Scrollable conversation view that holds all message bubbles. */
public class ChatPanel extends JPanel implements Scrollable {
    private static final long serialVersionUID = 1L;

    private final BoxLayout layout;
    private final List<MessageRow> messages = new ArrayList<>();
    private TypingRow typing;
    private final Timer animator;
    private JScrollPane scrollPane;

    public ChatPanel() {
        layout = new BoxLayout(this, BoxLayout.Y_AXIS);
        setLayout(layout);
        setBackground(Theme.BACKGROUND);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 10, 0));

        animator = new Timer(60, e -> {
            if (typing != null) typing.repaint();
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layout.invalidateLayout(ChatPanel.this);
                revalidate();
            }
        });
    }

    public void setScrollPane(JScrollPane sp) {
        this.scrollPane = sp;
    }

    public void addUserMessage(String text) {
        add(new MessageRow(text, true, null, null));
    }

    public void addBotMessage(String text, String detail, Color detailColor) {
        add(new MessageRow(text, false, detail, detailColor));
    }

    private void add(MessageRow row) {
        messages.add(row);
        super.add(row);
        revalidate();
        repaint();
        scrollToBottom();
    }

    public void showTyping() {
        if (typing != null) return;
        typing = new TypingRow();
        super.add(typing);
        animator.start();
        revalidate();
        scrollToBottom();
    }

    public void hideTyping() {
        if (typing == null) return;
        animator.stop();
        remove(typing);
        typing = null;
        revalidate();
        repaint();
    }

    public void clear() {
        hideTyping();
        messages.clear();
        removeAll();
        revalidate();
        repaint();
    }

    public List<MessageRow> getMessages() {
        return messages;
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> SwingUtilities.invokeLater(() -> {
            if (scrollPane == null) return;
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        }));
    }

    // ------------------------------------------------------------ Scrollable

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 28; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(60, r.height - 40); }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}
