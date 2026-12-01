package ui.widget;

import javax.swing.*;
import java.awt.*;

import static ui.UI.*;

// tombol pilihan (toggle), dipakai untuk tab & pilihan ukuran
public class PixelChip extends JToggleButton {
    public PixelChip(String text) {
        super(text);
        setFont(hasDigit(text) ? body(24f) : font(16f));
        initButton(this);
    }
    private boolean large;
    // versi besar untuk navigasi tab utama
    public PixelChip large() { setFont(font(20f)); large = true; return this; }
    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return large ? new Dimension(Math.max(110, fm.stringWidth(getText()) + 44 + 3), fm.getHeight() + 22 + 3)
                     : new Dimension(fm.stringWidth(getText()) + 28 + 3, fm.getHeight() + 12 + 3);
    }
    @Override public Dimension getMinimumSize() { return getPreferredSize(); }
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        hints(g);
        boolean on = isSelected();
        paintButton(g, this, getText(), on ? YELLOW : PANEL2, on ? INK : CREAM,
                getModel().isPressed(), getModel().isRollover(), isEnabled());
        g.dispose();
    }
}
