import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * KnowledgeBase - the FAQ training data, stored in a human-readable text file:
 *
 *   [Category]
 *   Q: question
 *   Q: another way of asking it
 *   A: the answer
 *   (blank line)
 */
public class KnowledgeBase {

    private final List<FaqEntry> entries = new ArrayList<>();
    private final File file;

    public KnowledgeBase(File file) {
        this.file = file;
    }

    public List<FaqEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public int size() {
        return entries.size();
    }

    public Set<String> getCategories() {
        Set<String> cats = new LinkedHashSet<>();
        for (FaqEntry e : entries) cats.add(e.getCategory());
        return cats;
    }

    public void add(FaqEntry e) {
        entries.add(e);
    }

    public void remove(FaqEntry e) {
        entries.remove(e);
    }

    // ----------------------------------------------------------------- I/O

    /** Loads the file; if it does not exist the built-in default knowledge is written first. */
    public void load() throws IOException {
        if (!file.exists()) {
            File dir = file.getParentFile();
            if (dir != null) dir.mkdirs();
            Files.write(file.toPath(), DefaultKnowledge.TEXT.getBytes(StandardCharsets.UTF_8));
        }
        parse(Files.readAllLines(file.toPath(), StandardCharsets.UTF_8));
    }

    public void save() throws IOException {
        StringBuilder sb = new StringBuilder();
        String lastCat = null;
        // group by category (keeps first-appearance order)
        for (String cat : getCategories()) {
            if (lastCat != null) sb.append('\n');
            sb.append('[').append(cat).append("]\n\n");
            for (FaqEntry e : entries) {
                if (!e.getCategory().equals(cat)) continue;
                for (String q : e.getQuestions()) sb.append("Q: ").append(q).append('\n');
                String[] lines = e.getAnswer().split("\n");
                sb.append("A: ").append(lines[0]).append('\n');
                for (int i = 1; i < lines.length; i++) sb.append(lines[i]).append('\n');
                sb.append('\n');
            }
            lastCat = cat;
        }
        File dir = file.getParentFile();
        if (dir != null) dir.mkdirs();
        Files.write(file.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private void parse(List<String> lines) {
        entries.clear();
        String category = "General";
        List<String> questions = new ArrayList<>();
        StringBuilder answer = null;

        for (String raw : lines) {
            String line = raw.trim();
            if (line.startsWith("#")) continue;

            if (line.startsWith("[") && line.endsWith("]")) {
                flush(category, questions, answer);
                questions = new ArrayList<>();
                answer = null;
                category = line.substring(1, line.length() - 1).trim();
            } else if (line.startsWith("Q:")) {
                if (answer != null) {                 // a new entry begins
                    flush(category, questions, answer);
                    questions = new ArrayList<>();
                    answer = null;
                }
                questions.add(line.substring(2).trim());
            } else if (line.startsWith("A:")) {
                answer = new StringBuilder(line.substring(2).trim());
            } else if (line.isEmpty()) {
                flush(category, questions, answer);
                questions = new ArrayList<>();
                answer = null;
            } else if (answer != null) {              // continuation of a multi-line answer
                answer.append('\n').append(line);
            }
        }
        flush(category, questions, answer);
    }

    private void flush(String category, List<String> questions, StringBuilder answer) {
        if (!questions.isEmpty() && answer != null && answer.length() > 0) {
            entries.add(new FaqEntry(category, questions, answer.toString()));
        }
    }
}
