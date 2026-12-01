package ui.widget;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static ui.UI.*;

// pengatur angka "- nilai +"; tombol bisa ditahan untuk bergeser cepat
public class PixelStepper extends JPanel {
    private int value;
    private final int min, max, step;
    private final boolean wrap;
    private final String fmt;
    private final PixelLabel lbl;
    private Runnable onChange;

    public PixelStepper(int min, int max, int step, boolean wrap, int init, String fmt, int width) {
        this.min = min; this.max = max; this.step = step; this.wrap = wrap; this.fmt = fmt;
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.LEFT, 4, 0));
        PixelButton minus = new PixelButton("-", YELLOW).small();
        PixelButton plus = new PixelButton("+", YELLOW).small();
        lbl = PixelLabel.body("", 24f, CREAM);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setPreferredSize(new Dimension(width, 28));
        hold(minus, -1);
        hold(plus, 1);
        lbl.addMouseWheelListener(e -> bump(-e.getWheelRotation()));
        add(minus);
        add(lbl);
        add(plus);
        setValue(init);
    }
    public int getValue() { return value; }
    public void setValue(int v) {
        value = Math.max(min, Math.min(max, v));
        lbl.setText(String.format(fmt, value));
    }
    private void bump(int dir) {
        int v = value + dir * step;
        if (v > max) v = wrap ? min : max;
        if (v < min) v = wrap ? max : min;
        setValue(v);
        if (onChange != null) onChange.run();
    }

    public void setOnChange(Runnable r) { onChange = r; }

    // klik = +/- 1 langkah; ditahan = bergeser cepat
    private void hold(PixelButton b, int dir) {
        Timer rep = new Timer(60, e -> bump(dir));
        Timer delay = new Timer(400, e -> rep.start());
        delay.setRepeats(false);
        b.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) return;
                bump(dir);
                delay.restart();
            }
            @Override public void mouseReleased(MouseEvent e) { delay.stop(); rep.stop(); }
            @Override public void mouseExited(MouseEvent e) { delay.stop(); rep.stop(); }
        });
    }
}
