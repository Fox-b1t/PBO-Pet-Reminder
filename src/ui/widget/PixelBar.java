package ui.widget;

import javax.swing.*;
import java.awt.*;

import static ui.UI.*;

// bar bergaris (XP, mood, timer) dengan teks di tengah
public class PixelBar extends JComponent {
    private int value, max = 100;
    private final Color color;
    private String text = "";
    public PixelBar(Color color) { this.color = color; setFont(body(22f)); }
    public void set(int value, int max, String text) {
        this.value = value; this.max = Math.max(1, max); this.text = text;
        repaint();
    }
    @Override public Dimension getPreferredSize() { return new Dimension(200, 30); }
    @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 30); }
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        hints(g);
        int w = getWidth(), h = getHeight();
        box(g, 0, 0, w, h, U, INK, PANEL);
        int seg = 8, gap = 2;
        int count = (w - 12) / (seg + gap);
        int filled = Math.round(count * (float) value / max);
        g.setColor(color);
        for (int i = 0; i < filled; i++) g.fillRect(6 + i * (seg + gap), 6, seg, h - 12);
        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        int tx = (w - fm.stringWidth(text)) / 2, ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(INK);
        g.drawString(text, tx + 1, ty + 1);
        g.setColor(CREAM);
        g.drawString(text, tx, ty);
        g.dispose();
    }
}
