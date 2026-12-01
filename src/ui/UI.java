package ui;

import app.Lang;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.time.LocalTime;

import ui.widget.PixelButton;
import ui.widget.PixelCard;
import ui.widget.PixelText;

/**
 * Tema bergaya pixel / retro: warna, font, cara menggambar kotak pixel, scroll, dan dialog kecil.
 * Komponen-komponennya (PixelButton, PixelLabel, ...) ada di package ui.widget.
 */
public final class UI {

    public static final Color BG     = new Color(0x1D2B53);
    public static final Color PANEL  = new Color(0x26366A);
    public static final Color PANEL2 = new Color(0x34488A);
    public static final Color INK    = new Color(0x0B0F24);
    public static final Color CREAM  = new Color(0xFFF1E8);
    public static final Color YELLOW = new Color(0xFFCC33);
    public static final Color GREEN  = new Color(0x3FCF6E);
    public static final Color PINK   = new Color(0xFF5C7A);
    public static final Color BLUE   = new Color(0x5FB8FF);
    public static final Color PURPLE = new Color(0x6878B8);
    public static final Color MUTED  = new Color(0x9AA4C8);

    public static void applyTimeTheme() { }

    public static final int U = 3;   // tebal border pixel

    private UI() { }

    public static Font font(float size) { return PixelFont.get(size); }
    public static Font body(float size) { return PixelFont.body(size); }

    public static void hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
    }

    // kotak ber-border dengan sudut bertingkat (gaya pixel)
    public static void box(Graphics2D g, int x, int y, int w, int h, int u, Color border, Color fill) {
        g.setColor(border);
        g.fillRect(x + u, y, w - 2 * u, h);
        g.fillRect(x, y + u, w, h - 2 * u);
        g.setColor(fill);
        g.fillRect(x + 2 * u, y + u, w - 4 * u, h - 2 * u);
        g.fillRect(x + u, y + 2 * u, w - 2 * u, h - 4 * u);
    }

    public static Color brighter(Color c) {
        return new Color(Math.min(255, c.getRed() + 30), Math.min(255, c.getGreen() + 30), Math.min(255, c.getBlue() + 30));
    }

    public static void initButton(AbstractButton b) {
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFocusable(false);
        b.setOpaque(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void paintButton(Graphics2D g, JComponent c, String text, Color fill, Color textColor,
                                    boolean pressed, boolean hover, boolean enabled) {
        int sh = 3;
        int w = c.getWidth() - sh, h = c.getHeight() - sh;
        box(g, sh, sh, w, h, U, INK, INK);
        int off = pressed ? sh - 1 : 0;
        Color f = !enabled ? MUTED : (hover ? brighter(fill) : fill);
        box(g, off, off, w, h, U, INK, f);
        g.setFont(c.getFont());
        java.awt.geom.Rectangle2D vb = c.getFont().createGlyphVector(g.getFontRenderContext(), text).getVisualBounds();
        int tx = off + (int) Math.round((w - vb.getWidth()) / 2.0 - vb.getX());
        int ty = off + (int) Math.round((h - vb.getHeight()) / 2.0 - vb.getY());
        g.setColor(textColor);
        g.drawString(text, tx, ty);
    }


    // =================== Label ===================
    public static boolean hasDigit(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) if (Character.isDigit(s.charAt(i))) return true;
        return false;
    }








    public static EmptyBorder pad(int p) { return new EmptyBorder(p, p, p + 4, p + 4); }


    // =================== Scroll ===================
    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(14, 0));
        sp.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() { }
            @Override protected JButton createDecreaseButton(int o) { return zero(); }
            @Override protected JButton createIncreaseButton(int o) { return zero(); }
            private JButton zero() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(PANEL);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                g.setColor(INK);
                g.fillRect(r.x, r.y, r.width, r.height);
                g.setColor(PURPLE);
                g.fillRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4);
            }
        });
        return sp;
    }

    // =================== Dialog kecil bertema ===================
    public static boolean confirm(Component parent, String title, String message) {
        return dialog(parent, title, message, true);
    }

    public static void info(Component parent, String message) {
        dialog(parent, Lang.t("info"), message, false);
    }

    private static boolean dialog(Component parent, String title, String message, boolean twoButtons) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        boolean[] result = {false};
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        PixelCard card = new PixelCard(PANEL);
        card.setLayout(new BorderLayout(0, 16));
        card.setBorder(pad(18));
        PixelText lbl = new PixelText(message, 24f, CREAM);
        lbl.setColumns(24);
        card.add(lbl, BorderLayout.CENTER);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        row.setOpaque(false);
        PixelButton ok = new PixelButton(Lang.t(twoButtons ? "yes" : "ok"), GREEN);
        ok.addActionListener(e -> { result[0] = true; d.dispose(); });
        row.add(ok);
        if (twoButtons) {
            PixelButton no = new PixelButton(Lang.t("cancel"), PINK);
            no.addActionListener(e -> d.dispose());
            row.add(no);
        }
        card.add(row, BorderLayout.SOUTH);
        root.add(card);
        d.setContentPane(root);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
        return result[0];
    }



    public static JScrollPane scrollBoth(Component c) {
        JScrollPane sp = scroll(c);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.getHorizontalScrollBar().setUnitIncrement(20);
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 14));
        sp.getHorizontalScrollBar().setUI(sp.getVerticalScrollBar().getUI() instanceof javax.swing.plaf.basic.BasicScrollBarUI
                ? new javax.swing.plaf.basic.BasicScrollBarUI() {
                    @Override protected void configureScrollBarColors() { }
                    @Override protected JButton createDecreaseButton(int o) { return zero(); }
                    @Override protected JButton createIncreaseButton(int o) { return zero(); }
                    private JButton zero() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
                    @Override protected void paintTrack(Graphics g, JComponent cc, Rectangle r) { g.setColor(PANEL); g.fillRect(r.x, r.y, r.width, r.height); }
                    @Override protected void paintThumb(Graphics g, JComponent cc, Rectangle r) {
                        g.setColor(INK); g.fillRect(r.x, r.y, r.width, r.height);
                        g.setColor(PURPLE); g.fillRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4);
                    }
                } : null);
        return sp;
    }

}
