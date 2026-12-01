package ui;

import ui.widget.PixelButton;
import ui.widget.PixelCard;
import ui.widget.PixelChip;
import ui.widget.PixelField;
import ui.widget.PixelLabel;
import ui.widget.PixelStepper;
import ui.widget.WrapLayout;
import app.Lang;
import reminder.DailyReminder;
import reminder.DeadlineReminder;
import reminder.IntervalReminder;
import reminder.OnceReminder;
import reminder.Reminder;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;

// dialog bertema untuk tambah / ubah quest (reminder). Mengembalikan Reminder baru, atau null kalau batal
public final class ReminderDialog {

    private ReminderDialog() { }

    public static Reminder show(Component parent, Reminder existing) {
        return show(parent, existing, null);
    }

    // preselect: kunci jenis awal untuk quest baru ("daily", "interval", "deadline", "once")
    public static Reminder show(Component parent, Reminder existing, String preselect) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, Lang.t(existing == null ? "dlg.new" : "dlg.edit"), Dialog.ModalityType.APPLICATION_MODAL);
        Reminder[] out = new Reminder[1];

        // ----- pilihan jenis -----
        PixelChip daily = new PixelChip(Lang.t("type.daily"));
        PixelChip interval = new PixelChip(Lang.t("type.interval"));
        PixelChip deadline = new PixelChip(Lang.t("type.deadline"));
        PixelChip once = new PixelChip(Lang.t("type.once"));
        ButtonGroup group = new ButtonGroup();
        group.add(daily); group.add(interval); group.add(deadline); group.add(once);
        JPanel types = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        types.setOpaque(false);
        types.add(daily); types.add(interval); types.add(deadline); types.add(once);

        PixelField msg = new PixelField("", 24);

        // ----- parameter tiap jenis -----
        LocalDateTime now = LocalDateTime.now();
        PixelStepper dHour = new PixelStepper(0, 23, 1, true, 12, "%02d", 40);
        PixelStepper dMin = new PixelStepper(0, 59, 1, true, 0, "%02d", 40);
        PixelStepper iMin = new PixelStepper(1, 1440, 1, false, 60, "%d", 60);
        PixelStepper lDay = new PixelStepper(1, 31, 1, true, now.plusDays(1).getDayOfMonth(), "%02d", 40);
        PixelStepper lMon = new PixelStepper(1, 12, 1, true, now.plusDays(1).getMonthValue(), "%02d", 40);
        PixelStepper lYear = new PixelStepper(2026, 2040, 1, false, now.plusDays(1).getYear(), "%d", 56);
        PixelStepper lHour = new PixelStepper(0, 23, 1, true, 23, "%02d", 40);
        PixelStepper lMin = new PixelStepper(0, 59, 1, true, 59, "%02d", 40);
        PixelStepper oMin = new PixelStepper(1, 720, 1, false, 20, "%d", 60);

        CardLayout cards = new CardLayout();
        JPanel param = new JPanel(cards);
        param.setOpaque(false);
        param.add(stack(caption(Lang.t("dlg.daily")), flow(dHour, lbl(":"), dMin)), "daily");
        param.add(stack(caption(Lang.t("dlg.interval")), flow(iMin)), "interval");
        param.add(stack(caption(Lang.t("dlg.deadline.date")), flow(lDay, lbl("/"), lMon, lbl("/"), lYear),
                caption(Lang.t("dlg.deadline.time")), flow(lHour, lbl(":"), lMin)), "deadline");
        param.add(stack(caption(Lang.t("dlg.once")), flow(oMin)), "once");
        daily.addActionListener(e -> cards.show(param, "daily"));
        interval.addActionListener(e -> cards.show(param, "interval"));
        deadline.addActionListener(e -> cards.show(param, "deadline"));
        once.addActionListener(e -> cards.show(param, "once"));

        // ----- isi awal kalau mengubah -----
        daily.setSelected(true);
        String start = "daily";
        if (preselect != null && existing == null) {
            start = preselect;
            if (preselect.equals("once")) once.setSelected(true);
            else if (preselect.equals("interval")) interval.setSelected(true);
            else if (preselect.equals("deadline")) deadline.setSelected(true);
        }
        if (existing != null) {
            msg.setText(existing.getBaseMessage());
            start = existing.getKey();
            switch (start) {
                case "daily": {
                    LocalTime t = ((DailyReminder) existing).getTime();
                    dHour.setValue(t.getHour());
                    dMin.setValue(t.getMinute());
                    break;
                }
                case "interval":
                    iMin.setValue(((IntervalReminder) existing).getMinutes());
                    interval.setSelected(true);
                    break;
                case "once": {
                    long mins = java.time.Duration.between(LocalDateTime.now(), ((OnceReminder) existing).getAt()).toMinutes();
                    oMin.setValue((int) Math.max(1, mins));
                    once.setSelected(true);
                    break;
                }
                default: {
                    LocalDateTime t = ((DeadlineReminder) existing).getDeadline();
                    lDay.setValue(t.getDayOfMonth());
                    lMon.setValue(t.getMonthValue());
                    lYear.setValue(t.getYear());
                    lHour.setValue(t.getHour());
                    lMin.setValue(t.getMinute());
                    deadline.setSelected(true);
                }
            }
        }
        cards.show(param, start);

        // ----- tombol -----
        PixelButton save = new PixelButton(Lang.t("save"), UI.GREEN);
        PixelButton cancel = new PixelButton(Lang.t("cancel"), UI.PINK);
        cancel.addActionListener(e -> d.dispose());
        Runnable doSave = () -> {
            String m = msg.getText().trim();
            if (m.isEmpty()) { UI.info(d, Lang.t("dlg.empty")); return; }
            Reminder r;
            if (interval.isSelected()) {
                r = new IntervalReminder(m, iMin.getValue());
            } else if (once.isSelected()) {
                r = new OnceReminder(m, LocalDateTime.now().plusMinutes(oMin.getValue()));
            } else if (deadline.isSelected()) {
                int max = YearMonth.of(lYear.getValue(), lMon.getValue()).lengthOfMonth();
                LocalDate date = LocalDate.of(lYear.getValue(), lMon.getValue(), Math.min(lDay.getValue(), max));
                r = new DeadlineReminder(m, date.atTime(lHour.getValue(), lMin.getValue()));
            } else {
                r = new DailyReminder(m, LocalTime.of(dHour.getValue(), dMin.getValue()));
            }
            if (existing != null) r.setEnabled(existing.isEnabled());
            out[0] = r;
            d.dispose();
        };
        save.addActionListener(e -> doSave.run());
        msg.addActionListener(e -> doSave.run());

        // ----- susun -----
        PixelCard card = new PixelCard(UI.PANEL);
        card.setLayout(new GridBagLayout());
        card.setBorder(UI.pad(18));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 4);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.gridx = 0; c.gridy = 0; card.add(new PixelLabel(Lang.t("dlg.type"), 16f, UI.MUTED), c);
        c.gridx = 1; card.add(types, c);
        c.gridx = 0; c.gridy = 1; card.add(new PixelLabel(Lang.t("dlg.msg"), 16f, UI.MUTED), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; card.add(msg, c);
        c.gridx = 0; c.gridy = 2; c.fill = GridBagConstraints.NONE; card.add(new PixelLabel(Lang.t("dlg.sched"), 16f, UI.MUTED), c);
        c.gridx = 1; card.add(param, c);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; c.anchor = GridBagConstraints.EAST; c.insets = new Insets(14, 4, 0, 4);
        card.add(flow(save, cancel), c);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UI.BG);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.add(card);
        d.setContentPane(root);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
        return out[0];
    }

    private static JPanel flow(Component... comps) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        for (Component c : comps) p.add(c);
        return p;
    }

    private static JPanel stack(Component... comps) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (Component c : comps) {
            ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(c);
            p.add(Box.createVerticalStrut(6));
        }
        return p;
    }

    private static JLabel caption(String t) { return PixelLabel.body(t, 22f, UI.MUTED); }
    private static JLabel lbl(String t) { return PixelLabel.body(t, 30f, UI.CREAM); }
}
