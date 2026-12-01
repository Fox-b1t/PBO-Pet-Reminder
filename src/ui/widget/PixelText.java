package ui.widget;

import javax.swing.*;
import java.awt.*;

import static ui.UI.*;

// teks multi-baris yang otomatis turun baris
public class PixelText extends JTextArea {
    public PixelText(String text, float size, Color color) {
        super(text);
        setFont(body(size));
        setForeground(color);
        setLineWrap(true);
        setWrapStyleWord(true);
        setEditable(false);
        setFocusable(false);
        setOpaque(false);
        setBorder(null);
    }
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        hints(g);
        super.paintComponent(g);
        g.dispose();
    }
}
