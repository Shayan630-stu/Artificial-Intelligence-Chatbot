import java.util.ArrayList;
import java.util.List;

/** FaqEntry - one trained answer with several ways of asking the same question. */
public class FaqEntry {
    private final String category;
    private final List<String> questions;
    private final String answer;

    public FaqEntry(String category, List<String> questions, String answer) {
        this.category = category.trim();
        this.questions = new ArrayList<>(questions);
        this.answer = answer.trim();
    }

    public String getCategory()        { return category; }
    public List<String> getQuestions() { return questions; }
    public String getAnswer()          { return answer; }

    /** The first question is the main (display) question. */
    public String getMainQuestion() {
        return questions.isEmpty() ? "" : questions.get(0);
    }
}
