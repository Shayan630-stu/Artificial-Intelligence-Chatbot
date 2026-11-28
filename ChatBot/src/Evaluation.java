import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Evaluation - measures how accurate the TF-IDF model is on paraphrased test questions
 * that are NOT in the training data. Run with:  java -cp out Evaluation
 */
public class Evaluation {

    private static final String[][] TESTS = {
        {"how can i apply to the university", "How do I apply for admission?"},
        {"what papers do i need to submit for admision", "What are the admission requirements?"},
        {"until when can i submit my application", "What is the last date to apply?"},
        {"do i need to sit an entrance exam", "Is there an entry test?"},
        {"i live abroad can i study there", "Can international students apply?"},
        {"i want to move from another college", "Can I transfer from another university?"},
        {"what subjects can i study", "Which programs do you offer?"},
        {"how many years is the bachelors", "How long is a bachelor degree?"},
        {"when does the new semester begin", "When does the semester start?"},
        {"is attendence compulsory", "What is the attendance policy?"},
        {"how are marks calculated", "How does grading work?"},
        {"when will the final exams take place", "When are the exams held?"},
        {"where do i find my grades online", "How can I check my result?"},
        {"i want to change my degree", "Can I change my program?"},
        {"are there any online lectures", "Do you offer online classes?"},
        {"how do i find an internship", "How can I get an internship?"},
        {"will you help me find a job after i graduate", "Do you help with jobs after graduation?"},
        {"how much do i have to pay per semester", "What is the tuition fee?"},
        {"can i pay my fees in parts", "Can I pay the fee in installments?"},
        {"how do i pay the fee online", "How can I pay my fee?"},
        {"is there any scholarshp for good students", "What scholarships are available?"},
        {"will i get money back if i leave the university", "What is the refund policy?"},
        {"what if i submit my fee after the due date", "What happens if I pay the fee late?"},
        {"i need a room in the dormitory", "Is hostel accommodation available?"},
        {"when is the library closed", "What are the library timings?"},
        {"do buses go to my area", "Is there a university bus service?"},
        {"can i play cricket in the university", "What sports facilities are available?"},
        {"which student clubs are there", "Which societies and clubs can I join?"},
        {"where can i eat on campus", "Is there a cafeteria on campus?"},
        {"how can i use the internet in university", "Is WiFi available on campus?"},
        {"i lost my id card", "How do I get my student ID card?"},
        {"how do i get my degree certificate", "How can I get my transcript or degree certificate?"},
        {"is there a doctor in the university", "Is there a medical facility on campus?"},
        {"i feel stressed and need to talk to someone", "Do you provide counselling support?"},
        {"what time does the admin office close", "What are the university office hours?"},
        {"what is your phone number", "How can I contact the university?"},
        {"where is the campus", "Where is the university located?"},
        {"can i come and see the university", "Can I visit the campus?"},
    };

    public static void main(String[] args) throws Exception {
        ChatBot bot = new ChatBot(new File("data/faq.txt"), new File("data/feedback.log"));
        int correct = 0;
        int answered = 0;
        System.out.printf("%-55s %-6s %s%n", "Test question", "Score", "Result");
        System.out.println("-".repeat(100));
        for (String[] t : TESTS) {
            TextProcessor.Analysis an = bot.getProcessor().analyze(t[0]);
            List<TfIdfModel.Match> m = bot.getModel().query(an.stems, 1);
            boolean ok = !m.isEmpty() && m.get(0).entry.getMainQuestion().equals(t[1]);
            if (ok) correct++;
            double score = m.isEmpty() ? 0 : m.get(0).score;
            if (score >= ChatBot.LOW) answered++;
            System.out.printf("%-55s %-6.2f %s%n", t[0], score,
                    ok ? "OK" : "WRONG -> " + (m.isEmpty() ? "none" : m.get(0).entry.getMainQuestion()));
        }
        System.out.println("-".repeat(100));
        System.out.printf("Top-1 accuracy: %d / %d = %.1f%%%n", correct, TESTS.length, correct * 100.0 / TESTS.length);
        System.out.printf("Training: %d FAQ entries, %d question variants, %d vocabulary terms%n",
                bot.getKnowledgeBase().size(), bot.getModel().documentCount(), bot.getModel().vocabularySize());

        // out-of-domain questions must NOT be answered confidently
        List<String> junk = Arrays.asList("what is the weather today", "who won the cricket match", "tell me a recipe for biryani",
                "what is the capital of france", "how to fix my car engine");
        int rejected = 0;
        for (String q : junk) {
            BotReply r = bot.respond(q);
            if (r.source != BotReply.Source.FAQ) rejected++;
        }
        System.out.printf("Out-of-domain questions correctly not answered confidently: %d / %d%n", rejected, junk.size());
    }
}
