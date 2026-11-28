import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RuleEngine - rule-based answers (pattern matching) for small talk, time, date and maths.
 * It runs before the machine-learning FAQ matcher.
 */
public class RuleEngine {

    private final Random rnd = new Random();
    private String userName = null;

    private static final Set<String> GREETINGS = new HashSet<>(Arrays.asList(
            "hi", "hii", "hiii", "hello", "hey", "hiya", "yo", "hola", "salam", "assalamualaikum",
            "assalam o alaikum", "as salam o alaikum", "good morning", "good afternoon", "good evening",
            "hi there", "hello there", "hey there"));

    private static final Pattern NAME = Pattern.compile("(?i)^(?:my name is|call me|i am called)\\s+([a-z]+(?: [a-z]+)?)$");
    private static final Pattern TIME = Pattern.compile(
            "^(what )?(is )?(the )?(current )?time( is it)?( now| right now)?$|^what time is it( now| right now)?$");
    private static final Pattern DATE = Pattern.compile(
            "^(what )?(is )?(the )?(today s |todays )?(current )?(date|day)( is it)?( today)?$|^what day is it( today)?$"
                    + "|^what is today s date$|^what is the date today$");

    public String getUserName() {
        return userName;
    }

    public void setUserName(String name) {
        this.userName = name;
    }

    private String pick(String... options) {
        return options[rnd.nextInt(options.length)];
    }

    private String namePart() {
        return userName == null ? "" : ", " + userName;
    }

    /** Returns an answer if a rule matches, otherwise null. */
    public String tryRespond(String input, TextProcessor.Analysis an) {
        String n = an.normalized;
        if (n.isEmpty()) return null;
        List<String> tokens = an.tokens;

        // --- remember the user's name
        Matcher m = NAME.matcher(input.trim().replaceAll("[.!]+$", ""));
        if (m.matches()) {
            userName = capitalize(m.group(1));
            return "Nice to meet you, " + userName + "! How can I help you today?";
        }

        // --- maths
        String math = tryMath(input);
        if (math != null) return math;

        // --- time and date
        if (TIME.matcher(n).matches()) {
            return "The current time is " + LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)) + ".";
        }
        if (DATE.matcher(n).matches()) {
            return "Today is " + LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.ENGLISH)) + ".";
        }

        // --- small talk
        if (GREETINGS.contains(n) || (tokens.size() <= 3 && GREETINGS.contains(tokens.get(0)))) {
            return pick("Hello" + namePart() + "! I'm the Horizon Assistant. How can I help you today?",
                    "Hi there" + namePart() + "! Ask me anything about admissions, fees, hostels and more.",
                    "Hey" + namePart() + "! What would you like to know?");
        }
        if (n.contains("how are you") || n.contains("how r u") || n.contains("how do you do")
                || n.equals("how is it going") || n.equals("whats up") || n.equals("what is up")) {
            return pick("I'm doing great, thank you for asking! How can I help you?",
                    "All good here! Ready to answer your questions.");
        }
        if (tokens.size() <= 6 && containsAny(tokens, "thanks", "thank", "thx", "shukriya", "jazakallah", "appreciated")) {
            return pick("You're welcome" + namePart() + "! Is there anything else I can help with?",
                    "Happy to help! Feel free to ask more questions.",
                    "Anytime! Let me know if you need anything else.");
        }
        if (tokens.size() <= 4 && (containsAny(tokens, "bye", "goodbye", "exit", "quit")
                || n.equals("see you") || n.equals("see you later") || n.equals("allah hafiz") || n.equals("khuda hafiz"))) {
            return pick("Goodbye" + namePart() + "! Have a wonderful day.",
                    "Bye" + namePart() + "! Come back any time you have a question.");
        }
        if (n.contains("who are you") || n.contains("your name") || n.equals("what are you")
                || n.contains("are you a bot") || n.contains("are you a robot") || n.contains("are you human")
                || n.contains("are you real")) {
            return "I'm the Horizon Assistant, an AI chatbot written in Java. I use Natural Language Processing "
                    + "(tokenisation, stemming, spelling correction) and a TF-IDF machine learning model to answer "
                    + "frequently asked questions.";
        }
        if (n.equals("help") || n.equals("menu") || n.equals("options") || n.contains("what can you do")
                || n.contains("how can you help") || n.contains("what do you do")) {
            return "I can answer questions about:\n- Admissions and entry tests\n- Fees, scholarships and refunds\n"
                    + "- Programs, exams and results\n- Hostel, library, transport and campus life\n- Contact details\n\n"
                    + "I can also tell you the time and date, solve simple maths (try: 12 * (3 + 4)) "
                    + "and learn new answers from you in the Knowledge Base tab.";
        }
        if (n.contains("joke")) {
            return pick("Why do programmers prefer dark mode? Because light attracts bugs!",
                    "There are 10 kinds of people: those who understand binary and those who don't.",
                    "I would tell you a UDP joke, but you might not get it.");
        }
        return null;
    }

    private static boolean containsAny(List<String> tokens, String... words) {
        for (String w : words) if (tokens.contains(w)) return true;
        return false;
    }

    private static String capitalize(String s) {
        StringBuilder sb = new StringBuilder();
        for (String part : s.trim().split(" ")) {
            if (part.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------- Maths

    private String tryMath(String input) {
        String s = input.toLowerCase().trim()
                .replace("\u00d7", "*").replace("\u00f7", "/")
                .replaceAll("(?<=\\d)\\s*x\\s*(?=\\d)", "*")
                .replace("plus", "+").replace("minus", "-").replace("times", "*")
                .replace("multiplied by", "*").replace("divided by", "/").replace("into", "*")
                .replaceAll("^(please )?(calculate|compute|solve|evaluate|what is|what s|whats|find)\\s+", "")
                .replaceAll("[=?]+$", "").trim();
        if (!s.matches("[0-9+\\-*/^().,\\s]+")) return null;
        if (!s.matches(".*\\d.*") || !s.matches(".*[+\\-*/^].*")) return null;
        try {
            double value = new Parser(s.replace(",", "")).parse();
            if (Double.isNaN(value) || Double.isInfinite(value)) return "That calculation is not defined (division by zero?).";
            String shown = value == Math.rint(value) && Math.abs(value) < 1e15
                    ? String.valueOf((long) value)
                    : String.format(Locale.ENGLISH, "%.6f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
            return "The answer is " + shown + ".";
        } catch (RuntimeException e) {
            return "I couldn't evaluate that expression. Please check the brackets and operators.";
        }
    }

    /** Small recursive-descent parser: + - * / ^ and parentheses. */
    private static class Parser {
        private final String s;
        private int pos = -1;
        private int ch;

        Parser(String s) {
            this.s = s;
        }

        private void next() {
            ch = (++pos < s.length()) ? s.charAt(pos) : -1;
        }

        private boolean eat(int c) {
            while (ch == ' ') next();
            if (ch == c) {
                next();
                return true;
            }
            return false;
        }

        double parse() {
            next();
            double x = expression();
            if (pos < s.length()) throw new IllegalArgumentException("Unexpected: " + (char) ch);
            return x;
        }

        private double expression() {
            double x = term();
            for (;;) {
                if (eat('+')) x += term();
                else if (eat('-')) x -= term();
                else return x;
            }
        }

        private double term() {
            double x = factor();
            for (;;) {
                if (eat('*')) x *= factor();
                else if (eat('/')) x /= factor();
                else return x;
            }
        }

        private double factor() {
            if (eat('+')) return factor();
            if (eat('-')) return -factor();
            double x;
            int start = pos;
            if (eat('(')) {
                x = expression();
                if (!eat(')')) throw new IllegalArgumentException("Missing )");
            } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                while ((ch >= '0' && ch <= '9') || ch == '.') next();
                x = Double.parseDouble(s.substring(start, pos));
            } else {
                throw new IllegalArgumentException("Unexpected: " + (char) ch);
            }
            if (eat('^')) x = Math.pow(x, factor());
            return x;
        }
    }
}
