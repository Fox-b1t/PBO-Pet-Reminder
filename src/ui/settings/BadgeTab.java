package ui.settings;

import ui.widget.PixelLabel;
import ui.widget.WrapLayout;
import app.Lang;
import game.Badges;
import game.Stats;
import ui.UI;

import javax.swing.*;
import java.awt.*;

// tab "Lencana": semua lencana, yang terbuka berwarna dan yang terkunci menampilkan progres
public class BadgeTab extends JPanel {

    private final Stats stats;
    private final PixelLabel title = new PixelLabel("", 16f, UI.CREAM);
    private final JPanel grid = new JPanel(new WrapLayout(FlowLayout.CENTER, 14, 12));
    private int lastCount = -1;

    public BadgeTab(Stats stats) {
        super(new BorderLayout(0, 10));
        this.stats = stats;
        setOpaque(false);
        add(title, BorderLayout.NORTH);
        grid.setOpaque(false);
        add(grid, BorderLayout.CENTER);
    }

    // susun ulang kartu hanya kalau jumlah lencana terbuka berubah; selain itu cukup digambar ulang
    public void refresh() {
        int n = Badges.unlockedCount(stats);
        if (n == lastCount && grid.getComponentCount() > 0) { grid.repaint(); return; }
        lastCount = n;
        title.setText(Lang.t("badges.title", n, Badges.ALL.length));
        grid.removeAll();
        for (Badges.Badge b : Badges.ALL) grid.add(new BadgeCard(b, stats));
        grid.revalidate();
        grid.repaint();
    }
}
