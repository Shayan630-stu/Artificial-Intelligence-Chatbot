import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Main window of the Horizon Assistant chatbot. */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final ChatBot bot;

    private final ChatPanel chat = new ChatPanel();
    private final JPanel chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private final JPanel feedbackBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
    private final JLabel feedbackLabel = new JLabel("Was this answer helpful?");
    private final JTextField input = new JTextField();
    private final FlatButton send = new FlatButton("Send", Theme.PRIMARY);
    private final JLabel status = new JLabel();

    private final JTabbedPane sidebar = new JTabbedPane();
    private final TopicsPanel topics;
    private final KnowledgePanel knowledge;
    private final InsightsPanel insights;

    private String lastQuestion = null;
    private String lastAnswer = null;
    private Timer feedbackTimer;

    public MainFrame(ChatBot bot) {
        super("Horizon Assistant - AI Chatbot");
        this.bot = bot;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 800);
        setMinimumSize(new Dimension(1050, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout());

        topics = new TopicsPanel(bot, this::sendFromUi);
        knowledge = new KnowledgePanel(bot, this::onKnowledgeChanged);
        insights = new InsightsPanel(bot);

        setJMenuBar(buildMenuBar());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildChatArea(), BorderLayout.CENTER);
        add(buildSidebar(), BorderLayout.EAST);

        updateStatus();
        showWelcome();
        SwingUtilities.invokeLater(() -> input.requestFocusInWindow());
    }

    // ------------------------------------------------------------ Building

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem export = new JMenuItem("Export Chat...");
        export.setAccelerator(KeyStroke.getKeyStroke("control E"));
        JMenuItem clear = new JMenuItem("New Chat");
        clear.setAccelerator(KeyStroke.getKeyStroke("control N"));
        JMenuItem reload = new JMenuItem("Reload Knowledge Base");
        JMenuItem exit = new JMenuItem("Exit");
        export.addActionListener(e -> exportChat());
        clear.addActionListener(e -> newChat());
        reload.addActionListener(e -> reloadKnowledge());
        exit.addActionListener(e -> System.exit(0));
        file.add(export);
        file.add(clear);
        file.addSeparator();
        file.add(reload);
        file.addSeparator();
        file.add(exit);

        JMenu help = new JMenu("Help");
        JMenuItem how = new JMenuItem("How it works");
        how.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "1. Rule engine: greetings, time, date, maths and small talk.\n"
                        + "2. NLP: normalise > spell-check > synonyms > stop-words > stemming.\n"
                        + "3. Machine learning: TF-IDF vectors + cosine similarity against the trained FAQ questions.\n"
                        + "4. Learning: add new answers in the Knowledge Base tab; the model retrains instantly.\n\n"
                        + "Training data file: data/faq.txt",
                "How it works", JOptionPane.INFORMATION_MESSAGE));
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Horizon Assistant\nAI chatbot in Java (Swing)\nNLP + TF-IDF machine learning + rule-based answers",
                "About", JOptionPane.INFORMATION_MESSAGE));
        help.add(how);
        help.add(about);
        bar.add(file);
        bar.add(help);
        return bar;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(Theme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JPanel avatar = new JPanel() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setColor(Theme.PRIMARY);
                g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g.setColor(Color.WHITE);
                g.setFont(Theme.TITLE);
                String s = "AI";
                int w = g.getFontMetrics().stringWidth(s);
                g.drawString(s, (getWidth() - w) / 2, getHeight() / 2 + 7);
                g.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(46, 46));
        header.add(avatar, BorderLayout.WEST);

        JLabel title = new JLabel("Horizon Assistant");
        title.setFont(Theme.TITLE);
        title.setForeground(Color.WHITE);
        status.setFont(Theme.SMALL);
        status.setForeground(new Color(0xB9C7F0));
        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(title);
        text.add(status);
        header.add(text, BorderLayout.CENTER);

        FlatButton newChat = new FlatButton("New Chat", Theme.PRIMARY);
        newChat.setPreferredSize(new Dimension(110, 34));
        newChat.addActionListener(e -> newChat());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        right.setOpaque(false);
        right.add(newChat);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildChatArea() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(Theme.BACKGROUND);

        JScrollPane scroll = new JScrollPane(chat);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        chat.setScrollPane(scroll);
        area.add(scroll, BorderLayout.CENTER);

        // bottom: suggestions, feedback, input
        JPanel bottom = new JPanel();
        bottom.setLayout(new javax.swing.BoxLayout(bottom, javax.swing.BoxLayout.Y_AXIS));
        bottom.setBackground(Theme.BACKGROUND);

        chipsPanel.setOpaque(false);
        chipsPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        chipsPanel.setAlignmentX(0f);
        bottom.add(chipsPanel);

        feedbackBar.setOpaque(false);
        feedbackLabel.setFont(Theme.SMALL);
        feedbackLabel.setForeground(Theme.TEXT_MUTED);
        FlatButton yes = new FlatButton("Helpful", Theme.SUCCESS);
        FlatButton no = new FlatButton("Not helpful", Theme.DANGER);
        yes.setPreferredSize(new Dimension(90, 26));
        no.setPreferredSize(new Dimension(100, 26));
        yes.setFont(Theme.SMALL);
        no.setFont(Theme.SMALL);
        yes.addActionListener(e -> giveFeedback(true));
        no.addActionListener(e -> giveFeedback(false));
        feedbackBar.add(feedbackLabel);
        feedbackBar.add(yes);
        feedbackBar.add(no);
        feedbackBar.setVisible(false);
        feedbackBar.setAlignmentX(0f);
        bottom.add(feedbackBar);

        JPanel inputBar = new JPanel(new BorderLayout(10, 0));
        inputBar.setBackground(Color.WHITE);
        inputBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        input.setFont(Theme.CHAT);
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        input.putClientProperty("JTextField.placeholderText", "Type your question here...");
        input.addActionListener(e -> sendFromUi(input.getText()));
        send.setPreferredSize(new Dimension(100, 40));
        send.addActionListener(e -> sendFromUi(input.getText()));
        inputBar.add(input, BorderLayout.CENTER);
        inputBar.add(send, BorderLayout.EAST);
        inputBar.setAlignmentX(0f);
        bottom.add(inputBar);

        area.add(bottom, BorderLayout.SOUTH);
        return area;
    }

    private JPanel buildSidebar() {
        sidebar.setFont(Theme.BOLD);
        sidebar.addTab(" Topics ", topics);
        sidebar.addTab(" Knowledge Base ", knowledge);
        sidebar.addTab(" Insights ", insights);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.BACKGROUND);
        wrap.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));
        wrap.setPreferredSize(new Dimension(420, 0));
        wrap.add(sidebar, BorderLayout.CENTER);
        return wrap;
    }

    // ------------------------------------------------------------- Behaviour

    private void showWelcome() {
        chat.addBotMessage("Hello! I'm the Horizon Assistant.\n\nAsk me about admissions, fees, scholarships, programs, "
                + "hostel, library, transport and more. I can also tell the time, solve simple maths and learn new "
                + "answers from you.", "Assistant", null);
        showChips(bot.randomTopics(3));
    }

    private void showChips(List<String> questions) {
        chipsPanel.removeAll();
        for (String q : questions) {
            Chip chip = new Chip(q);
            chip.addActionListener(e -> sendFromUi(q));
            chipsPanel.add(chip);
        }
        chipsPanel.revalidate();
        chipsPanel.repaint();
    }

    /** Called from the input box, the chips and the Topics tree. */
    private void sendFromUi(String raw) {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty() || !send.isEnabled()) return;
        input.setText("");
        feedbackBar.setVisible(false);
        chat.addUserMessage(text);
        chat.showTyping();
        setInputEnabled(false);

        BotReply reply = bot.respond(text);
        int delay = 450 + Math.min(900, reply.text.length() * 4);
        Timer t = new Timer(delay, e -> showReply(text, reply));
        t.setRepeats(false);
        t.start();
    }

    private void showReply(String question, BotReply reply) {
        chat.hideTyping();
        String detail;
        Color color;
        switch (reply.source) {
            case FAQ:
                detail = String.format("FAQ match %.0f%%", reply.confidence * 100);
                color = Theme.SUCCESS;
                break;
            case UNSURE:
                detail = String.format("Low confidence %.0f%%", reply.confidence * 100);
                color = Theme.WARNING;
                break;
            case FALLBACK:
                detail = "No match";
                color = Theme.DANGER;
                break;
            default:
                detail = "Instant answer";
                color = Theme.NEUTRAL;
                break;
        }
        chat.addBotMessage(reply.text, detail, color);
        insights.showAnalysis(question, reply);

        List<String> chips = new ArrayList<>(reply.suggestions);
        if (chips.isEmpty()) chips = bot.randomTopics(3);
        showChips(chips);

        lastQuestion = question;
        lastAnswer = reply.text;
        boolean askFeedback = reply.source == BotReply.Source.FAQ || reply.source == BotReply.Source.UNSURE
                || reply.source == BotReply.Source.FALLBACK;
        feedbackLabel.setText("Was this answer helpful?");
        feedbackBar.setVisible(askFeedback);

        setInputEnabled(true);
        input.requestFocusInWindow();
    }

    private void setInputEnabled(boolean enabled) {
        input.setEnabled(enabled);
        send.setEnabled(enabled);
    }

    private void giveFeedback(boolean helpful) {
        if (lastQuestion == null) return;
        bot.recordFeedback(helpful, lastQuestion, lastAnswer);
        insights.updateStats();
        if (helpful) {
            feedbackLabel.setText("Thanks for your feedback!");
            hideFeedbackSoon();
        } else {
            feedbackBar.setVisible(false);
            chat.addBotMessage("Sorry about that. If you know the right answer, you can teach me in the "
                    + "Knowledge Base tab. I have filled in your question for you.", "Assistant", null);
            knowledge.prefill(lastQuestion);
            sidebar.setSelectedComponent(knowledge);
        }
    }

    private void hideFeedbackSoon() {
        if (feedbackTimer != null) feedbackTimer.stop();
        feedbackTimer = new Timer(1800, e -> feedbackBar.setVisible(false));
        feedbackTimer.setRepeats(false);
        feedbackTimer.start();
        // hide only the buttons part: keep it simple, the whole bar disappears after the thank-you
    }

    private void onKnowledgeChanged() {
        topics.refresh();
        updateStatus();
        insights.updateStats();
    }

    private void updateStatus() {
        status.setText(String.format("\u25CF Online   |   %d answers   |   %d training questions   |   %d vocabulary terms",
                bot.getKnowledgeBase().size(), bot.getModel().documentCount(), bot.getModel().vocabularySize()));
    }

    private void newChat() {
        chat.clear();
        lastQuestion = null;
        feedbackBar.setVisible(false);
        showWelcome();
        input.requestFocusInWindow();
    }

    private void reloadKnowledge() {
        try {
            bot.reload();
            knowledge.refresh();
            onKnowledgeChanged();
            JOptionPane.showMessageDialog(this, "Knowledge base reloaded from data/faq.txt and the model was retrained.",
                    "Reloaded", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not read the knowledge base:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportChat() {
        List<MessageRow> rows = chat.getMessages();
        if (rows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The conversation is empty.", "Nothing to export",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("chat_history.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        StringBuilder sb = new StringBuilder("Horizon Assistant - conversation\n\n");
        for (MessageRow r : rows) {
            sb.append(r.isFromUser() ? "You" : "Bot").append(" (").append(r.getCaption()).append("):\n")
                    .append(r.getText()).append("\n\n");
        }
        try {
            Files.write(chooser.getSelectedFile().toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
            JOptionPane.showMessageDialog(this, "Conversation saved.", "Exported", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save the file:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
