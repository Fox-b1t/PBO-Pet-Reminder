package ui.settings;

import ui.widget.MiniIcon;
import ui.widget.PixelBar;
import ui.widget.PixelCard;
import ui.widget.PixelChip;
import ui.widget.PixelLabel;
import ui.widget.ScrollPanel;
import ui.widget.WrapLayout;
import app.Lang;
import app.Storage;
import game.FocusTimer;
import game.Stats;
import pet.Pet;
import reminder.Reminder;
import reminder.ReminderManager;
import ui.PetWindow;
import ui.Tray;
import ui.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Jendela pengaturan bergaya game retro: diorama + status di atas, lalu tab Teman, Quest, Fokus, Lencana, Toko.
 * Kelas ini hanya menyusun jendela dan header; isi tiap tab ada di kelasnya sendiri (PetTab, QuestTab, ...).
 * Seluruh isi bisa di-scroll, jadi tidak terpotong saat jendela dikecilkan.
 */
public class AppWindow extends JFrame {

    private static final String[] TAB_NAMES = {"tab.pet", "tab.quests", "tab.focus", "tab.badges", "tab.shop"};

    private final PetWindow pw;
    private final ReminderManager manager;
    private final Stats stats;
    private final FocusTimer focus;

    private int frame = 0;
    private int tabIndex = 0;

    // header
    private PixelLabel titleLbl, speciesLbl, streakLbl, doneLbl, coinLbl;
    private PixelBar xpBar;
    private SceneView scene;
    private JViewport viewport;
    private JPanel host;

    // tab
    private PetTab petTab;
    private QuestTab questTab;
    private FocusTab focusTab;
    private BadgeTab badgeTab;
    private ShopTab shopTab;

    public AppWindow(PetWindow pw, ReminderManager manager, Stats stats, FocusTimer focus) {
        super(Lang.t("app.title"));
        this.pw = pw;
        this.manager = manager;
        this.stats = stats;
        this.focus = focus;

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(900, screen.width - 80), Math.min(800, screen.height - 100));
        setMinimumSize(new Dimension(520, 420));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(HIDE_ON_CLOSE);

        build();
        updateIcon();
        Lang.onChange(() -> SwingUtilities.invokeLater(this::rebuild));

        new Timer(150, e -> {
            if (!isShowing()) return;
            frame++;
            scene.tick();
            scene.repaint();
            petTab.tick(frame);
            shopTab.tick(frame);
            focusTab.update();
            if (frame % 7 == 0) syncStatus();
            if (frame % 13 == 0) questTab.updateTimes();
        }).start();
    }

    // muat ulang semua isi UI dari kondisi terbaru
    public void refresh() {
        syncStatus();
        questTab.refresh();
    }

    public void updateIcon() { setIconImage(Tray.render(pw.getPet(), 32)); }

    private void save() { Storage.save(pw.getPet(), pw.isWalkEnabled(), manager, stats); }

    // susun ulang seluruh isi (dipakai saat ganti bahasa)
    private void rebuild() {
        build();
        refresh();
        revalidate();
        repaint();
    }

    private void build() {
        UI.applyTimeTheme();
        setTitle(Lang.t("app.title"));
        int focusMinutes = focusTab == null ? 25 : focusTab.getMinutes();

        petTab = new PetTab(pw, manager, stats, this::save, this::syncStatus);
        questTab = new QuestTab(manager, this::save);
        focusTab = new FocusTab(focus, stats, focusMinutes);
        badgeTab = new BadgeTab(stats);
        shopTab = new ShopTab(pw, stats, this::save, this::syncStatus);

        ScrollPanel page = new ScrollPanel(540);
        page.setLayout(new BorderLayout(0, 14));
        page.setBorder(new EmptyBorder(16, 18, 16, 18));
        // Kartu sapaan hanya tampil di tab Teman, di atas status pet.
        JPanel petPage = new JPanel(new BorderLayout(0, 12));
        petPage.setOpaque(false);
        petPage.add(buildHelloCard(), BorderLayout.NORTH);
        petPage.add(petTab, BorderLayout.CENTER);
        page.add(buildTabs(new JComponent[]{petPage, questTab, focusTab, badgeTab, shopTab}), BorderLayout.CENTER);

        JScrollPane sp = UI.scrollBoth(page);
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(UI.BG);
        viewport = sp.getViewport();
        host = new JPanel(new BorderLayout());
        host.setBackground(UI.BG);
        host.add(sp);
        setContentPane(host);
    }

    private JPanel buildTabs(JComponent[] tabs) {
        JPanel tabBar = new JPanel(new WrapLayout(FlowLayout.LEFT, 12, 4));
        tabBar.setOpaque(false);
        ButtonGroup bg = new ButtonGroup();
        CardLayout layout = new CardLayout();
        JPanel content = new JPanel(layout);
        content.setOpaque(false);
        for (int i = 0; i < tabs.length; i++) {
            final int idx = i;
            PixelChip chip = new PixelChip(Lang.t(TAB_NAMES[i])).large();
            chip.setSelected(i == tabIndex);
            chip.addActionListener(e -> { tabIndex = idx; layout.show(content, "t" + idx); });
            bg.add(chip);
            tabBar.add(chip);
            content.add(tabs[i], "t" + i);
        }
        layout.show(content, "t" + tabIndex);

        // Navigasi tab langsung di bawah diorama, jadi selalu terlihat di bagian atas.
        scene = new SceneView(pw);
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(scene, BorderLayout.NORTH);
        top.add(tabBar, BorderLayout.CENTER);
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(top, BorderLayout.NORTH);
        center.add(content, BorderLayout.CENTER);
        return center;
    }

    // ======================= KARTU SAPAAN =======================
    // kartu sapaan: nama + koin di baris atas, statistik ringkas, lalu bar level selebar kartu
    private JPanel buildHelloCard() {
        PixelCard card = new PixelCard(UI.PANEL);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(UI.pad(16));
        titleLbl = new PixelLabel("", 26f, UI.YELLOW);
        speciesLbl = PixelLabel.body("", 22f, UI.CREAM);
        streakLbl  = PixelLabel.body("", 22f, UI.CREAM);
        doneLbl    = PixelLabel.body("", 22f, UI.CREAM);
        coinLbl    = PixelLabel.body("", 24f, UI.YELLOW);

        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        head.add(titleLbl, BorderLayout.WEST);
        head.add(iconStat(MiniIcon.Type.COIN, coinLbl), BorderLayout.EAST);

        JPanel statsRow = new JPanel(new WrapLayout(FlowLayout.LEFT, 22, 2));
        statsRow.setOpaque(false);
        statsRow.add(iconStat(MiniIcon.Type.PET, speciesLbl));
        statsRow.add(iconStat(MiniIcon.Type.STREAK, streakLbl));
        statsRow.add(iconStat(MiniIcon.Type.DONE, doneLbl));

        xpBar = new PixelBar(UI.GREEN);
        card.add(head, BorderLayout.NORTH);
        card.add(statsRow, BorderLayout.CENTER);
        card.add(xpBar, BorderLayout.SOUTH);
        return card;
    }

    private static JPanel iconStat(MiniIcon.Type type, PixelLabel lbl) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setOpaque(false);
        p.add(new MiniIcon(type));
        p.add(lbl);
        return p;
    }

    // ======================= Sinkron status =======================
    // teks quest terdekat untuk pojok diorama, misal "Minum air - dalam 12 mnt"
    private String nextText() {
        LocalDateTime now = LocalDateTime.now();
        Reminder best = manager.findNext(now);
        if (best == null) return Lang.t("next.none");
        LocalDateTime bestAt = best.getNextDue(now);
        String when = bestAt.isAfter(now.plusSeconds(30))
                ? Lang.t("next.in", Lang.duration(Duration.between(now, bestAt))) : Lang.t("next.now");
        return Lang.t("next.fmt", best.getBaseMessage(), when);
    }

    private void syncStatus() {
        UI.applyTimeTheme();
        if (viewport != null) viewport.setBackground(UI.BG);
        if (host != null) host.setBackground(UI.BG);
        Pet p = pw.getPet();
        titleLbl.setText(Lang.t("hello", p.getName().toUpperCase()));
        speciesLbl.setText(p.getSpecies() + "  -  " + Lang.t("together.label", stats.getDaysTogether(java.time.LocalDate.now())));
        streakLbl.setText(Lang.isId()
                ? "Streak " + stats.getStreak() + " (terbaik " + stats.getBestStreak() + ")"
                : "Streak " + stats.getStreak() + " (best " + stats.getBestStreak() + ")");
        doneLbl.setText((Lang.isId() ? "Selesai " : "Done ") + stats.getDone());
        coinLbl.setText(String.valueOf(stats.getCoins()));
        xpBar.set(stats.getXpInLevel(), Stats.XP_PER_LEVEL,
                Lang.t("bar.level", stats.getLevel(), stats.getXpInLevel(), Stats.XP_PER_LEVEL));
        scene.setNextText(nextText());
        petTab.refresh();
        shopTab.refresh();
        badgeTab.refresh();
        repaint();
    }
}
