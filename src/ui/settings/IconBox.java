package ui.settings;

import ui.UI;

import javax.swing.*;
import java.awt.*;

// kotak pixel berisi satu huruf (jenis quest) di kiri baris quest
public class IconBox extends JComponent {
    private final Color tone;
    private final String letter;
    public IconBox(Color tone, String letter) {
        this.tone = tone;
        this.letter = letter;
        setPreferredSize(new Dimension(48, 48));
    }
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        UI.hints(g);
        int y0 = (getHeight() - 48) / 2;
        UI.box(g, 0, y0, 48, 48, UI.U, UI.INK, tone);
        g.setFont(UI.font(32f));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(UI.INK);
        g.drawString(letter, (48 - fm.stringWidth(letter)) / 2, y0 + (48 - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
    }
}
