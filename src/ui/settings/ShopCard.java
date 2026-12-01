package ui.settings;

import app.Lang;
import game.Stats;
import pet.Pet;
import pet.Pets;
import ui.UI;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

// kartu toko aksesoris dengan preview langsung pet yang sedang dipakai
public class ShopCard extends JButton {

    private final Pet.Accessory acc;
    private final Stats stats;
    private final Supplier<Pet> currentPet;
    private int frame = 0;

    public ShopCard(Pet.Accessory acc, Stats stats, Supplier<Pet> currentPet) {
        this.acc = acc;
        this.stats = stats;
        this.currentPet = currentPet;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(168, 165));
    }

    public void setFrame(int frame) { this.frame = frame; repaint(); }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        UI.hints(g);
        boolean owned = stats.hasAccessory(acc);
        boolean equipped = stats.getEquippedAccessory() == acc;
        boolean hover = getModel().isRollover();

        int w = getWidth() - 4, h = getHeight() - 4;
        UI.box(g, 4, 4, w, h, UI.U, UI.INK, UI.INK);
        Color border = equipped ? UI.GREEN : (hover ? UI.YELLOW : UI.INK);
        Color bg = equipped ? UI.PANEL2 : UI.PANEL;
        UI.box(g, 0, 0, w, h, UI.U, border, bg);

        // Preview pet saat ini memakai aksesoris ini
        Pet preview = Pets.create(currentPet.get().getKey());
        preview.setAccessory(acc);
        double k = 64.0 / preview.getSize();
        Graphics2D sg = (Graphics2D) g.create();
        sg.translate((w - 64) / 2, 16);
        sg.scale(k, k);
        preview.draw(sg, Pet.Pose.STAND, frame, frame);
        preview.drawAccessory(sg, Pet.Pose.STAND, frame, frame);
        sg.dispose();

        // Nama aksesoris
        g.setFont(UI.font(15f));
        FontMetrics fm = g.getFontMetrics();
        String name = acc.getLabel().toUpperCase();
        g.setColor(equipped ? UI.YELLOW : UI.CREAM);
        g.drawString(name, (w - fm.stringWidth(name)) / 2, 106);

        // Status / Harga
        g.setFont(UI.body(20f));
        fm = g.getFontMetrics();
        String sub;
        Color subColor;
        if (equipped) {
            sub = Lang.t("shop.equipped");
            subColor = UI.GREEN;
        } else if (owned) {
            sub = Lang.t("shop.equip");
            subColor = UI.BLUE;
        } else {
            sub = Lang.t("shop.buy", acc.price);
            subColor = stats.getCoins() >= acc.price ? UI.YELLOW : UI.MUTED;
        }
        int bw = fm.stringWidth(sub) + (owned || equipped ? 18 : 34);
        int bx = (w - bw) / 2;
        UI.box(g, bx, 118, bw, 28, 2, UI.INK, subColor);
        if (!owned && !equipped) {
            // Mini koin 8-bit di kiri teks harga
            int cx = bx + 9, cy = 125;
            g.setColor(UI.INK);    g.fillRect(cx, cy, 12, 12);
            g.setColor(UI.YELLOW); g.fillRect(cx + 2, cy + 2, 8, 8);
            g.setColor(UI.CREAM);  g.fillRect(cx + 3, cy + 3, 2, 4);
            g.setColor(UI.INK);
            g.drawString(sub, bx + 25, 118 + (28 - fm.getHeight()) / 2 + fm.getAscent());
        } else {
            g.setColor(UI.INK);
            g.drawString(sub, (w - fm.stringWidth(sub)) / 2, 118 + (28 - fm.getHeight()) / 2 + fm.getAscent());
        }
        g.dispose();
    }
}
