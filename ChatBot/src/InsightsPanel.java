import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Shows usage statistics and (for the NLP demonstration) how the last message was processed. */
public class InsightsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final ChatBot bot;
    private final StatCard cMessages = new StatCard("Messages", Theme.PRIMARY);
    private final StatCard cConfidence = new StatCard("Avg. confidence", Theme.SUCCESS);
    private final StatCard cHelpful = new StatCard("Helpful", Theme.SUCCESS);
    private final StatCard cNotHelpful = new StatCard("Not helpful", Theme.DANGER);
    private final PieChart pie = new PieChart();
    private final JTextArea nlp = new JTextArea();

    public InsightsPanel(ChatBot bot) {
        this.bot = bot;
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(2, 2, 8, 8));
        cards.setOpaque(false);
        cards.add(cMessages);
        cards.add(cConfidence);
        cards.add(cHelpful);
        cards.add(cNotHelpful);
        top.add(cards, BorderLayout.NORTH);

        JLabel pieTitle = new JLabel("How questions were answered");
        pieTitle.setFont(Theme.HEADING);
        pieTitle.setForeground(Theme.NAVY);
        JPanel pieBox = new JPanel(new BorderLayout(0, 4));
        pieBox.setOpaque(false);
        pieBox.add(pieTitle, BorderLayout.NORTH);
        pie.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        pie.setPreferredSize(new Dimension(100, 130));
        pieBox.add(pie, BorderLayout.CENTER);
        top.add(pieBox, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JLabel nlpTitle = new JLabel("NLP pipeline - last message");
        nlpTitle.setFont(Theme.HEADING);
        nlpTitle.setForeground(Theme.NAVY);
        nlp.setEditable(false);
        nlp.setFont(Theme.MONO);
        nlp.setLineWrap(true);
        nlp.setWrapStyleWord(true);
        nlp.setMargin(new java.awt.Insets(8, 8, 8, 8));
        nlp.setText("Send a message to see how the bot processes it:\n"
                + "normalise > spell-check > synonyms > stop-words > stemming > TF-IDF match");
        JPanel nlpBox = new JPanel(new BorderLayout(0, 4));
        nlpBox.setOpaque(false);
        nlpBox.add(nlpTitle, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(nlp);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        nlpBox.add(sp, BorderLayout.CENTER);
        add(nlpBox, BorderLayout.CENTER);
        updateStats();
    }

    public void updateStats() {
        ChatBot.Stats s = bot.getStats();
        cMessages.setValue(String.valueOf(s.total), s.total == 1 ? "question asked" : "questions asked");
        cConfidence.setValue(s.confidenceCount == 0 ? "-" : String.format("%.0f%%", s.averageConfidence() * 100), "FAQ matching");
        cHelpful.setValue(String.valueOf(s.helpful), "thumbs up");
        cNotHelpful.setValue(String.valueOf(s.notHelpful), "thumbs down");
        pie.setData(new String[]{"FAQ", "Rule", "Unsure", "No match"},
                new double[]{s.byFaq, s.byRule, s.unsure, s.fallback});
    }

    public void showAnalysis(String input, BotReply reply) {
        updateStats();
        TextProcessor.Analysis a = reply.analysis;
        StringBuilder sb = new StringBuilder();
        sb.append("Input        : ").append(input).append('\n');
        sb.append("Normalised   : ").append(a.normalized).append('\n');
        sb.append("Tokens       : ").append(a.tokens).append('\n');
        if (a.corrections.isEmpty()) {
            sb.append("Spell-check  : no corrections\n");
        } else {
            sb.append("Spell-check  : ");
            a.corrections.forEach((k, v) -> sb.append(k).append(" -> ").append(v).append("  "));
            sb.append('\n');
        }
        sb.append("Synonyms     : ").append(a.afterSynonyms).append('\n');
        sb.append("Features     : ").append(a.stems).append("  (stop-words removed, stemmed)\n\n");

        if (reply.source == BotReply.Source.RULE) {
            sb.append("Decision     : rule-based answer (pattern matched)\n");
        } else {
            sb.append("TF-IDF cosine similarity (x coverage):\n");
            int rank = 1;
            for (TfIdfModel.Match m : reply.matches) {
                int bars = (int) Math.round(Math.min(1.0, m.score) * 10);
                sb.append(String.format(" %d. %.2f [%s%s] %s%n", rank++, m.score, "#".repeat(bars), ".".repeat(10 - bars),
                        m.entry.getMainQuestion()));
            }
            if (reply.matches.isEmpty()) sb.append(" no known words in the message\n");
            sb.append(String.format("%nThresholds   : answer >= %.2f, unsure >= %.2f%n", ChatBot.HIGH, ChatBot.LOW));
            sb.append("Decision     : ").append(reply.source).append('\n');
        }
        nlp.setText(sb.toString());
        nlp.setCaretPosition(0);
    }
}
