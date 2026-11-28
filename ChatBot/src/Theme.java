import java.awt.Color;
import java.awt.Font;

/** Colours and fonts used across the chatbot window. */
public final class Theme {
    private Theme() { }

    public static final Color NAVY       = new Color(0x14213D);
    public static final Color PRIMARY    = new Color(0x2F5BEA);
    public static final Color PRIMARY_LT = new Color(0xE6ECFD);
    public static final Color SUCCESS    = new Color(0x15955A);
    public static final Color WARNING    = new Color(0xE08A00);
    public static final Color DANGER     = new Color(0xD64545);
    public static final Color NEUTRAL    = new Color(0x6B7280);

    public static final Color BACKGROUND = new Color(0xEEF1F6);
    public static final Color CARD       = Color.WHITE;
    public static final Color BORDER     = new Color(0xD9DEE8);
    public static final Color TEXT       = new Color(0x1F2937);
    public static final Color TEXT_MUTED = new Color(0x6B7280);
    public static final Color STRIPE     = new Color(0xF7F9FC);
    public static final Color SELECTION  = new Color(0xD6E4FF);

    public static final Color[] PALETTE = {
        new Color(0x2F5BEA), new Color(0x15955A), new Color(0xE08A00), new Color(0xD64545), new Color(0x8E44AD)
    };

    public static final Font TITLE   = new Font("SansSerif", Font.BOLD, 20);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 14);
    public static final Font BOLD    = new Font("SansSerif", Font.BOLD, 13);
    public static final Font NORMAL  = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font SMALL   = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font CHAT    = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font CAPTION = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font BIG     = new Font("SansSerif", Font.BOLD, 20);
    public static final Font MONO    = new Font(Font.MONOSPACED, Font.PLAIN, 12);
}
