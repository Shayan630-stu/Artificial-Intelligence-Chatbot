import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * TextProcessor - the NLP pipeline of the chatbot.
 *
 * Steps: normalisation -> tokenisation -> spelling correction (edit distance)
 *        -> synonym mapping -> stop-word removal -> stemming.
 */
public class TextProcessor {

    /** Result of analysing one sentence (kept so the GUI can show how the bot "thinks"). */
    public static class Analysis {
        public String original = "";
        public String normalized = "";
        public List<String> tokens = new ArrayList<>();
        public Map<String, String> corrections = new LinkedHashMap<>();
        public List<String> afterSynonyms = new ArrayList<>();
        public List<String> stems = new ArrayList<>();
    }

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "a", "an", "the", "is", "are", "was", "were", "be", "been", "am", "do", "does", "did", "to", "of", "in",
            "on", "at", "for", "and", "or", "but", "it", "its", "this", "that", "these", "those", "i", "me", "my",
            "you", "your", "we", "our", "us", "can", "could", "would", "should", "will", "shall", "may", "might",
            "please", "tell", "about", "there", "with", "from", "by", "as", "if", "so", "than", "then", "too", "very",
            "just", "any", "some", "have", "has", "had", "get", "know", "want", "need", "like", "what", "hi", "hello",
            "hey", "kindly", "also", "into", "out", "up", "who", "he", "she", "they", "them", "their", "how", "which", "why", "much", "many", "long", "happen", "happens",
            "work", "works", "go", "see", "make", "give", "take"));

    /** Words with the same meaning are mapped to one canonical word. */
    private static final Map<String, String> SYNONYMS = new HashMap<>();

    private static void syn(String canonical, String... words) {
        for (String w : words) SYNONYMS.put(w, canonical);
    }

    static {
        syn("fee", "cost", "costs", "price", "prices", "tuition", "charges", "charge", "expense", "expenses", "fees", "pay");
        syn("hostel", "dorm", "dorms", "dormitory", "accommodation", "residence", "housing", "lodging", "hostels");
        syn("hour", "timing", "timings", "hours", "open", "opens", "opening", "close", "closes", "closing", "time");
        syn("contact", "phone", "call", "number", "email", "mail", "reach", "helpline", "telephone", "contacts");
        syn("placement", "job", "jobs", "career", "careers", "employment", "hiring");
        syn("faculty", "teacher", "teachers", "professor", "professors", "lecturer", "lecturers", "instructor");
        syn("program", "course", "courses", "programs", "programme", "programmes", "degree", "degrees", "major",
                "majors", "subject", "subjects", "department", "departments");
        syn("apply", "applying", "application", "applications", "register", "registration", "enroll", "enrol",
                "enrollment", "join", "sign");
        syn("exam", "exams", "test", "tests", "midterm", "midterms", "finals", "examination", "datesheet");
        syn("scholarship", "scholarships", "aid", "stipend", "grant", "grants", "funding", "bursary", "discount");
        syn("wifi", "wi-fi", "internet", "wireless", "network");
        syn("transport", "bus", "buses", "shuttle", "pickup", "van", "route", "routes");
        syn("result", "results", "grade", "grades", "marks", "gpa", "cgpa", "score", "scores", "grading", "scale",
                "calculated", "calculate", "calculation");
        syn("deadline", "deadlines", "last", "closing", "until");
        syn("refund", "refunds", "reimbursement", "withdraw", "withdrawal");
        syn("cafeteria", "canteen", "food", "mess", "restaurant", "lunch", "meal", "meals", "eat");
        syn("sport", "sports", "gym", "gymnasium", "fitness", "ground", "playground", "cricket", "football");
        syn("society", "societies", "club", "clubs", "extracurricular", "activities", "activity");
        syn("location", "address", "located", "where", "directions", "map");
        syn("medical", "clinic", "doctor", "hospital", "health", "nurse", "sick");
        syn("counselling", "counseling", "counsellor", "counselor", "therapy", "stress", "mental");
        syn("transcript", "certificate", "certificates", "transcripts", "document", "documents", "paper", "papers",
                "paperwork");
        syn("international", "foreign", "overseas", "abroad");
        syn("installment", "installments", "instalment", "instalments", "parts", "part", "split");
        syn("counselling", "stressed", "anxious", "anxiety", "depressed", "worried", "upset", "sad");
        syn("entry", "entrance");
        syn("late", "due", "overdue", "delay", "delayed", "penalty", "fine");
        syn("visit", "come", "tour", "tours");
    }

    private Set<String> vocabulary = new HashSet<>();

    /** Words known from the knowledge base; used to correct spelling mistakes. */
    public void setVocabulary(Set<String> words) {
        this.vocabulary = new HashSet<>(words);
    }

    // ------------------------------------------------------------------ API

    public Analysis analyze(String text) {
        Analysis a = new Analysis();
        a.original = text;
        a.normalized = normalize(text);

        if (!a.normalized.isEmpty()) {
            a.tokens.addAll(Arrays.asList(a.normalized.split("\\s+")));
        }

        List<String> corrected = new ArrayList<>();
        for (String t : a.tokens) {
            String fixed = correct(t);
            if (!fixed.equals(t)) a.corrections.put(t, fixed);
            corrected.add(fixed);
        }

        for (String t : corrected) {
            String mapped = SYNONYMS.getOrDefault(t, t);
            a.afterSynonyms.add(mapped);
            if (STOP_WORDS.contains(mapped) || STOP_WORDS.contains(t)) continue;
            a.stems.add(stem(mapped));
        }
        return a;
    }

    /** Convenience: only the stemmed terms. */
    public List<String> terms(String text) {
        return analyze(text).stems;
    }

    /** All distinct (lower-case) words of a text, used to build the vocabulary. */
    public static Set<String> words(String text) {
        Set<String> out = new HashSet<>();
        for (String w : normalize(text).split("\\s+")) {
            if (!w.isEmpty()) out.add(w);
        }
        return out;
    }

    public static Set<String> synonymWords() {
        return SYNONYMS.keySet();
    }

    // ------------------------------------------------------------ Pipeline

    public static String normalize(String text) {
        String s = text.toLowerCase().trim();
        s = s.replace("what's", "what is").replace("whats", "what is").replace("that's", "that is")
                .replace("where's", "where is").replace("how's", "how is").replace("i'm", "i am")
                .replace("don't", "do not").replace("can't", "can not").replace("cannot", "can not")
                .replace("won't", "will not").replace("isn't", "is not").replace("doesn't", "does not")
                .replace("it's", "it is").replace("you're", "you are").replace("i'd", "i would")
                .replace("wi-fi", "wifi");
        s = s.replaceAll("[^a-z0-9\\s]", " ");
        s = s.replaceAll("\\s+", " ").trim();
        return s;
    }

    /** Spelling correction: replace an unknown word by the closest known word (edit distance). */
    private String correct(String word) {
        if (word.length() < 5 || vocabulary.isEmpty()) return word;
        if (vocabulary.contains(word) || STOP_WORDS.contains(word) || SYNONYMS.containsKey(word)) return word;
        if (word.matches(".*\\d.*")) return word;

        int maxDist = word.length() >= 8 ? 2 : 1;
        String best = word;
        int bestDist = maxDist + 1;
        for (String candidate : vocabulary) {
            if (candidate.length() < 4) continue;
            if (candidate.charAt(0) != word.charAt(0)) continue;
            if (Math.abs(candidate.length() - word.length()) > maxDist) continue;
            int d = editDistance(word, candidate);
            if (d < bestDist || (d == bestDist && candidate.compareTo(best) < 0)) {
                bestDist = d;
                best = candidate;
            }
        }
        return bestDist <= maxDist ? best : word;
    }

    /** Levenshtein edit distance. */
    public static int editDistance(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return prev[b.length()];
    }

    /** A small rule-based suffix stemmer (plural, -ing, -ed, -ly and trailing -e). */
    public static String stem(String w) {
        if (w.length() <= 3 || w.matches("\\d+")) return w;
        String s = w;

        if (s.endsWith("sses")) {
            s = s.substring(0, s.length() - 2);
        } else if (s.endsWith("ies") && s.length() > 4) {
            s = s.substring(0, s.length() - 3) + "y";
        } else if (s.endsWith("ied") && s.length() > 4) {
            s = s.substring(0, s.length() - 3) + "y";
        } else if (s.endsWith("ing") && s.length() > 5) {
            s = undouble(s.substring(0, s.length() - 3));
        } else if (s.endsWith("ed") && s.length() > 4) {
            s = undouble(s.substring(0, s.length() - 2));
        } else if (s.endsWith("ly") && s.length() > 5) {
            s = s.substring(0, s.length() - 2);
        } else if (s.endsWith("s") && !s.endsWith("ss") && !s.endsWith("us") && !s.endsWith("is")) {
            s = s.substring(0, s.length() - 1);
        }
        if (s.endsWith("e") && s.length() > 3) s = s.substring(0, s.length() - 1);
        return s;
    }

    private static String undouble(String s) {
        int n = s.length();
        if (n >= 3 && s.charAt(n - 1) == s.charAt(n - 2) && "bdgmnprt".indexOf(s.charAt(n - 1)) >= 0) {
            return s.substring(0, n - 1);
        }
        return s;
    }
}
