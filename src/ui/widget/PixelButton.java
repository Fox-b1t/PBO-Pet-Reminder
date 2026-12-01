package ui.widget;

import javax.swing.*;
import java.awt.*;

import static ui.UI.*;

// tombol pixel dengan bayangan; versi small() untuk tombol kecil
public class PixelButton extends JButton {
    private Color fill;
    private boolean small;
    public PixelButton(String text, Color fill) {
        super(text);
        this.fill = fill;
        setFont(hasDigit(text) ? body(24f) : font(16f));
        initButton(this);
    }
    public PixelButton small() { setFont(hasDigit(getText()) ? body(22f) : font(16f)); small = true; return this; }
    private int minW = 0;
    public PixelButton uniform() { setFont(font(18f)); return this; }
    // lebar minimum tetap, misalnya agar dua tombol berdampingan sama besar
    public PixelButton minWidth(int w) { minW = w; return this; }
    public void setFill(Color c) { fill = c; repaint(); }
    @Override public Dimension getMinimumSize() { return getPreferredSize(); }
    @Override public Dimension getMaximumSize() { return getPreferredSize(); }
    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        Dimension d = small ? new Dimension(fm.stringWidth(getText()) + 24 + 3, fm.getHeight() + 10 + 3)
                            : new Dimension(fm.stringWidth(getText()) + 40 + 3, fm.getHeight() + 18 + 3);
        d.width = Math.max(d.width, minW);
        return d;
    }
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        hints(g);
        paintButton(g, this, getText(), fill, INK, getModel().isPressed(), getModel().isRollover(), isEnabled());
        g.dispose();
    }
}
