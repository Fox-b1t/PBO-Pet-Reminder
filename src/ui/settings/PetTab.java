package ui.settings;

import game.Stats;
import ui.widget.PixelBar;
import ui.widget.PixelButton;
import ui.widget.PixelCard;
import ui.widget.PixelChip;
import ui.widget.PixelField;
import ui.widget.PixelLabel;
import ui.widget.PixelSwitch;
import ui.widget.WrapLayout;
import app.Lang;
import pet.Pet;
import pet.Pets;
import reminder.ReminderManager;
import ui.PetWindow;
import ui.UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.ArrayList;
import java.util.List;

// tab "Teman": kondisi pet (kenyang, energi, mood), pilih jenis pet, nama, ukuran, jalan-jalan, jangan ganggu, dan bahasa
public class PetTab extends JPanel {

    private static final int[] SIZE_SCALES = {3, 4, 6};
    private static final String[] SIZE_KEYS = {"size.s", "size.m", "size.l"};

    private final PetWindow pw;
    private final Stats stats;
    private final ReminderManager manager;
    private final Runnable save;
    private final Runnable onChanged;

    // true saat UI sedang diisi dari data, supaya listener tidak ikut menyimpan
    private boolean updating = false;

    private final List<PetCard> cards = new ArrayList<>();
    private final PixelField nameField = new PixelField("", 14);
    private final PixelChip[] sizeChips = new PixelChip[SIZE_SCALES.length];
    private final PixelChip langId = new PixelChip(Lang.t("lang.id"));
    private final PixelChip langEn = new PixelChip(Lang.t("lang.en"));
    private final PixelSwitch walkSwitch = new PixelSwitch(true);
    // kartu kondisi
    private final PixelLabel statusTitle = new PixelLabel("", 16f, UI.YELLOW);
    private final PixelLabel statusText = PixelLabel.body("", 24f, UI.CREAM);
    private final PixelBar moodBar = new PixelBar(UI.PINK);
    private final PixelBar hungerBar = new PixelBar(UI.YELLOW);
    private final PixelBar energyBar = new PixelBar(UI.BLUE);
    private final PixelSwitch dndSwitch = new PixelSwitch(false);

    /**
     * @param save      menyimpan semua data ke file
     * @param onChanged memberi tahu jendela pengaturan bahwa data pet berubah (header ikut diperbarui)
     */
    public PetTab(PetWindow pw, ReminderManager manager, Stats stats, Runnable save, Runnable onChanged) {
        super(new BorderLayout(0, 12));
        this.pw = pw;
        this.manager = manager;
        this.stats = stats;
        this.save = save;
        this.onChanged = onChanged;
        setOpaque(false);
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(buildStatus(), BorderLayout.NORTH);
        top.add(buildPicker(), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
    }

    // kartu kondisi: tiga bar kebutuhan, kalimat saran, dan tombol rawat pet
    private JPanel buildStatus() {
        PixelCard card = new PixelCard(UI.PANEL);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(UI.pad(14));

        JPanel head = new JPanel(new BorderLayout(0, 2));
        head.setOpaque(false);
        head.add(statusTitle, BorderLayout.NORTH);
        head.add(statusText, BorderLayout.CENTER);
        card.add(head, BorderLayout.NORTH);

        JPanel bars = new JPanel(new GridLayout(1, 3, 10, 0));
        bars.setOpaque(false);
        bars.add(moodBar);
        bars.add(hungerBar);
        bars.add(energyBar);
        card.add(bars, BorderLayout.CENTER);

        PixelButton feed = new PixelButton(Lang.t("feed.btn", Stats.SNACK_PRICE), UI.YELLOW).uniform().minWidth(170);
        feed.addActionListener(e -> { if (pw.feed(stats)) { save.run(); onChanged.run(); } });
        PixelButton play = new PixelButton(Lang.t("play.btn"), UI.GREEN).uniform().minWidth(170);
        play.addActionListener(e -> { pw.play(); onChanged.run(); });
        JPanel btns = new JPanel(new WrapLayout(FlowLayout.LEFT, 12, 4));
        btns.setOpaque(false);
        btns.add(feed);
        btns.add(play);
        card.add(btns, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildPicker() {
        JPanel pick = new JPanel(new BorderLayout(0, 8));
        pick.setOpaque(false);
        pick.add(new PixelLabel(Lang.t("pet.choose"), 16f, UI.CREAM), BorderLayout.NORTH);
        JPanel row = new JPanel(new WrapLayout(FlowLayout.LEFT, 14, 10));
        row.setOpaque(false);
        for (String key : Pets.KEYS) {
            PetCard c = new PetCard(key);
            c.addActionListener(e -> {
                if (updating) return;
                pw.changeSpecies(key);
                onChanged.run();
                save.run();
            });
            cards.add(c);
            row.add(c);
        }
        pick.add(row, BorderLayout.CENTER);
        return pick;
    }

    private JPanel buildForm() {
        PixelCard form = new PixelCard(UI.PANEL);
        form.setLayout(new GridBagLayout());
        form.setBorder(UI.pad(16));

        ButtonGroup sg = new ButtonGroup();
        JPanel sizeRow = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        sizeRow.setOpaque(false);
        for (int i = 0; i < sizeChips.length; i++) {
            final int idx = i;
            sizeChips[i] = new PixelChip(Lang.t(SIZE_KEYS[i]));
            sizeChips[i].addActionListener(e -> {
                if (updating) return;
                pw.getPet().setScale(SIZE_SCALES[idx]);
                pw.refreshSize();
                save.run();
            });
            sg.add(sizeChips[i]);
            sizeRow.add(sizeChips[i]);
        }

        ButtonGroup lg = new ButtonGroup();
        lg.add(langId);
        lg.add(langEn);
        langId.addActionListener(e -> { if (!updating) { Lang.set(Lang.L.ID); save.run(); } });
        langEn.addActionListener(e -> { if (!updating) { Lang.set(Lang.L.EN); save.run(); } });
        JPanel langRow = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        langRow.setOpaque(false);
        langRow.add(langId);
        langRow.add(langEn);

        addRow(form, 0, Lang.t("form.name"), nameField);
        addRow(form, 1, Lang.t("form.size"), sizeRow);
        addRow(form, 2, Lang.t("form.walk"), walkSwitch);
        addRow(form, 3, Lang.t("form.dnd"), dndSwitch);
        addRow(form, 4, Lang.t("form.lang"), langRow);

        PixelButton summon = new PixelButton(Lang.t("btn.summon"), UI.YELLOW);
        summon.addActionListener(e -> pw.summon());
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 5; gc.gridwidth = 2; gc.anchor = GridBagConstraints.WEST; gc.insets = new Insets(14, 4, 0, 4);
        form.add(summon, gc);

        Runnable applyName = () -> {
            if (updating) return;
            pw.getPet().setName(nameField.getText());
            nameField.setText(pw.getPet().getName());
            save.run();
            onChanged.run();
        };
        nameField.addActionListener(e -> applyName.run());
        nameField.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { applyName.run(); }
        });
        walkSwitch.addActionListener(e -> {
            if (updating) return;
            pw.setWalkEnabled(walkSwitch.isSelected());
            save.run();
        });
        dndSwitch.addActionListener(e -> {
            if (updating) return;
            manager.setDoNotDisturb(dndSwitch.isSelected());
            save.run();
        });

        JPanel formWrap = new JPanel(new BorderLayout());
        formWrap.setOpaque(false);
        formWrap.add(form, BorderLayout.NORTH);
        return formWrap;
    }

    private static void addRow(JPanel form, int row, String label, JComponent comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(7, 4, 7, 16);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        form.add(new PixelLabel(label, 16f, UI.MUTED), c);
        c.gridx = 1;
        c.weightx = 1;
        form.add(comp, c);
    }

    // isi ulang semua kontrol dari kondisi pet dan pengaturan terbaru
    public void refresh() {
        updating = true;
        Pet p = pw.getPet();
        statusTitle.setText(Lang.t("status.title", p.getName().toUpperCase()));
        statusText.setText(Lang.t(p.isHungry() ? "status.hungry" : p.isSleepy() ? "status.sleepy"
                : p.getHappiness() < 30 ? "status.sad" : "status.good"));
        moodBar.set(p.getHappiness(), 100, Lang.t("bar.mood", p.getHappiness()));
        hungerBar.set(100 - p.getHunger(), 100, Lang.t("bar.hunger", 100 - p.getHunger()));
        energyBar.set(p.getEnergy(), 100, Lang.t("bar.energy", p.getEnergy()));
        if (!nameField.hasFocus()) nameField.setText(p.getName());
        for (PetCard c : cards) c.setSelected(c.getKey().equals(p.getKey()));
        for (int i = 0; i < SIZE_SCALES.length; i++) sizeChips[i].setSelected(SIZE_SCALES[i] == p.getScale());
        langId.setSelected(Lang.isId());
        langEn.setSelected(!Lang.isId());
        walkSwitch.setSelected(pw.isWalkEnabled());
        dndSwitch.setSelected(manager.isDoNotDisturb());
        updating = false;
    }

    // animasi kartu pet
    public void tick(int frame) {
        for (PetCard c : cards) c.setFrame(frame);
    }
}
