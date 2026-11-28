import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

/** Browse everything the bot knows, grouped by category. Double-click a question to ask it. */
public class TopicsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final ChatBot bot;
    private final JTree tree = new JTree();

    public TopicsPanel(ChatBot bot, Consumer<String> onAsk) {
        this.bot = bot;
        setLayout(new BorderLayout(0, 8));
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel hint = new JLabel("Double-click a question to ask the bot.");
        hint.setFont(Theme.SMALL);
        hint.setForeground(Theme.TEXT_MUTED);
        add(hint, BorderLayout.NORTH);

        tree.setFont(Theme.NORMAL);
        tree.setRowHeight(26);
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        tree.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2) return;
                TreePath path = tree.getPathForLocation(e.getX(), e.getY());
                if (path == null) return;
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
                if (node.isLeaf() && node.getUserObject() instanceof String) {
                    onAsk.accept((String) node.getUserObject());
                }
            }
        });
        JScrollPane scroll = new JScrollPane(tree);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Topics");
        for (String cat : bot.getKnowledgeBase().getCategories()) {
            DefaultMutableTreeNode catNode = new DefaultMutableTreeNode(cat);
            for (FaqEntry e : bot.getKnowledgeBase().getEntries()) {
                if (e.getCategory().equals(cat)) catNode.add(new DefaultMutableTreeNode(e.getMainQuestion()));
            }
            root.add(catNode);
        }
        tree.setModel(new DefaultTreeModel(root));
        for (int i = 0; i < tree.getRowCount(); i++) tree.expandRow(i);
    }
}
