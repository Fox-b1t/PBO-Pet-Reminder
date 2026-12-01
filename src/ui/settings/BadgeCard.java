package ui.settings;

import app.Lang;
import game.Badges;
import game.Stats;
import ui.UI;

import javax.swing.*;
import java.awt.*;

// kartu lencana: ikon pixel 8-bit per kategori, terbuka = berwarna, terkunci = abu-abu + progres
public class BadgeCard extends JComponent {

    private final Badges.Badge b;
    private final Stats stats;

    public BadgeCard(Badges.Badge b, Stats stats) {
        this.b = b;
        this.stats = stats;
        setPreferredSize(new Dimension(270, 128));
    }

    private void drawBadgeIcon(Graphics2D g, int ox, int oy, boolean unlocked) {
        int s = 4; // 12 * 4 = 48px
        UI.box(g, ox - 5, oy - 5, 58, 58, 2, UI.INK, unlocked ? UI.BG : UI.PANEL2);
        String[] spr = BadgeSprites.spriteFor(b.icon);
        for (int r = 0; r < spr.length; r++) {
            String row = spr[r];
            for (int col = 0; col < row.length(); col++) {
                char ch = row.charAt(col);
                if (ch == '.') continue;
                Color c;
                if (!unlocked) {
                    c = (ch == 'K') ? UI.INK : (ch == 'W' || ch == 'Y' ? UI.MUTED : UI.PANEL);
                } else {
                    switch (ch) {
                        case 'K': c = UI.INK; break;
                        case 'W': c = UI.CREAM; break;
                        case 'Y': c = (b.icon == Badges.Icon.QUEST || b.icon == Badges.Icon.STREAK || b.icon == Badges.Icon.COIN || b.icon == Badges.Icon.LEVEL || b.icon == Badges.Icon.FOCUS || b.icon == Badges.Icon.MONSTER) ? UI.YELLOW : b.color; break;
                        case 'O': c = new Color(0xFF7B00); break;
                        case 'R': c = new Color(0xFF2A54); break;
                        case 'B': c = b.color; break;
                        default:  c = b.color; break;
                    }
                }
                g.setColor(c);
                g.fillRect(ox + col * s, oy + r * s, s, s);
            }
        }
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        UI.hints(g);
        boolean on = b.isUnlocked(stats);
        int w = getWidth() - 4, h = getHeight() - 4;
        UI.box(g, 4, 4, w, h, UI.U, UI.INK, UI.INK);
        UI.box(g, 0, 0, w, h, UI.U, on ? b.color : UI.INK, on ? UI.PANEL2 : UI.PANEL);

        drawBadgeIcon(g, 18, (h - 48) / 2, on);

        // teks
        int tx = 18 + 56 + 14;
        g.setFont(UI.font(15f));
        g.setColor(on ? UI.YELLOW : UI.MUTED);
        g.drawString(b.getName().toUpperCase(), tx, 30);
        g.setFont(UI.body(20f));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(on ? UI.CREAM : UI.MUTED);
        String d = b.getDescription();
        int maxW = w - tx - 12;
        int y = 52;
        StringBuilder line = new StringBuilder();
        for (String word : d.split(" ")) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(test) > maxW && line.length() > 0) {
                g.drawString(line.toString(), tx, y);
                y += fm.getHeight() - 3;
                line = new StringBuilder(word);
            } else line = new StringBuilder(test);
        }
        g.drawString(line.toString(), tx, y);

        // progress bar rapi di bawah
        if (!on && b.hasProgress()) {
            String prog = b.getProgress(stats);
            if (prog != null) {
                int barX = tx, barW = maxW - 4, barH = 10, barY = h - 18;
                g.setFont(UI.body(18f));
                FontMetrics fm2 = g.getFontMetrics();
                g.setColor(UI.CREAM);
                g.drawString(prog, barX + barW - fm2.stringWidth(prog), barY - 4);

                UI.box(g, barX, barY, barW, barH, 2, UI.INK, UI.BG);
                String[] parts = prog.split("/");
                if (parts.length == 2) {
                    try {
                        int cur = Integer.parseInt(parts[0].trim().replaceAll("[^0-9]", ""));
                        int max = Integer.parseInt(parts[1].trim().replaceAll("[^0-9]", ""));
                        int filled = Math.min(barW - 4, (int) ((barW - 4) * Math.min(1.0, (double) cur / Math.max(1, max))));
                        g.setColor(b.color);
                        if (filled > 0) g.fillRect(barX + 2, barY + 2, filled, barH - 4);
                    } catch (NumberFormatException ignored) { }
                }
            }
        }

        if (on) {
            g.setFont(UI.body(20f));
            String label = Lang.isId() ? "TERBUKA!" : "UNLOCKED!";
            g.setColor(UI.GREEN);
            g.drawString(label, tx, h - 14);
        }

        g.dispose();
    }
}
