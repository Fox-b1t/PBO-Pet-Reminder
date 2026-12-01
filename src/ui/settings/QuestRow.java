package ui.settings;

import ui.widget.PixelButton;
import ui.widget.PixelCard;
import ui.widget.PixelLabel;
import ui.widget.PixelSwitch;
import app.Lang;
import reminder.Reminder;
import ui.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;

// satu baris quest: ikon jenis, pesan, jadwal, saklar aktif, tombol edit dan hapus
public class QuestRow extends PixelCard {

    private final Reminder r;
    private final PixelLabel meta;
    private final Color tone;
    private boolean soon = false;      // muncul dalam 15 menit ke depan

    /**
     * @param onToggle dipanggil setelah saklar aktif/nonaktif diubah
     * @param onEdit   dipanggil saat tombol edit diklik
     * @param onDelete dipanggil saat tombol hapus diklik
     */
    public QuestRow(Reminder r, Runnable onToggle, Runnable onEdit, Runnable onDelete) {
        super(UI.PANEL);
        this.r = r;
        setLayout(new BorderLayout(14, 0));
        setBorder(new EmptyBorder(14, 24, 14 + UI.U, 18));

        tone = r.getKey().equals("daily") ? UI.GREEN : r.getKey().equals("interval") ? UI.BLUE
                : r.getKey().equals("deadline") ? UI.PINK : UI.PURPLE;
        String letter = r.getKey().equals("daily") ? "H" : r.getKey().equals("interval") ? "I"
                : r.getKey().equals("deadline") ? "D" : "1";
        if (!Lang.isId() && r.getKey().equals("daily")) letter = "D";
        if (!Lang.isId() && r.getKey().equals("deadline")) letter = "!";
        add(new IconBox(r.isEnabled() ? tone : UI.MUTED, letter), BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        PixelLabel msg = PixelLabel.body(r.getBaseMessage(), 26f, r.isEnabled() ? UI.CREAM : UI.MUTED);
        meta = PixelLabel.body("", 22f, r.isEnabled() ? tone : UI.MUTED);
        msg.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(Box.createVerticalGlue());
        text.add(msg);
        text.add(meta);
        text.add(Box.createVerticalGlue());
        add(text, BorderLayout.CENTER);

        PixelSwitch sw = new PixelSwitch(r.isEnabled());
        sw.addActionListener(e -> {
            r.setEnabled(sw.isSelected());
            onToggle.run();
        });
        PixelButton edit = new PixelButton(Lang.t("quest.edit"), UI.YELLOW).small();
        PixelButton del = new PixelButton("X", UI.PINK).small();
        edit.addActionListener(e -> onEdit.run());
        del.addActionListener(e -> onDelete.run());
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ctrl.setOpaque(false);
        ctrl.add(sw); ctrl.add(edit); ctrl.add(del);
        // GridBagLayout menaruh tombol tepat di tengah tinggi kartu (atas-bawah simetris)
        JPanel ctrlWrap = new JPanel(new GridBagLayout());
        ctrlWrap.setOpaque(false);
        ctrlWrap.add(ctrl);
        add(ctrlWrap, BorderLayout.EAST);
        updateMeta();
    }

    // perbarui teks "muncul dalam ..." (dipanggil berkala)
    public void updateMeta() {
        String s = r.getTypeLabel() + "  -  " + r.getSchedule();
        soon = false;
        if (r.isEnabled()) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime nd = r.getNextDue(now);
            if (nd != null) {
                s += "  -  " + (nd.isAfter(now.plusSeconds(30))
                        ? Lang.t("quest.due", Lang.duration(Duration.between(now, nd))) : Lang.t("quest.dueNow"));
                soon = nd.isBefore(now.plusMinutes(15));
            }
        }
        meta.setText(s);
        meta.setForeground(!r.isEnabled() ? UI.MUTED : soon ? UI.YELLOW : tone);   // hampir waktunya = kuning
        repaint();
    }

    // garis warna di sisi kiri kartu sesuai jenis quest; kuning kalau hampir waktunya
    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        int h = getHeight() - 4;
        g.setColor(!r.isEnabled() ? UI.PANEL2 : soon ? UI.YELLOW : tone);
        g.fillRect(2 * UI.U, 2 * UI.U, 5, h - 4 * UI.U);
        g.dispose();
    }

    @Override public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
