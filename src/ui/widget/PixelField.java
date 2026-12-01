package ui.widget;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

import static ui.UI.*;

// kotak input teks bergaya pixel
public class PixelField extends JTextField {
    public PixelField(String text, int cols) {
        super(text, cols);
        setFont(body(24f));
        setForeground(INK);
        setBackground(CREAM);
        setCaretColor(INK);
        setSelectionColor(YELLOW);
        setSelectedTextColor(INK);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK, 3), new EmptyBorder(6, 8, 6, 8)));
    }
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        hints(g);
        super.paintComponent(g);
        g.dispose();
    }
}
