import java.util.ArrayList;
import java.util.List;

/** BotReply - everything the bot returns for one user message. */
public class BotReply {

    public enum Source { RULE, FAQ, UNSURE, FALLBACK }

    public final String text;
    public final Source source;
    public final double confidence;                // 0..1 (rules are 1.0)
    public final String matchedQuestion;           // the FAQ question that was matched (may be null)
    public final List<String> suggestions = new ArrayList<>();
    public TextProcessor.Analysis analysis;
    public List<TfIdfModel.Match> matches = new ArrayList<>();

    public BotReply(String text, Source source, double confidence, String matchedQuestion) {
        this.text = text;
        this.source = source;
        this.confidence = confidence;
        this.matchedQuestion = matchedQuestion;
    }
}
