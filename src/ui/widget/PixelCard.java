package ui.widget;

import javax.swing.*;
import java.awt.*;

import static ui.UI.*;

// kartu: panel berbingkai pixel dengan bayangan
public class PixelCard extends JPanel {
    private final Color fill;
    private final boolean themePanel;
    public PixelCard(Color fill) {
        this.fill = fill;
        this.themePanel = (fill == PANEL);
        setOpaque(false);
    }
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        hints(g);
        int sh = 4, w = getWidth() - sh, h = getHeight() - sh;
        box(g, sh, sh, w, h, U, INK, INK);
        box(g, 0, 0, w, h, U, INK, themePanel ? PANEL : fill);
        g.dispose();
    }
}
