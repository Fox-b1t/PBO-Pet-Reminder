package ui.settings;

import ui.widget.PixelButton;
import ui.widget.PixelLabel;
import ui.widget.WrapLayout;
import app.Lang;
import app.Main;
import reminder.Reminder;
import reminder.ReminderManager;
import ui.ReminderDialog;
import ui.UI;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// tab "Quest": daftar reminder dengan tombol tambah, edit, hapus, dan kembalikan ke bawaan
public class QuestTab extends JPanel {

    private final ReminderManager manager;
    private final Runnable save;
    private final JPanel questList = new JPanel();
    private final PixelLabel summary = PixelLabel.body("", 22f, UI.MUTED);
    private final List<QuestRow> rows = new ArrayList<>();

    public QuestTab(ReminderManager manager, Runnable save) {
        super(new BorderLayout(0, 10));
        this.manager = manager;
        this.save = save;
        setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel titles = new JPanel(new BorderLayout(0, 2));
        titles.setOpaque(false);
        titles.add(new PixelLabel(Lang.t("quests.title"), 16f, UI.CREAM), BorderLayout.NORTH);
        titles.add(summary, BorderLayout.CENTER);
        top.add(titles, BorderLayout.NORTH);
        PixelButton add = new PixelButton(Lang.t("quests.add"), UI.GREEN);
        PixelButton reset = new PixelButton(Lang.t("quests.reset"), UI.PINK);
        add.addActionListener(e -> addNew());
        reset.addActionListener(e -> resetDefaults());
        JPanel btns = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 8));
        btns.setOpaque(false);
        btns.add(add);
        btns.add(reset);
        top.add(btns, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        questList.setOpaque(false);
        questList.setLayout(new BoxLayout(questList, BoxLayout.Y_AXIS));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(questList, BorderLayout.NORTH);
        add(holder, BorderLayout.CENTER);
    }

    // susun ulang daftar quest dari ReminderManager
    public void refresh() {
        questList.removeAll();
        rows.clear();
        List<Reminder> all = manager.getReminders();
        for (int i = 0; i < all.size(); i++) {
            final int index = i;
            QuestRow row = new QuestRow(all.get(i),
                    () -> { save.run(); refresh(); },
                    () -> edit(index),
                    () -> delete(index));
            rows.add(row);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            questList.add(row);
            questList.add(Box.createVerticalStrut(10));
        }
        if (all.isEmpty()) questList.add(PixelLabel.body(Lang.t("quests.empty"), 24f, UI.MUTED));
        updateSummary();
        questList.revalidate();
        questList.repaint();
    }

    // perbarui teks "muncul dalam ..." tiap baris
    public void updateTimes() {
        updateSummary();
        for (QuestRow r : rows) r.updateMeta();
    }

    // ringkasan di bawah judul: jumlah quest aktif dan quest berikutnya
    private void updateSummary() {
        Reminder next = manager.findNext(java.time.LocalDateTime.now());
        int n = manager.countEnabled();
        summary.setText(next == null ? Lang.t("quests.summary", n)
                : Lang.t("quests.summary.next", n, next.getBaseMessage()));
    }

    private void addNew() {
        Reminder r = ReminderDialog.show(this, null);
        if (r == null) return;
        manager.add(r);
        refresh();
        save.run();
    }

    private void edit(int i) {
        Reminder r = ReminderDialog.show(this, manager.getReminders().get(i));
        if (r == null) return;
        manager.replace(i, r);
        refresh();
        save.run();
    }

    private void delete(int i) {
        if (!UI.confirm(this, Lang.t("quest.delete.title"), Lang.t("quest.delete"))) return;
        manager.remove(manager.getReminders().get(i));
        refresh();
        save.run();
    }

    private void resetDefaults() {
        if (!UI.confirm(this, Lang.t("quest.reset.title"), Lang.t("quest.reset.msg"))) return;
        manager.clear();
        Main.defaultReminders().forEach(manager::add);
        refresh();
        save.run();
    }
}
