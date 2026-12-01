package ui;

import ui.widget.PixelButton;
import app.Lang;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Speech bubble bergaya pixel. Ukurannya mengikuti panjang pesan:
 * pesan pendek = bubble kecil, pesan panjang = otomatis turun baris.
 * Muncul dengan animasi (memudar masuk + naik sedikit). Bubble pengingat punya judul
 * "PENGINGAT" dan bar hitung mundur, jadi kelihatan beda dari obrolan biasa.
 */
public class Bubble extends JWindow {

    private static final int U = 3;               // tebal border
    private static final int TAIL = 3 * U;        // tinggi ekor
    private static final int PAD = 10;
    private static final int MAX_TEXT_W = 280;
    private static final float FONT = 24f;
    private static final Color BORDER = new Color(0x0B0F24);
    private static final Color FILL = new Color(0xFFF1E8);
    private static final int HEADER = 26;         // tinggi judul bubble pengingat
    private static final int COUNTDOWN = 6;       // tinggi bar hitung mundur
    private static final int ANIM_MS = 180;       // lama animasi muncul
    private static final int RISE = 10;           // bubble naik 10 px saat muncul

    private final PixelButton doneBtn = new PixelButton("OKE", UI.GREEN).small();
    private final PixelButton snoozeBtn = new PixelButton("NANTI", UI.YELLOW).small();
    private final BubblePanel body = new BubblePanel();
    private final Timer hideTimer;

    private List<String> lines = new ArrayList<>();
    private int boxW, boxH, lineH, ascent;
    private int tailX = 30;
    private Runnable onDone, onSnooze, onTimeout;

    // animasi & hitung mundur
    private final Timer anim;
    private long shownAt, showMillis;
    private float alpha = 1f;
    private int rise = 0;
    private boolean reminder = false;
    private Rectangle lastPet;

    public Bubble() {
        setAlwaysOnTop(true);
        setFocusableWindowState(false);          // jangan curi fokus dari app lain
        setBackground(new Color(0, 0, 0, 0));
        body.setOpaque(false);
        body.setLayout(null);
        body.add(doneBtn);
        body.add(snoozeBtn);
        setContentPane(body);

        anim = new Timer(30, e -> animTick());
        hideTimer = new Timer(5000, e -> timeout());
        hideTimer.setRepeats(false);
        doneBtn.addActionListener(e -> { Runnable r = onDone; hideBubble(); if (r != null) r.run(); });
        snoozeBtn.addActionListener(e -> { Runnable r = onSnooze; hideBubble(); if (r != null) r.run(); });
    }

    public boolean isSticky() { return isVisible() && onDone != null; }

    public void display(String text, Rectangle petBounds, int millis, Runnable done, Runnable snooze) {
        display(text, petBounds, millis, done, snooze, null);
    }

    public void display(String text, Rectangle petBounds, int millis, Runnable done, Runnable snooze, Runnable timeout) {
        display(text, petBounds, millis, Lang.t("bubble.done"), Lang.t("bubble.later"), done, snooze, timeout);
    }

    public void display(String text, Rectangle petBounds, int millis, String doneText, String snoozeText,
                        Runnable done, Runnable snooze, Runnable timeout) {
        onDone = done;
        onSnooze = snooze;
        onTimeout = timeout;
        millis = Math.max(millis, 1800 + text.length() * 60);   // teks panjang = tampil lebih lama

        FontMetrics fm = measure(UI.body(FONT));
        lineH = fm.getHeight() + 2;
        ascent = fm.getAscent();
        lines = wrap(text, fm, MAX_TEXT_W);
        int textW = 0;
        for (String l : lines) textW = Math.max(textW, fm.stringWidth(l));
        int textH = lines.size() * lineH;

        boolean btn = done != null;
        reminder = btn;
        int header = btn ? HEADER : 0;
        int footer = btn ? COUNTDOWN + 4 : 0;
        doneBtn.setText(doneText);
        snoozeBtn.setText(snoozeText);
        Dimension d1 = doneBtn.getPreferredSize(), d2 = snoozeBtn.getPreferredSize();
        int btnW = btn ? (snooze != null ? d1.width + 8 + d2.width : d1.width) : 0;
        int btnH = btn ? d1.height : 0;

        int innerW = Math.max(textW, btnW) + 6;          // cadangan supaya huruf terakhir tidak terpotong
        boxW = innerW + 2 * (PAD + U);
        if (btn) innerW = Math.max(innerW, measure(UI.font(14f)).stringWidth(Lang.t("bubble.reminder")) + 40);
        boxW = innerW + 2 * (PAD + U);
        boxH = header + textH + (btn ? btnH + 8 : 0) + footer + 2 * (PAD + U);
        setSize(boxW, boxH + TAIL);

        doneBtn.setVisible(btn);
        snoozeBtn.setVisible(btn && snooze != null);
        if (btn) {
            int by = U + header + PAD + textH + 8;
            int bx = (boxW - btnW) / 2;
            doneBtn.setBounds(bx, by, d1.width, d1.height);
            if (snooze != null) snoozeBtn.setBounds(bx + d1.width + 8, by, d2.width, d2.height);
        }
        boolean wasVisible = isVisible();
        shownAt = System.currentTimeMillis();
        showMillis = millis;
        if (!wasVisible) { alpha = 0f; rise = RISE; }    // baru muncul: mulai animasi
        follow(petBounds);
        setVisible(true);
        anim.start();
        body.repaint();
        hideTimer.setInitialDelay(millis);
        hideTimer.restart();
    }

    public void hideBubble() {
        hideTimer.stop();
        anim.stop();
        setVisible(false);
        onDone = null;
        onSnooze = null;
        onTimeout = null;
    }

    private void timeout() {
        Runnable r = isSticky() ? onTimeout : null;
        hideBubble();
        if (r != null) r.run();
    }

    // langkah animasi: memudar masuk + naik, lalu menggambar ulang bar hitung mundur
    private void animTick() {
        long t = System.currentTimeMillis() - shownAt;
        float p = Math.min(1f, t / (float) ANIM_MS);
        float eased = 1f - (1f - p) * (1f - p);        // ease-out: cepat lalu melambat
        alpha = eased;
        rise = Math.round(RISE * (1f - eased));
        if (lastPet != null) follow(lastPet);
        body.repaint();
        if (p >= 1f && !reminder) anim.stop();         // obrolan biasa: animasi selesai, berhenti
    }

    // posisikan bubble tepat di atas pet
    public void follow(Rectangle pet) {
        lastPet = pet;
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int cx = pet.x + pet.width / 2;
        int x = Math.max(area.x, Math.min(cx - boxW / 2, area.x + area.width - getWidth()));
        int y = Math.max(area.y, pet.y - getHeight() + 6) + rise;
        int nt = cx - x - 3 * U;
        if (x != getX() || y != getY() || nt != tailX) {
            tailX = nt;
            setLocation(x, y);
            body.repaint();
        }
    }

    // fontMetrics dengan pengaturan render yang sama persis dengan saat menggambar
    private static FontMetrics measure(Font f) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        UI.hints(g);
        FontMetrics fm = g.getFontMetrics(f);
        g.dispose();
        return fm;
    }

    private static List<String> wrap(String text, FontMetrics fm, int maxW) {
        List<String> out = new ArrayList<>();
        for (String para : text.split("\n")) {
            StringBuilder line = new StringBuilder();
            for (String word : para.split(" ")) {
                String test = line.length() == 0 ? word : line + " " + word;
                if (fm.stringWidth(test) > maxW && line.length() > 0) {
                    out.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(test);
                }
            }
            out.add(line.toString());
        }
        return out;
    }

    private class BubblePanel extends JPanel {
        // transparansi animasi juga berlaku untuk tombol di dalam bubble
        @Override public void paint(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setComposite(AlphaComposite.SrcOver.derive(alpha));
            super.paint(g);
            g.dispose();
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setComposite(AlphaComposite.Clear);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setComposite(AlphaComposite.SrcOver.derive(alpha));
            UI.hints(g);

            UI.box(g, 0, 0, boxW, boxH, U, BORDER, FILL);

            // ekor bertingkat (pixel)
            int tx = Math.max(U, Math.min(boxW - 7 * U, tailX));
            g.setColor(FILL);
            g.fillRect(tx + U, boxH - U, 4 * U, U);           // buka garis border di pangkal ekor
            g.setColor(BORDER);
            g.fillRect(tx, boxH, 6 * U, U);
            g.fillRect(tx + U, boxH + U, 4 * U, U);
            g.fillRect(tx + 2 * U, boxH + 2 * U, 2 * U, U);
            g.setColor(FILL);
            g.fillRect(tx + U, boxH, 4 * U, U);
            g.fillRect(tx + 2 * U, boxH + U, 2 * U, U);

            int header = reminder ? HEADER : 0;
            if (reminder) drawHeader(g);

            g.setFont(UI.body(FONT));
            g.setColor(BORDER);
            for (int i = 0; i < lines.size(); i++)
                g.drawString(lines.get(i), U + PAD, U + header + PAD + i * lineH + ascent);

            if (reminder) drawCountdown(g);
            g.dispose();
        }
            // judul "PENGINGAT" dengan ikon lonceng pixel di strip kuning
        private void drawHeader(Graphics2D g) {
            g.setColor(UI.YELLOW);
            g.fillRect(2 * U, 2 * U, boxW - 4 * U, HEADER - U);
            g.setColor(BORDER);
            g.fillRect(2 * U, HEADER + U, boxW - 4 * U, U);
            int bx = 2 * U + 8, by = 2 * U + 4;            // lonceng 8x8 pixel (2 px per titik)
            String[] bell = {"...KK...", "..KYYK..", ".KYYYYK.", ".KYYYYK.", ".KYYYYK.", "KYYYYYYK", "KKKKKKKK", "...KK..."};
            for (int r = 0; r < bell.length; r++)
                for (int c = 0; c < 8; c++) {
                    char ch = bell[r].charAt(c);
                    if (ch == '.') continue;
                    g.setColor(ch == 'K' ? BORDER : FILL);
                    g.fillRect(bx + c * 2, by + r * 2, 2, 2);
                }
            g.setFont(UI.font(14f));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(BORDER);
            g.drawString(Lang.t("bubble.reminder"), bx + 24, 2 * U + (HEADER - U - fm.getHeight()) / 2 + fm.getAscent());
        }

        // bar sisa waktu: hijau, lalu kuning, lalu merah muda saat hampir habis
        private void drawCountdown(Graphics2D g) {
            float left = 1f - Math.min(1f, (System.currentTimeMillis() - shownAt) / (float) Math.max(1, showMillis));
            int x = U + PAD, w = boxW - 2 * (U + PAD), y = boxH - U - PAD / 2 - COUNTDOWN;
            g.setColor(new Color(0xE6D6C8));
            g.fillRect(x, y, w, COUNTDOWN);
            g.setColor(left > 0.5f ? UI.GREEN : left > 0.2f ? UI.YELLOW : UI.PINK);
            g.fillRect(x, y, Math.round(w * left), COUNTDOWN);
        }
    }
}
