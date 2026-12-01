package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Window transparan untuk menampilkan sprite Godzilla / Kaiju 8-bit di sisi kiri layar.
 * Punya sirip punggung menyala, HP bar, animasi kena hit, dan bola api yang meluncur
 * tepat mengenai posisi pet di layar.
 */
public class MonsterWindow extends JWindow {

    private static final int SCALE = 6;
    private static final int GRID = 16;
    private static final int SIZE = GRID * SCALE; // 96x96

    private final MonsterPanel panel = new MonsterPanel();
    private final Timer animTimer;

    private int frame = 0;
    private int hp = 1;
    private int maxHp = 1;
    private int hitFlash = 0;
    private int slideOffset = -SIZE;
    private int mouthOpen = 0;

    public MonsterWindow() {
        setAlwaysOnTop(true);
        setFocusableWindowState(false);
        setBackground(new Color(0, 0, 0, 0));
        panel.setOpaque(false);
        setContentPane(panel);
        setSize(SIZE + 16, SIZE + 26);

        animTimer = new Timer(60, e -> {
            frame++;
            if (slideOffset < 0) slideOffset = Math.min(0, slideOffset + 12);
            if (hitFlash > 0) hitFlash--;
            if (mouthOpen > 0) mouthOpen--;
            panel.repaint();
        });
    }

    public void appear(int maxHp) {
        this.maxHp = Math.max(1, maxHp);
        this.hp = this.maxHp;
        this.hitFlash = 0;
        this.mouthOpen = 0;
        this.slideOffset = -SIZE;

        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setLocation(area.x + 20, area.y + area.height - getHeight());
        setVisible(true);
        animTimer.start();
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, hp);
        panel.repaint();
    }

    public void flashHit() {
        hitFlash = 8;
        panel.repaint();
    }

    // tembakkan bola api dari mulut Godzilla langsung menuju badan pet, lalu panggil onImpact saat kena
    public void shootFireball(Rectangle targetPet, Runnable onImpact) {
        mouthOpen = 12;
        int startX = getX() + 86;
        int startY = getY() + 44;
        int endX = targetPet.x + targetPet.width / 2 - 16;
        int endY = targetPet.y + targetPet.height / 2 - 16;

        FireballWindow fb = new FireballWindow(startX, startY, endX, endY, onImpact);
        fb.launch();
    }

    public void disappear() {
        animTimer.stop();
        setVisible(false);
    }

    // sprite Godzilla 16x16 menghadap kanan
    private class MonsterPanel extends JPanel {
        // Palet Godzilla 8-bit
        private final Color SKIN  = new Color(0x2D5A43);
        private final Color DARK  = new Color(0x183427);
        private final Color BELLY = new Color(0x528C6E);
        private final Color SPIKE = new Color(0x4CC9F0); // sirip punggung biru atomic
        private final Color GLOW  = new Color(0xB8F2FF);
        private final Color EYE   = new Color(0xFF2A54);
        private final Color INK   = new Color(0x0D0B21);

        // '.'=kosong, 'K'=outline, 'S'=kulit, 'D'=gelap, 'B'=perut, 'P'=sirip, 'G'=glow sirip, 'E'=mata, 'W'=taring
        private final String[] GODZILLA = {
            "......KKKK......",
            "....PKSSSSK.....",
            "...PPKSSESKKK...",
            "..PPKKSSSSSSSK..",
            ".PPKSDSSKKKKKK..",
            "..PKSDSSWWWWK...",
            ".PPKSDSSSKKK....",
            ".PKKSDSSSK......",
            "PPKSDSSBBSKK....",
            "PKSSDSSBBSKKK...",
            "KSSSDSSBBBSSK...",
            "KKKSDSSBBBSSK...",
            "..KSDSSBBBSSK...",
            "...KDDKSSKDDK...",
            "...KDDK..KDDK...",
            "..KKKK....KKKK.."
        };

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setComposite(AlphaComposite.Clear);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setComposite(AlphaComposite.SrcOver);
            UI.hints(g);

            int ox = 8 + slideOffset;
            int bob = (frame / 5) % 2 * 2;
            int oy = 22 + bob;

            // HP bar monster di atas kepala
            if (slideOffset >= -20) {
                int barW = 84, barH = 12;
                int barX = ox + 6, barY = 4;
                UI.box(g, barX, barY, barW, barH, 2, INK, UI.PANEL);
                int fillW = (int) ((barW - 6) * Math.min(1.0, (double) hp / Math.max(1, maxHp)));
                g.setColor(EYE);
                if (fillW > 0) g.fillRect(barX + 3, barY + 3, fillW, barH - 6);
            }

            boolean flash = hitFlash > 0 && hitFlash % 2 == 0;
            boolean spikeGlow = mouthOpen > 0 || (frame / 4) % 2 == 0;

            for (int r = 0; r < GODZILLA.length; r++) {
                String row = GODZILLA[r];
                for (int col = 0; col < row.length(); col++) {
                    char ch = row.charAt(col);
                    if (ch == '.') continue;
                    Color c;
                    if (flash) {
                        c = Color.WHITE;
                    } else {
                        switch (ch) {
                            case 'K': c = INK; break;
                            case 'S': c = SKIN; break;
                            case 'D': c = DARK; break;
                            case 'B': c = BELLY; break;
                            case 'P': c = spikeGlow ? GLOW : SPIKE; break;
                            case 'E': c = EYE; break;
                            case 'W': c = Color.WHITE; break;
                            default:  c = SKIN; break;
                        }
                    }
                    g.setColor(c);
                    g.fillRect(ox + col * SCALE, oy + r * SCALE, SCALE, SCALE);
                }
            }

            // Efek semburan api di mulut saat baru menembak
            if (mouthOpen > 6) {
                g.setColor(new Color(0xFF5400));
                g.fillRect(ox + 13 * SCALE, oy + 4 * SCALE, 10, 10);
                g.setColor(new Color(0xFFD23F));
                g.fillRect(ox + 14 * SCALE, oy + 4 * SCALE + 2, 6, 6);
            }

            g.dispose();
        }
    }

    // window kecil bola api yang terbang melintasi layar sampai tepat mengenai pet
    private static class FireballWindow extends JWindow {
        private final int sx, sy, ex, ey;
        private final Runnable onImpact;
        private int step = 0;
        private final int totalSteps = 18;
        private Timer timer;

        FireballWindow(int sx, int sy, int ex, int ey, Runnable onImpact) {
            this.sx = sx;
            this.sy = sy;
            this.ex = ex;
            this.ey = ey;
            this.onImpact = onImpact;

            setAlwaysOnTop(true);
            setFocusableWindowState(false);
            setBackground(new Color(0, 0, 0, 0));
            setSize(36, 36);
            setLocation(sx, sy);

            JPanel p = new JPanel() {
                @Override protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    g.setComposite(AlphaComposite.Clear);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setComposite(AlphaComposite.SrcOver);
                    // Bola api 8-bit
                    g.setColor(new Color(0xFF2A54));
                    g.fillRect(4, 8, 24, 20);
                    g.fillRect(8, 4, 16, 28);
                    g.setColor(new Color(0xFF7B00));
                    g.fillRect(8, 8, 20, 20);
                    g.setColor(new Color(0xFFD23F));
                    g.fillRect(14, 12, 10, 12);
                    g.setColor(Color.WHITE);
                    g.fillRect(18, 15, 5, 6);
                    g.dispose();
                }
            };
            p.setOpaque(false);
            setContentPane(p);
        }

        void launch() {
            setVisible(true);
            timer = new Timer(25, e -> {
                step++;
                double t = (double) step / totalSteps;
                int x = (int) (sx + (ex - sx) * t);
                int y = (int) (sy + (ey - sy) * t - Math.sin(t * Math.PI) * 36);
                setLocation(x, y);
                repaint();
                if (step >= totalSteps) {
                    timer.stop();
                    dispose();
                    if (onImpact != null) onImpact.run();
                }
            });
            timer.start();
        }
    }
}
