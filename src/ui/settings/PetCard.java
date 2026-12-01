package ui.settings;

import app.Lang;
import pet.Pet;
import pet.Pets;
import ui.UI;

import javax.swing.*;
import java.awt.*;

// kartu pilihan karakter (seperti layar pilih karakter di game)
public class PetCard extends JToggleButton {

    private final String key;
    private final Pet sample;
    private int frame = 0;

    public PetCard(String key) {
        this.key = key;
        this.sample = Pets.create(key);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(160, 150));
    }

    public String getKey() { return key; }

    public void setFrame(int frame) { this.frame = frame; repaint(); }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        UI.hints(g);
        boolean on = isSelected();
        int w = getWidth() - 4, h = getHeight() - 4;
        UI.box(g, 4, 4, w, h, UI.U, UI.INK, UI.INK);
        UI.box(g, 0, 0, w, h, UI.U, on ? UI.YELLOW : UI.INK, on ? UI.PANEL2 : UI.PANEL);
        double k = 64.0 / sample.getSize();
        Graphics2D sg = (Graphics2D) g.create();
        sg.translate((w - 64) / 2, 14);
        sg.scale(k, k);
        Pet.Pose[] sp = sample.getSpecials();
        sample.draw(sg, getModel().isRollover() ? sp[0] : Pet.Pose.STAND, frame, frame);
        sg.dispose();
        g.setFont(UI.font(16f));
        FontMetrics fm = g.getFontMetrics();
        String name = sample.getSpecies().toUpperCase();
        g.setColor(on ? UI.YELLOW : UI.CREAM);
        g.drawString(name, (w - fm.stringWidth(name)) / 2, 104);
        g.setFont(UI.body(22f));
        fm = g.getFontMetrics();
        String sub = Lang.t(on ? "pet.selected" : "pet.select");
        g.setColor(on ? UI.GREEN : UI.MUTED);
        g.drawString(sub, (w - fm.stringWidth(sub)) / 2, 128);
        g.dispose();
    }
}
