import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * ChatBot - combines the rule engine and the TF-IDF model.
 *
 * Decision flow:
 *   1. rule-based answers (greetings, time, maths ...)
 *   2. TF-IDF similarity with the trained FAQ questions
 *        score >= HIGH        -> confident answer
 *        LOW <= score < HIGH  -> answer with a "not sure" note and suggestions
 *        score <  LOW         -> fallback message with topic suggestions
 */
public class ChatBot {

    /** Usage statistics shown in the Insights tab. */
    public static class Stats {
        public int total, byRule, byFaq, unsure, fallback, helpful, notHelpful;
        public double confidenceSum;
        public int confidenceCount;

        public double averageConfidence() {
            return confidenceCount == 0 ? 0 : confidenceSum / confidenceCount;
        }
    }

    public static final double HIGH = 0.40;
    public static final double LOW = 0.20;

    private final KnowledgeBase kb;
    private final TextProcessor processor = new TextProcessor();
    private final RuleEngine rules = new RuleEngine();
    private final Stats stats = new Stats();
    private final File feedbackFile;
    private final Random rnd = new Random();
    private TfIdfModel model;

    public ChatBot(File faqFile, File feedbackFile) throws IOException {
        this.kb = new KnowledgeBase(faqFile);
        this.feedbackFile = feedbackFile;
        kb.load();
        train();
    }

    public KnowledgeBase getKnowledgeBase() { return kb; }
    public Stats getStats()                 { return stats; }
    public TfIdfModel getModel()            { return model; }
    public TextProcessor getProcessor()     { return processor; }

    /** (Re)train the model from the current knowledge base. */
    public final void train() {
        Set<String> vocab = new HashSet<>(TextProcessor.synonymWords());
        for (FaqEntry e : kb.getEntries()) {
            for (String q : e.getQuestions()) vocab.addAll(TextProcessor.words(q));
        }
        processor.setVocabulary(vocab);
        model = new TfIdfModel(kb.getEntries(), processor);
    }

    /** Teach the bot a new question/answer pair and retrain. */
    public void teach(String category, List<String> questions, String answer) throws IOException {
        kb.add(new FaqEntry(category.isEmpty() ? "General" : category, questions, answer));
        kb.save();
        train();
    }

    public void forget(FaqEntry entry) throws IOException {
        kb.remove(entry);
        kb.save();
        train();
    }

    public void reload() throws IOException {
        kb.load();
        train();
    }

    // -------------------------------------------------------------- Answering

    public BotReply respond(String input) {
        stats.total++;
        TextProcessor.Analysis an = processor.analyze(input);

        String ruleAnswer = rules.tryRespond(input, an);
        if (ruleAnswer != null) {
            stats.byRule++;
            BotReply r = new BotReply(ruleAnswer, BotReply.Source.RULE, 1.0, null);
            r.analysis = an;
            return r;
        }

        List<TfIdfModel.Match> matches = model.query(an.stems, 3);
        BotReply reply;

        if (matches.isEmpty() || matches.get(0).score < LOW) {
            stats.fallback++;
            reply = new BotReply("I'm sorry, I couldn't find an answer to that. Please try rephrasing your question, "
                    + "or choose one of these topics:", BotReply.Source.FALLBACK,
                    matches.isEmpty() ? 0 : matches.get(0).score, null);
            reply.suggestions.addAll(randomTopics(3));
        } else {
            TfIdfModel.Match best = matches.get(0);
            stats.confidenceSum += best.score;
            stats.confidenceCount++;
            if (best.score >= HIGH) {
                stats.byFaq++;
                reply = new BotReply(best.entry.getAnswer(), BotReply.Source.FAQ, best.score, best.entry.getMainQuestion());
                for (int i = 1; i < matches.size(); i++) {
                    if (matches.get(i).score >= LOW) reply.suggestions.add(matches.get(i).entry.getMainQuestion());
                }
                if (reply.suggestions.isEmpty()) reply.suggestions.addAll(sameCategory(best.entry, 2));
            } else {
                stats.unsure++;
                reply = new BotReply("I'm not completely sure, but this might help (" + best.entry.getMainQuestion()
                        + "):\n\n" + best.entry.getAnswer(), BotReply.Source.UNSURE, best.score,
                        best.entry.getMainQuestion());
                for (int i = 1; i < matches.size(); i++) reply.suggestions.add(matches.get(i).entry.getMainQuestion());
            }
        }
        reply.analysis = an;
        reply.matches = matches;
        return reply;
    }

    private List<String> sameCategory(FaqEntry entry, int count) {
        List<String> out = new ArrayList<>();
        for (FaqEntry e : kb.getEntries()) {
            if (e != entry && e.getCategory().equals(entry.getCategory())) out.add(e.getMainQuestion());
        }
        java.util.Collections.shuffle(out, rnd);
        return out.size() > count ? new ArrayList<>(out.subList(0, count)) : out;
    }

    /** Random questions from different categories (for the welcome message and fallbacks). */
    public List<String> randomTopics(int count) {
        List<String> cats = new ArrayList<>(kb.getCategories());
        java.util.Collections.shuffle(cats, rnd);
        Set<String> out = new LinkedHashSet<>();
        for (String c : cats) {
            List<FaqEntry> inCat = new ArrayList<>();
            for (FaqEntry e : kb.getEntries()) if (e.getCategory().equals(c)) inCat.add(e);
            if (!inCat.isEmpty()) out.add(inCat.get(rnd.nextInt(inCat.size())).getMainQuestion());
            if (out.size() >= count) break;
        }
        return new ArrayList<>(out);
    }

    // --------------------------------------------------------------- Feedback

    public void recordFeedback(boolean helpful, String question, String answer) {
        if (helpful) stats.helpful++;
        else stats.notHelpful++;
        try (PrintWriter pw = new PrintWriter(new FileWriter(feedbackFile, true))) {
            pw.println(LocalDateTime.now() + " | " + (helpful ? "HELPFUL" : "NOT_HELPFUL") + " | "
                    + question.replace('\n', ' ') + " | " + answer.replace('\n', ' '));
        } catch (IOException ignored) {
            // feedback logging is optional
        }
    }
}
