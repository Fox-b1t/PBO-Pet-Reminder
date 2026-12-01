package ui.widget;

import javax.swing.*;
import java.awt.*;

import static ui.UI.*;

// saklar on/off bergaya pixel
public class PixelSwitch extends JToggleButton {
    public PixelSwitch(boolean on) {
        setSelected(on);
        initButton(this);
    }
    @Override public Dimension getPreferredSize() { return new Dimension(54, 28); }
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        hints(g);
        box(g, 0, 0, 52, 26, U, INK, isSelected() ? GREEN : PANEL2);
        int kx = isSelected() ? 30 : 6;
        g.setColor(INK);
        g.fillRect(kx - 2, 3, 20, 20);
        g.setColor(CREAM);
        g.fillRect(kx, 5, 16, 16);
        g.dispose();
    }
}
