import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * TfIdfModel - the machine learning part of the bot.
 *
 * Every training question is turned into a TF-IDF vector. A user question is
 * converted into the same kind of vector and compared with cosine similarity.
 * The FAQ entry with the highest similarity is the predicted answer.
 */
public class TfIdfModel {

    /** One candidate answer with its similarity score. */
    public static class Match {
        public final FaqEntry entry;
        public final double score;
        public final String variant;

        Match(FaqEntry entry, double score, String variant) {
            this.entry = entry;
            this.score = score;
            this.variant = variant;
        }
    }

    private static class Doc {
        final int entryIndex;
        final String text;
        final Map<String, Double> vector;

        Doc(int entryIndex, String text, Map<String, Double> vector) {
            this.entryIndex = entryIndex;
            this.text = text;
            this.vector = vector;
        }
    }

    private final List<FaqEntry> entries;
    private final List<Doc> docs = new ArrayList<>();
    private final Map<String, Double> idf = new HashMap<>();

    /** "Training": learn the vocabulary, the IDF weights and the document vectors. */
    public TfIdfModel(List<FaqEntry> entries, TextProcessor processor) {
        this.entries = new ArrayList<>(entries);

        List<Object[]> raw = new ArrayList<>();            // {entryIndex, text, terms}
        Map<String, Integer> docFreq = new HashMap<>();
        for (int i = 0; i < this.entries.size(); i++) {
            for (String q : this.entries.get(i).getQuestions()) {
                List<String> terms = processor.terms(q);
                raw.add(new Object[]{i, q, terms});
                for (String t : new HashSet<>(terms)) docFreq.merge(t, 1, Integer::sum);
            }
        }

        int n = raw.size();
        for (Map.Entry<String, Integer> e : docFreq.entrySet()) {
            idf.put(e.getKey(), Math.log((n + 1.0) / (e.getValue() + 1.0)) + 1.0);
        }
        for (Object[] r : raw) {
            @SuppressWarnings("unchecked")
            List<String> terms = (List<String>) r[2];
            docs.add(new Doc((Integer) r[0], (String) r[1], vectorize(terms)));
        }
    }

    public int vocabularySize() {
        return idf.size();
    }

    public int documentCount() {
        return docs.size();
    }

    private Map<String, Double> vectorize(List<String> terms) {
        Map<String, Integer> tf = new HashMap<>();
        for (String t : terms) tf.merge(t, 1, Integer::sum);

        Map<String, Double> vec = new HashMap<>();
        double norm = 0;
        for (Map.Entry<String, Integer> e : tf.entrySet()) {
            Double w = idf.get(e.getKey());
            if (w == null) continue;                       // unknown word: ignored
            double value = (1.0 + Math.log(e.getValue())) * w;
            vec.put(e.getKey(), value);
            norm += value * value;
        }
        norm = Math.sqrt(norm);
        if (norm > 0) {
            for (Map.Entry<String, Double> e : vec.entrySet()) e.setValue(e.getValue() / norm);
        }
        return vec;
    }

    private static double cosine(Map<String, Double> a, Map<String, Double> b) {
        Map<String, Double> small = a.size() <= b.size() ? a : b;
        Map<String, Double> large = small == a ? b : a;
        double dot = 0;
        for (Map.Entry<String, Double> e : small.entrySet()) {
            Double other = large.get(e.getKey());
            if (other != null) dot += e.getValue() * other;
        }
        return dot;                                         // both vectors are already normalised
    }

    /** Returns the best matching entries (one score per entry = best of its question variants). */
    public List<Match> query(List<String> terms, int topN) {
        Map<String, Double> q = vectorize(terms);
        List<Match> result = new ArrayList<>();
        if (q.isEmpty()) return result;

        // Coverage: the share of the user's words the model has ever seen in training.
        // Questions full of unknown words (off-topic) get a lower score.
        int known = 0;
        for (String t : terms) if (idf.containsKey(t)) known++;
        double coverage = terms.isEmpty() ? 0 : known / (double) terms.size();

        double[] best = new double[entries.size()];
        String[] bestText = new String[entries.size()];
        for (Doc d : docs) {
            double s = cosine(q, d.vector) * coverage;
            if (s > best[d.entryIndex]) {
                best[d.entryIndex] = s;
                bestText[d.entryIndex] = d.text;
            }
        }
        for (int i = 0; i < best.length; i++) {
            if (best[i] > 0) result.add(new Match(entries.get(i), best[i], bestText[i]));
        }
        result.sort((x, y) -> Double.compare(y.score, x.score));
        return result.size() > topN ? new ArrayList<>(result.subList(0, topN)) : result;
    }

    public List<Match> query(List<String> terms) {
        return query(terms, 3);
    }

    public Set<String> vocabulary() {
        return Collections.unmodifiableSet(idf.keySet());
    }
}
