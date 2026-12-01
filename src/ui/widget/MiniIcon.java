package ui.widget;

import javax.swing.*;
import java.awt.*;

import static ui.UI.*;

// ikon pixel mini 8x8 (16x16 px) untuk header stats & toko koin
public class MiniIcon extends JComponent {
    public enum Type { STREAK, DONE, COIN, PET }
    private final Type type;
    public MiniIcon(Type type) {
        this.type = type;
        setPreferredSize(new Dimension(18, 18));
        setMinimumSize(new Dimension(18, 18));
        setMaximumSize(new Dimension(18, 18));
        setOpaque(false);
    }
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        hints(g);
        int s = 2;
        String[] spr;
        switch (type) {
            case STREAK:
                spr = new String[]{
                    "...R....",
                    "..ROR...",
                    ".ROOOR..",
                    ".ROYYOR.",
                    "ROYYYYOR",
                    "ROYYYYOR",
                    ".ROYYOR.",
                    "..RRRR.."
                };
                break;
            case DONE:
                spr = new String[]{
                    "........",
                    "......GG",
                    ".....GGG",
                    ".G..GGG.",
                    "GGGGGG..",
                    ".GGGG...",
                    "..GG....",
                    "........"
                };
                break;
            case COIN:
                spr = new String[]{
                    "..KKKK..",
                    ".KYYYYK.",
                    "KYWYYOYK",
                    "KYWKKOYK",
                    "KYWKKOYK",
                    "KYYYYOYK",
                    ".KYYYYK.",
                    "..KKKK.."
                };
                break;
            default: // PET
                spr = new String[]{
                    ".PP..PP.",
                    "PPPPPPPP",
                    "PPPPPPPP",
                    "PPPPPPPP",
                    ".PPPPPP.",
                    "..PPPP..",
                    "...PP...",
                    "........"
                };
                break;
        }
        for (int r = 0; r < spr.length; r++) {
            for (int c = 0; c < spr[r].length(); c++) {
                char ch = spr[r].charAt(c);
                if (ch == '.') continue;
                switch (ch) {
                    case 'K': g.setColor(INK); break;
                    case 'R': g.setColor(new Color(0xFF2A54)); break;
                    case 'O': g.setColor(new Color(0xFF7B00)); break;
                    case 'Y': g.setColor(YELLOW); break;
                    case 'W': g.setColor(CREAM); break;
                    case 'G': g.setColor(GREEN); break;
                    case 'P': g.setColor(PINK); break;
                    default:  g.setColor(CREAM); break;
                }
                g.fillRect(1 + c * s, 1 + r * s, s, s);
            }
        }
        g.dispose();
    }
}
