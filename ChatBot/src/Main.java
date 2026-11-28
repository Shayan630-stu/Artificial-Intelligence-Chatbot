import java.io.File;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Entry point of the Horizon Assistant chatbot. */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // use the default look and feel
        }
        SwingUtilities.invokeLater(() -> {
            try {
                ChatBot bot = new ChatBot(new File("data/faq.txt"), new File("data/feedback.log"));
                new MainFrame(bot).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not load the knowledge base (data/faq.txt):\n" + e.getMessage()
                        + "\n\nRun the program from the project folder.", "Startup error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
