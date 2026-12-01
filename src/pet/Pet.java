package pet;

import app.Lang;

import java.awt.Color;
import java.awt.Graphics2D;
import java.time.LocalTime;

/**
 * Kelas abstrak semua pet. Subclass menggambar tiap Pose dan menyebut pose khas miliknya (getSpecials).
 */
public abstract class Pet {

    public enum Mood { IDLE, HAPPY, ANGRY, SAD, DIZZY, SURPRISED }

    // pose umum + pose khas tiap karakter
    public enum Pose { STAND, WALK, SLEEP, EAT, FALL, GROOM, LOAF, JUMP, PUDDLE, SIT, PLAYBOW, EARS }

    // aksesoris yang bisa dibeli dengan koin dan dipakai di kepala/wajah pet
    public enum Accessory {
        NONE("acc.none", 0),
        BOW("acc.bow", 30),
        CAP("acc.cap", 60),
        GLASSES("acc.glasses", 100),
        CROWN("acc.crown", 200);

        public final String langKey;
        public final int price;
        Accessory(String langKey, int price) { this.langKey = langKey; this.price = price; }
        public String getLabel() { return Lang.t(langKey); }
        public static Accessory fromKey(String k) {
            if (k != null) for (Accessory a : values()) if (a.name().equalsIgnoreCase(k)) return a;
            return NONE;
        }
    }

    public static final int GRID = 16;   // sprite 16x16 "pixel"

    protected static final Color LINE = new Color(0x3B2314);
    protected static final Color TEAR = new Color(0x4FC3F7);
    protected static final Color ZZZ  = new Color(0x7FB8FF);
    protected static final Color MOUTH = new Color(0x8B1E2D);

    private static final int[] JUMP_H = {0, 1, 3, 4, 4, 3, 1, 0};

    private final String defaultName;
    private String name;
    private Mood mood = Mood.IDLE;
    private int happiness = 70;           // 0..100
    private int hunger = 20;              // 0 = kenyang, 100 = lapar sekali
    private int energy = 80;              // 0 = ngantuk sekali, 100 = segar
    private int scale = 4;                // 1 pixel sprite = scale pixel layar (4 -> 64x64)
    private Accessory accessory = Accessory.NONE;

    protected Pet(String name) {
        this.defaultName = name;
        this.name = name;
    }

    // ---------- Encapsulation ----------
    public String getName() { return name; }
    public void setName(String n) { if (n != null && !n.isBlank()) name = n.trim(); }
    public boolean hasDefaultName() { return name.equals(defaultName); }
    public int getScale() { return scale; }
    public void setScale(int s) { scale = Math.max(2, Math.min(8, s)); }
    public Mood getMood() { return mood; }
    public void setMood(Mood mood) { this.mood = mood; }
    public int getHappiness() { return happiness; }
    public void setHappiness(int value) { happiness = Math.max(0, Math.min(100, value)); }
    public void changeHappiness(int delta) { setHappiness(happiness + delta); }
    public int getHunger() { return hunger; }
    public void setHunger(int value) { hunger = Math.max(0, Math.min(100, value)); }
    public void changeHunger(int delta) { setHunger(hunger + delta); }
    public boolean isHungry() { return hunger >= 70; }
    public int getEnergy() { return energy; }
    public void setEnergy(int value) { energy = Math.max(0, Math.min(100, value)); }
    public void changeEnergy(int delta) { setEnergy(energy + delta); }
    public boolean isSleepy() { return energy <= 25; }

    // dipanggil tiap 1 menit: makin lapar, energi turun (atau pulih kalau tidur), dan sedikit kesepian
    public void passMinute(boolean sleeping) {
        changeHunger(+1);
        changeEnergy(sleeping ? +4 : -1);
        changeHappiness(-1);
    }

    // saat app ditutup pet dianggap tidur: energi pulih, tapi tetap makin lapar
    public void passTimeAway(long minutes) {
        int m = (int) Math.min(minutes, 24 * 60);
        changeHunger(m / 3);
        changeEnergy(m / 2);
    }

    // makan: lapar berkurang, pet senang
    public void eat(int amount) {
        changeHunger(-amount);
        changeHappiness(+5);
    }

    /**
     * Sapaan sesuai jam. Subclass boleh override supaya tiap pet punya kebiasaan sendiri
     * (contoh polymorphism: kucing malas di siang hari, anjing semangat di pagi hari).
     */
    public String greetingFor(LocalTime now) {
        int h = now.getHour();
        if (h >= 5 && h < 11)  return Lang.t("greet.morning");
        if (h >= 11 && h < 15) return Lang.t("greet.noon");
        if (h >= 15 && h < 18) return Lang.t("greet.afternoon");
        if (h >= 18 && h < 23) return Lang.t("greet.evening");
        return Lang.t("greet.late");
    }

    // jam tidur pet: lebih gampang ngantuk dan sering tidur
    public static boolean isNight(LocalTime now) {
        return now.getHour() >= 22 || now.getHour() < 5;
    }

    public Accessory getAccessory() { return accessory; }
    public void setAccessory(Accessory a) { this.accessory = a == null ? Accessory.NONE : a; }
    public int getSize() { return GRID * scale; }

    public int getTopOffset() { return topRow() * scale; }
    protected int topRow() { return 1; }

    public int jumpOffset(int t) { return JUMP_H[Math.floorMod(t, 8)] * scale * 2; }

    // ---------- Polymorphism: tiap karakter beda gambar, pose khas, dan kalimat ----------
    public abstract String getSpecies();
    public abstract String getKey();                 // untuk penyimpanan
    public abstract Pose[] getSpecials();            // pose khas karakter ini
    public abstract int specialTicks(Pose pose);     // lama pose khas (tick 150 ms)
    public abstract void draw(Graphics2D g, Pose pose, int frame, int t);
    protected abstract String[] lines(Mood mood);

    // template method: ambil satu kalimat acak sesuai mood
    public String react(Mood mood) {
        String[] l = lines(mood);
        return l[(int) (Math.random() * l.length)];
    }

    // ---------- Helper gambar pixel-art ----------
    protected void px(Graphics2D g, Color c, int x, int y, int w, int h) {
        g.setColor(c);
        g.fillRect(x * scale, y * scale, w * scale, h * scale);
    }

    // mood efektif: saat jatuh / diangkat pet selalu kaget
    protected Mood eff(Pose pose) {
        return pose == Pose.FALL ? Mood.SURPRISED : mood;
    }

    // mata + alis + air mata, dipakai bersama. y = baris atas mata
    protected void drawEyes(Graphics2D g, int frame, int y, Mood m) {
        switch (m) {
            case HAPPY:   // ^ ^
                px(g, LINE, 5, y, 1, 1);  px(g, LINE, 4, y + 1, 1, 1);  px(g, LINE, 6, y + 1, 1, 1);
                px(g, LINE, 10, y, 1, 1); px(g, LINE, 9, y + 1, 1, 1);  px(g, LINE, 11, y + 1, 1, 1);
                break;
            case ANGRY:   // alis miring
                px(g, LINE, 5, y + 1, 1, 1);  px(g, LINE, 10, y + 1, 1, 1);
                px(g, LINE, 4, y - 1, 1, 1);  px(g, LINE, 5, y, 1, 1);
                px(g, LINE, 11, y - 1, 1, 1); px(g, LINE, 10, y, 1, 1);
                break;
            case SAD:     // mata + air mata menetes
                px(g, LINE, 5, y, 1, 2);  px(g, LINE, 10, y, 1, 2);
                int drop = (frame / 2) % 3;
                px(g, TEAR, 5, y + 2 + drop, 1, 1);
                px(g, TEAR, 10, y + 2 + drop, 1, 1);
                break;
            case DIZZY:   // X X
                px(g, LINE, 4, y - 1, 1, 1);  px(g, LINE, 6, y - 1, 1, 1);  px(g, LINE, 5, y, 1, 1);
                px(g, LINE, 4, y + 1, 1, 1);  px(g, LINE, 6, y + 1, 1, 1);
                px(g, LINE, 9, y - 1, 1, 1);  px(g, LINE, 11, y - 1, 1, 1); px(g, LINE, 10, y, 1, 1);
                px(g, LINE, 9, y + 1, 1, 1);  px(g, LINE, 11, y + 1, 1, 1);
                break;
            case SURPRISED:   // mata bulat besar
                px(g, LINE, 4, y, 2, 2);  px(g, LINE, 10, y, 2, 2);
                px(g, Color.WHITE, 4, y, 1, 1);  px(g, Color.WHITE, 10, y, 1, 1);
                break;
            default:      // IDLE (kadang kedip)
                if (frame % 25 == 0) {
                    px(g, LINE, 5, y + 1, 1, 1);  px(g, LINE, 10, y + 1, 1, 1);
                } else {
                    px(g, LINE, 5, y, 1, 2);      px(g, LINE, 10, y, 1, 2);
                }
        }
    }

    // baris atas kepala untuk menempatkan aksesoris (override di subclass jika beda)
    protected int headTopRow(Pose pose, int frame) {
        int bob = (pose == Pose.EAT || pose == Pose.GROOM) ? 0 : (frame / 4) % 2;
        if (pose == Pose.SIT) return 3;
        if (pose == Pose.LOAF) return 5;
        return 4 + bob;
    }

    // gambar aksesoris yang sedang dipakai di atas/depan pet
    public void drawAccessory(Graphics2D g, Pose pose, int frame, int t) {
        if (accessory == Accessory.NONE || pose == Pose.SLEEP || pose == Pose.PUDDLE || pose == Pose.PLAYBOW) return;
        int hy = headTopRow(pose, frame);
        if (pose == Pose.WALK) {
            // saat jalan menghadap kanan, kepala agak ke kanan (x = 9..14)
            switch (accessory) {
                case BOW:
                    px(g, new Color(0xFF4D6D), 10, hy, 2, 1);
                    px(g, new Color(0xFFB3C1), 11, hy, 1, 1);
                    break;
                case CAP:
                    px(g, new Color(0x3A86FF), 9, hy - 1, 5, 2);
                    px(g, new Color(0xFFD23F), 13, hy, 3, 1);
                    break;
                case GLASSES:
                    px(g, LINE, 11, hy + 1, 4, 2);
                    px(g, new Color(0x4CC9F0), 12, hy + 1, 2, 1);
                    break;
                case CROWN:
                    px(g, new Color(0xFFD23F), 9, hy - 2, 1, 2);
                    px(g, new Color(0xFFD23F), 11, hy - 2, 1, 2);
                    px(g, new Color(0xFFD23F), 13, hy - 2, 1, 2);
                    px(g, new Color(0xFFB703), 9, hy - 1, 5, 1);
                    break;
                default: break;
            }
            return;
        }
        switch (accessory) {
            case BOW:
                px(g, new Color(0xFF4D6D), 4, hy - 1, 2, 2);
                px(g, new Color(0xFF4D6D), 7, hy - 1, 2, 2);
                px(g, new Color(0xFFB3C1), 6, hy - 1, 1, 2);
                break;
            case CAP:
                px(g, new Color(0x3A86FF), 4, hy - 2, 8, 2);
                px(g, new Color(0xFFD23F), 4, hy - 1, 9, 1);
                break;
            case GLASSES:
                px(g, LINE, 3, hy + 2, 4, 2);
                px(g, LINE, 9, hy + 2, 4, 2);
                px(g, LINE, 7, hy + 2, 2, 1);
                px(g, new Color(0x4CC9F0), 4, hy + 2, 2, 1);
                px(g, new Color(0x4CC9F0), 10, hy + 2, 2, 1);
                break;
            case CROWN:
                px(g, new Color(0xFFD23F), 4, hy - 2, 1, 2);
                px(g, new Color(0xFFD23F), 7, hy - 3, 2, 3);
                px(g, new Color(0xFFD23F), 11, hy - 2, 1, 2);
                px(g, new Color(0xFFB703), 4, hy - 1, 8, 1);
                px(g, new Color(0xFF4D6D), 7, hy - 1, 2, 1);
                break;
            default: break;
        }
    }

    // huruf "z" melayang naik (tanda tidur)
    protected void drawZzz(Graphics2D g, int frame, int x, int y) {
        int a = (frame / 3) % 6;
        int b = (frame / 3 + 3) % 6;
        int y1 = Math.max(0, y - a / 2);
        int y2 = Math.max(0, y - 3 - b / 2);
        px(g, ZZZ, x, y1, 4, 1);  px(g, ZZZ, x + 2, y1 + 1, 1, 1);          // Z besar
        px(g, ZZZ, x + 1, y1 + 2, 1, 1);  px(g, ZZZ, x, y1 + 3, 4, 1);
        px(g, ZZZ, x + 4, y2, 3, 1);  px(g, ZZZ, x + 5, y2 + 1, 1, 1);      // z kecil
        px(g, ZZZ, x + 4, y2 + 2, 3, 1);
    }
}
