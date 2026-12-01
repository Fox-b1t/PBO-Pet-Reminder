package ui.widget;

import javax.swing.*;
import java.awt.*;

import ui.UI;

import static ui.UI.*;

// label pixel: font judul, otomatis pakai font bacaan kalau teksnya berisi angka
public class PixelLabel extends JLabel {
    private float size;
    private boolean auto = false;

    // judul/label pendek: font Pixelify, otomatis pindah ke font bacaan kalau ada angka (angkanya lebih jelas)
    public PixelLabel(String text, float size, Color color) {
        super();
        this.size = size;
        this.auto = true;
        setForeground(color);
        setText(text);
    }
    @Override public void setText(String t) {
        if (auto) setFont(hasDigit(t) ? UI.body(size * 1.4f) : UI.font(size));
        super.setText(t);
    }
    // pixelLabel dengan font bacaan (VT323), cocok untuk kalimat dan angka
    public static PixelLabel body(String text, float size, Color color) {
        PixelLabel l = new PixelLabel(text, size, color);
        l.auto = false;
        l.setFont(UI.body(size));
        return l;
    }
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        hints(g);
        super.paintComponent(g);
        g.dispose();
    }
}
