package ui.settings;

import pet.Pet;
import ui.PetWindow;
import ui.UI;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;

// diorama pixel di atas jendela pengaturan: langit mengikuti jam asli, pet berjalan dan beraksi di dalamnya
public class SceneView extends JComponent {

    private final PetWindow pw;
    private String nextText = "";
    private int frame = 0;
    private double petX = 120;
    private boolean facing = true;
    private Pet.Pose lastPose = Pet.Pose.STAND;

    public SceneView(PetWindow pw) {
        this.pw = pw;
        setPreferredSize(new Dimension(400, 210));
        setMinimumSize(new Dimension(300, 210));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));
    }

    // teks "quest berikutnya" di pojok kiri atas
    public void setNextText(String text) { nextText = text; }

    // dipanggil tiap 150 ms: maju satu frame animasi dan gerakkan pet kalau sedang berjalan
    public void tick() {
        frame++;
        Pet.Pose pose = pw.getPose();
        if (pose == Pet.Pose.WALK && lastPose != Pet.Pose.WALK) facing = pw.isFacingRight();
        lastPose = pose;
        if (pose == Pet.Pose.WALK) {
            petX += facing ? 8 : -8;
            int max = Math.max(60, getWidth() - 130);
            if (petX > max) { petX = max; facing = false; }
            if (petX < 30) { petX = 30; facing = true; }
        }
    }

    private int[] sky(double t) {
        if (t >= 7 && t < 16) return new int[]{0x5BB8F5, 0x74C4F7, 0x8ED0F9, 0xA9DCFB, 0xC4E8FD, 0xDDF3FE};
        if ((t >= 16 && t < 18.5) || (t >= 5 && t < 7))
            return new int[]{0x3D3A7A, 0x7B4B94, 0xC1568A, 0xF2785C, 0xF9A65D, 0xFFD08A};
        return new int[]{0x0B0A24, 0x11103A, 0x181650, 0x1F1E63, 0x2A2878, 0x34328A};
    }

    private void disc(Graphics2D g, int cx, int cy, int u, Color c) {
        int[] wd = {2, 4, 6, 6, 4, 2};
        g.setColor(c);
        for (int i = 0; i < wd.length; i++)
            g.fillRect(cx - wd[i] * u / 2, cy - 3 * u + i * u, wd[i] * u, u);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        UI.hints(g);
        int W = getWidth() - 4, H = getHeight() - 4;       // sisakan ruang bayangan
        int U = UI.U;
        g.setColor(UI.INK);
        g.fillRect(4 + U, 4, W - 2 * U, H);
        g.fillRect(4, 4 + U, W, H - 2 * U);

        Shape oldClip = g.getClip();
        g.setClip(U, U, W - 2 * U, H - 2 * U);
        LocalTime now = LocalTime.now();
        double t = now.getHour() + now.getMinute() / 60.0;
        boolean night = !(t >= 5 && t < 18.5);
        boolean dusk = (t >= 16 && t < 18.5) || (t >= 5 && t < 7);
        int groundTop = H - 52;

        // langit
        int[] bands = sky(t);
        int bh = groundTop / bands.length + 1;
        for (int i = 0; i < bands.length; i++) { g.setColor(new Color(bands[i])); g.fillRect(0, i * bh, W, bh); }

        // bintang
        if (night || dusk) {
            for (int i = 0; i < 28; i++) {
                int sx = (i * 97 + 31) % Math.max(1, W), sy = (i * 53 + 11) % Math.max(1, groundTop - 40);
                boolean on = (frame + i) % 8 < 5;
                g.setColor(on ? new Color(0xFFF6E0) : new Color(0x7A86B8));
                g.fillRect(sx, sy, i % 3 == 0 ? 6 : 3, i % 3 == 0 ? 6 : 3);
            }
        }
        // matahari / bulan
        double sunT = ((t - 6 + 24) % 24) / 12.0;      // 0..1 untuk siang
        if (t >= 6 && t < 18) {
            int sx = (int) (W * (0.1 + 0.8 * sunT)), sy = (int) (groundTop * 0.75 - Math.sin(Math.PI * sunT) * groundTop * 0.55);
            disc(g, sx, sy, 7, new Color(0xFFB703));
            disc(g, sx, sy, 5, new Color(0xFFD23F));
        } else {
            double mt = ((t - 18 + 24) % 24) / 12.0;
            int mx = (int) (W * (0.1 + 0.8 * mt)), my = (int) (groundTop * 0.75 - Math.sin(Math.PI * mt) * groundTop * 0.55);
            disc(g, mx, my, 6, new Color(0xFFF6E0));
            g.setColor(new Color(0xD9D2B8));
            g.fillRect(mx - 9, my - 6, 6, 6);
            g.fillRect(mx + 3, my + 3, 6, 6);
        }
        // awan
        Color cloud = night ? new Color(0x34488A) : dusk ? new Color(0xFFD9C8) : Color.WHITE;
        for (int i = 0; i < 3; i++) {
            int cx = (int) (((frame * 3L + i * 260) % (W + 200)) - 100);
            int cy = 30 + i * 22;
            g.setColor(cloud);
            g.fillRect(cx + 12, cy, 24, 8);
            g.fillRect(cx + 4, cy + 8, 40, 8);
            g.fillRect(cx, cy + 16, 52, 8);
        }
        // bukit
        g.setColor(new Color(night ? 0x1C2B4A : dusk ? 0x4A6B6E : 0x58B97C));
        for (int x = 0; x < W; x += 24) {
            int h = 18 + (int) (Math.round((Math.sin(x / 70.0) + Math.sin(x / 33.0 + 1)) * 4) * 4) / 1 + 14;
            g.fillRect(x, groundTop - h, 24, h);
        }
        // tanah
        g.setColor(new Color(night ? 0x2E7D4F : 0x4CC26B));
        g.fillRect(0, groundTop, W, 10);
        g.setColor(new Color(night ? 0x4A3322 : 0x8A5A32));
        g.fillRect(0, groundTop + 10, W, H - groundTop);
        g.setColor(new Color(night ? 0x3A281B : 0x6E4624));
        for (int x = 0; x < W; x += 36) for (int y = groundTop + 18; y < H; y += 18)
            g.fillRect(x + ((y / 18) % 2) * 18, y, 6, 6);
        // dekorasi: pohon & bunga
        int tx = Math.max(24, W - 90);
        g.setColor(new Color(0x7A4B25)); g.fillRect(tx + 18, groundTop - 40, 12, 40);
        g.setColor(new Color(night ? 0x1F6B43 : 0x2E9E5B));
        g.fillRect(tx, groundTop - 72, 48, 16); g.fillRect(tx + 6, groundTop - 88, 36, 16); g.fillRect(tx - 6, groundTop - 56, 60, 16);
        for (int fx : new int[]{W / 3 + 40, W / 2 + 130, 18}) {
            g.setColor(new Color(0x2E9E5B)); g.fillRect(fx + 3, groundTop - 10, 3, 12);
            g.setColor(new Color(0xFF6B9D)); g.fillRect(fx - 3, groundTop - 19, 15, 9);
            g.setColor(new Color(0xFFD23F)); g.fillRect(fx + 3, groundTop - 16, 3, 3);
        }

        // pet
        Pet p = pw.getPet();
        double k = 96.0 / p.getSize();
        Pet.Pose pose = pw.getPose();
        if (pose == Pet.Pose.FALL) pose = Pet.Pose.STAND;
        int jump = pose == Pet.Pose.JUMP ? (int) (p.jumpOffset(pw.getPoseT()) * k) : 0;
        int px = (int) petX, py = groundTop - 96 + 8 - jump;
        g.setColor(new Color(0, 0, 0, 70));
        g.fillRect(px + 14, groundTop + 4, 68, 6);
        Graphics2D pg = (Graphics2D) g.create();
        pg.translate(px, py);
        if (!facing) { pg.translate(96, 0); pg.scale(-1, 1); }
        pg.scale(k, k);
        p.draw(pg, pose, pw.getFrame(), pw.getPoseT());
        p.drawAccessory(pg, pose, pw.getFrame(), pw.getPoseT());
        pg.dispose();
        // nama
        g.setFont(UI.font(16f));
        FontMetrics fm = g.getFontMetrics();
        String name = p.getName().toUpperCase();
        int nw = fm.stringWidth(name) + 16;
        int ny = Math.max(44, py + (int) (p.getTopOffset() * k) - 30);
        UI.box(g, px + 48 - nw / 2, ny, nw, 24, 3, UI.INK, UI.CREAM);
        g.setColor(UI.INK);
        g.drawString(name, px + 48 - nw / 2 + 8, ny + (24 - fm.getHeight()) / 2 + fm.getAscent());

        // info di pojok
        g.setFont(UI.body(22f));
        fm = g.getFontMetrics();
        String clock = String.format("%02d:%02d", now.getHour(), now.getMinute());
        int cw = fm.stringWidth(clock) + 16;
        UI.box(g, W - cw - 12, 10, cw, 28, 3, UI.INK, UI.PANEL);
        g.setColor(UI.CREAM);
        g.drawString(clock, W - cw - 4, 10 + (28 - fm.getHeight()) / 2 + fm.getAscent());
        if (nextText != null && !nextText.isEmpty()) {
            int maxW = Math.max(120, W - cw - 50);
            String shown = nextText;
            while (fm.stringWidth(shown) > maxW - 16 && shown.length() > 4) shown = shown.substring(0, shown.length() - 2);
            if (!shown.equals(nextText)) shown += "..";
            int bw = fm.stringWidth(shown) + 16;
            UI.box(g, 12, 10, bw, 28, 3, UI.INK, UI.PANEL);
            g.setColor(UI.CREAM);
            g.drawString(shown, 20, 10 + (28 - fm.getHeight()) / 2 + fm.getAscent());
        }

        // bingkai pixel
        g.setClip(oldClip);
        g.setColor(UI.INK);
        g.fillRect(0, 0, W, U); g.fillRect(0, H - U, W, U);
        g.fillRect(0, 0, U, H); g.fillRect(W - U, 0, U, H);
        g.setColor(UI.BG);
        g.fillRect(0, 0, U, U); g.fillRect(W - U, 0, U, U); g.fillRect(0, H - U, U, U); g.fillRect(W - U, H - U, U, U);
        g.setColor(UI.INK);
        g.fillRect(U, U, U, U); g.fillRect(W - 2 * U, U, U, U); g.fillRect(U, H - 2 * U, U, U); g.fillRect(W - 2 * U, H - 2 * U, U, U);
        g.dispose();
    }
}
