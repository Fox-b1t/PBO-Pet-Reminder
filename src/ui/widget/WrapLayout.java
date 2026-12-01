package ui.widget;

import javax.swing.*;
import java.awt.*;

import static ui.UI.*;

// flowLayout yang otomatis turun baris kalau tempatnya tidak cukup
public class WrapLayout extends FlowLayout {
    public WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }

    @Override public Dimension preferredLayoutSize(Container t) { return measure(t, true); }
    @Override public Dimension minimumLayoutSize(Container t) {
        Dimension d = measure(t, false);
        d.width -= getHgap() + 1;
        return d;
    }

    private Dimension measure(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            Container c = target;
            while (c.getWidth() == 0 && c.getParent() != null) c = c.getParent();
            int avail = c.getWidth() == 0 ? Integer.MAX_VALUE : c.getWidth();
            Insets in = target.getInsets();
            int maxW = avail - in.left - in.right - getHgap() * 2;
            int w = 0, h = 0, rowW = 0, rowH = 0;
            for (Component m : target.getComponents()) {
                if (!m.isVisible()) continue;
                Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                if (rowW > 0 && rowW + getHgap() + d.width > maxW) {
                    w = Math.max(w, rowW);
                    h += rowH + getVgap();
                    rowW = 0; rowH = 0;
                }
                rowW += (rowW > 0 ? getHgap() : 0) + d.width;
                rowH = Math.max(rowH, d.height);
            }
            w = Math.max(w, rowW);
            h += rowH;
            return new Dimension(w + in.left + in.right + getHgap() * 2, h + in.top + in.bottom + getVgap() * 2);
        }
    }
}
