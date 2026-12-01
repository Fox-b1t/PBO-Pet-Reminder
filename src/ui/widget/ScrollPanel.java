package ui.widget;

import javax.swing.*;
import java.awt.*;

import static ui.UI.*;

// panel yang bisa di-scroll dan menyesuaikan lebar jendela
public class ScrollPanel extends JPanel implements Scrollable {
    private final int minWidth;
    public ScrollPanel(int minWidth) { this.minWidth = minWidth; setOpaque(false); }
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(40, r.height - 30); }
    @Override public boolean getScrollableTracksViewportWidth() {
        return !(getParent() instanceof JViewport) || getParent().getWidth() >= minWidth;
    }
    @Override public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
    }
}
