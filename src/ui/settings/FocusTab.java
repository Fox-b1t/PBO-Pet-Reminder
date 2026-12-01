package ui.settings;

import app.Lang;
import game.FocusTimer;
import game.Stats;
import ui.UI;
import ui.widget.MiniIcon;
import ui.widget.PixelBar;
import ui.widget.PixelButton;
import ui.widget.PixelCard;
import ui.widget.PixelChip;
import ui.widget.PixelLabel;
import ui.widget.PixelStepper;
import ui.widget.WrapLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// tab "Fokus": layar timer terpusat bergaya konsol retro dengan kontrol adaptif (setup vs aktif)
public class FocusTab extends JPanel {

    private static final int[] PRESETS = {5, 15, 25, 50};
    private static final String CARD_SETUP = "setup";
    private static final String CARD_ACTIVE = "active";

    private final FocusTimer focus;
    private final Stats stats;
    private int minutes;

    private final PixelLabel time = PixelLabel.body("25:00", 84f, UI.CREAM);
    private final PixelLabel info = PixelLabel.body(Lang.t("focus.idle"), 22f, UI.GREEN);
    private final PixelLabel count = PixelLabel.body("", 22f, UI.CREAM);
    private final PixelLabel dndBadge = new PixelLabel(
            Lang.isId() ? "NOTIFIKASI DIJEDA" : "REMINDERS PAUSED", 14f, UI.YELLOW);

    private final PixelBar bar = new PixelBar(UI.BLUE);
    private final PixelButton toggle = new PixelButton(Lang.t("focus.start"), UI.GREEN).uniform().minWidth(210);
    private final ButtonGroup group = new ButtonGroup();
    private final List<PixelChip> chips = new ArrayList<>();
    private final PixelStepper stepper;

    private final CardLayout controlLayout = new CardLayout();
    private final JPanel controlSwitch = new JPanel(controlLayout);

    // @param minutes durasi awal yang dipilih (dipertahankan saat bahasa diganti)
    public FocusTab(FocusTimer focus, Stats stats, int minutes) {
        super(new BorderLayout());
        this.focus = focus;
        this.stats = stats;
        this.minutes = minutes;
        setOpaque(false);

        // Inisialisasi stepper lebih dulu sebelum dipakai di lambda chip
        stepper = new PixelStepper(1, 180, 1, false, minutes, "%d", 70);
        stepper.setOnChange(() -> {
            if (focus.isRunning()) { stepper.setValue(this.minutes); return; }
            this.minutes = stepper.getValue();
            syncChips();
            update();
        });

        PixelCard card = new PixelCard(UI.PANEL);
        card.setLayout(new BorderLayout(0, 16));
        card.setBorder(UI.pad(20));

        // 1. HEADER: judul di kiri, badge reward (+15 XP / +15 Koin) & counter sesi di kanan
        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setOpaque(false);

        PixelLabel title = new PixelLabel(Lang.t("focus.title"), 24f, UI.YELLOW);
        PixelLabel subtitle = PixelLabel.body(Lang.t("focus.desc"), 22f, UI.MUTED);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        badges.setOpaque(false);
        badges.add(makePill(MiniIcon.Type.COIN, PixelLabel.body("+15 XP / +15", 22f, UI.YELLOW)));
        badges.add(makePill(MiniIcon.Type.DONE, count));

        header.add(titleBox, BorderLayout.CENTER);
        header.add(badges, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        // 2. CENTER: layar timer utama (recessed pixel display) + kontrol adaptif
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        PixelCard display = new PixelCard(UI.BG);
        display.setLayout(new BoxLayout(display, BoxLayout.Y_AXIS));
        display.setBorder(new EmptyBorder(18, 24, 20, 24));
        display.setMaximumSize(new Dimension(520, 220));
        display.setAlignmentX(Component.CENTER_ALIGNMENT);

        info.setAlignmentX(Component.CENTER_ALIGNMENT);
        time.setAlignmentX(Component.CENTER_ALIGNMENT);
        display.add(info);
        display.add(Box.createVerticalStrut(2));
        display.add(time);

        // Kontrol saat IDLE: chip preset + custom stepper
        JPanel setupPanel = new JPanel();
        setupPanel.setOpaque(false);
        setupPanel.setLayout(new BoxLayout(setupPanel, BoxLayout.Y_AXIS));

        JPanel presets = new JPanel(new WrapLayout(FlowLayout.CENTER, 8, 4));
        presets.setOpaque(false);
        for (int m : PRESETS) {
            PixelChip chip = new PixelChip(Lang.t("focus.min", m));
            chip.addActionListener(e -> {
                if (focus.isRunning()) { syncChips(); return; }
                this.minutes = m;
                stepper.setValue(m);
                update();
            });
            group.add(chip);
            chips.add(chip);
            presets.add(chip);
        }

        JPanel customRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        customRow.setOpaque(false);
        customRow.add(new PixelLabel(Lang.t("focus.custom"), 15f, UI.MUTED));
        customRow.add(stepper);

        setupPanel.add(presets);
        setupPanel.add(Box.createVerticalStrut(8));
        setupPanel.add(customRow);

        // Kontrol saat RUNNING: progress bar penuh + indikator DND aktif
        JPanel activePanel = new JPanel();
        activePanel.setOpaque(false);
        activePanel.setLayout(new BoxLayout(activePanel, BoxLayout.Y_AXIS));
        activePanel.setBorder(new EmptyBorder(6, 24, 6, 24));

        bar.setAlignmentX(Component.CENTER_ALIGNMENT);
        bar.setMaximumSize(new Dimension(520, 32));
        dndBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        activePanel.add(bar);
        activePanel.add(Box.createVerticalStrut(10));
        activePanel.add(dndBadge);

        controlSwitch.setOpaque(false);
        controlSwitch.add(setupPanel, CARD_SETUP);
        controlSwitch.add(activePanel, CARD_ACTIVE);
        controlSwitch.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Tombol aksi utama di tengah
        toggle.addActionListener(e -> {
            if (focus.isRunning()) focus.cancel(); else focus.start(this.minutes);
            update();
        });
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actionRow.setOpaque(false);
        actionRow.add(toggle);
        actionRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        body.add(display);
        body.add(Box.createVerticalStrut(16));
        body.add(controlSwitch);
        body.add(Box.createVerticalStrut(14));
        body.add(actionRow);

        card.add(body, BorderLayout.CENTER);
        add(card, BorderLayout.NORTH);

        syncChips();
        update();
    }

    private static JPanel makePill(MiniIcon.Type iconType, PixelLabel label) {
        PixelCard pill = new PixelCard(UI.PANEL2);
        pill.setLayout(new FlowLayout(FlowLayout.CENTER, 6, 4));
        pill.setBorder(new EmptyBorder(2, 8, 4, 10));
        pill.add(new MiniIcon(iconType));
        pill.add(label);
        return pill;
    }

    public int getMinutes() { return minutes; }

    private void syncChips() {
        boolean match = false;
        for (int i = 0; i < PRESETS.length; i++) {
            if (PRESETS[i] == minutes) {
                chips.get(i).setSelected(true);
                match = true;
            }
        }
        if (!match) group.clearSelection();
    }

    // tampilkan sisa waktu dan status timer terbaru (dipanggil berkala)
    public void update() {
        boolean run = focus.isRunning();
        int shown = run ? focus.getRemainingSeconds() : minutes * 60;

        time.setText(FocusTimer.format(shown));
        time.setForeground(run ? UI.YELLOW : UI.CREAM);
        info.setText(Lang.t(run ? "focus.running" : "focus.idle"));
        info.setForeground(run ? UI.BLUE : UI.GREEN);

        controlLayout.show(controlSwitch, run ? CARD_ACTIVE : CARD_SETUP);

        toggle.setText(Lang.t(run ? "focus.stop" : "focus.start"));
        toggle.setFill(run ? UI.PINK : UI.GREEN);

        int total = run ? focus.getTotalSeconds() : minutes * 60;
        int elapsed = run ? total - shown : 0;
        int pct = total > 0 ? Math.round(elapsed * 100f / total) : 0;
        bar.set(elapsed, Math.max(1, total), run ? pct + "%" : "");
        count.setText(Lang.t("focus.done.count", stats.getFocusDone()));
    }
}