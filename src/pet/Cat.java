package pet;

import app.Lang;

import java.awt.Color;
import java.awt.Graphics2D;
import java.time.LocalTime;

// kucing Mochi. Pose khas: GROOM (jilat tangan & cuci muka) dan LOAF (duduk roti)
public class Cat extends Pet {

    private static final Color LIGHT = new Color(0xFFE2B0);
    private static final Color PINK = new Color(0xFF8FA3);
    private static final Color FISH = new Color(0x6EC6FF);

    public Cat() { super("Mochi"); }

    @Override public String getSpecies() { return Lang.t("species.cat"); }
    @Override public String getKey() { return "cat"; }
    @Override public Pose[] getSpecials() { return new Pose[]{Pose.GROOM, Pose.LOAF}; }
    @Override public int specialTicks(Pose p) { return p == Pose.LOAF ? 90 : 40; }

    // kucing malas di siang hari
    @Override public String greetingFor(LocalTime now) {
        int h = now.getHour();
        if (h >= 11 && h < 15) return Lang.t("greet.cat.noon");
        return super.greetingFor(now);
    }

    private Color fur()  { return getMood() == Mood.ANGRY ? new Color(0xE57A5B) : new Color(0xF4A63C); }
    private Color dark() { return getMood() == Mood.ANGRY ? new Color(0xB5472E) : new Color(0xB86B1A); }

    @Override
    public void draw(Graphics2D g, Pose pose, int frame, int t) {
        switch (pose) {
            case WALK:  side(g, frame); break;
            case SLEEP: sleep(g, frame); break;
            case LOAF:  loaf(g, frame); break;
            default:    front(g, pose, frame, t);
        }
    }

    // tampak depan: berdiri, makan, jatuh, dan GROOM
    private void front(Graphics2D g, Pose pose, int frame, int t) {
        Mood m = (pose == Pose.GROOM) ? Mood.HAPPY : eff(pose);
        Color fur = fur(), dark = dark();
        int bob = (pose == Pose.GROOM || pose == Pose.EAT) ? 0 : (frame / 4) % 2;
        int tail = (frame / 2) % 2;
        if (pose == Pose.FALL) tail = frame % 2;

        px(g, dark, 12, 9 + tail, 2, 1);
        px(g, dark, 13, 7 + tail, 1, 3);
        px(g, fur, 4, 10 + bob, 8, 4);
        px(g, dark, 6, 11 + bob, 1, 2);
        px(g, dark, 9, 11 + bob, 1, 2);
        if (pose == Pose.FALL) {                 // kaki menggantung
            px(g, dark, 4, 13, 2, 2);
            px(g, dark, 10, 13, 2, 2);
        } else {
            px(g, dark, 4, 14, 2, 2);
            px(g, dark, 10, 14, 2, 2);
        }
        px(g, fur, 3, 4 + bob, 10, 7);
        px(g, fur, 3, 2 + bob, 2, 2);
        px(g, fur, 11, 2 + bob, 2, 2);
        px(g, PINK, 4, 3 + bob, 1, 1);
        px(g, PINK, 11, 3 + bob, 1, 1);
        px(g, LIGHT, 6, 8 + bob, 4, 2);
        px(g, PINK, 7, 8 + bob, 2, 1);
        drawEyes(g, frame, 6 + bob, m);

        // mulut
        if (pose == Pose.EAT) { if (frame % 2 == 0) px(g, MOUTH, 7, 9 + bob, 2, 1); }
        else if (pose == Pose.FALL) px(g, MOUTH, 7, 9 + bob, 2, 1);
        else if (m == Mood.HAPPY) px(g, new Color(0xD64550), 7, 9 + bob, 2, 1);
        else if (m == Mood.ANGRY) px(g, LINE, 6, 9 + bob, 4, 1);
        else if (m == Mood.SAD) px(g, LINE, 7, 9 + bob, 2, 1);
        px(g, LINE, 1, 8 + bob, 2, 1);
        px(g, LINE, 13, 8 + bob, 2, 1);

        if (pose == Pose.GROOM) {                // jilat tangan lalu cuci muka
            int up = (frame / 2) % 2;
            px(g, fur, 10, 6 + up, 2, 3);
            px(g, LIGHT, 10, 8 + up, 2, 1);
            if (up == 1) px(g, new Color(0xFF6F7D), 9, 9, 1, 1);
        }
        if (pose == Pose.EAT) {                  // ikan di depan kaki
            int w = Math.max(1, 4 - t / 8);
            px(g, FISH, 6, 14, w, 2);
            if (w > 1) px(g, Color.WHITE, 6, 14, 1, 1);
        }
    }

    // tampak samping (menghadap kanan) - jalan
    private void side(Graphics2D g, int frame) {
        Color fur = fur(), dark = dark();
        int bob = frame % 2;
        int tail = (frame / 2) % 2;
        boolean a = frame % 2 == 0;

        px(g, dark, 1, 6 + tail, 1, 4);
        px(g, dark, 2, 9, 1, 1);
        px(g, dark, 3, 13, 2, a ? 3 : 2);
        px(g, dark, 5, 13, 2, a ? 2 : 3);
        px(g, dark, 8, 13, 2, a ? 3 : 2);
        px(g, dark, 10, 13, 2, a ? 2 : 3);
        px(g, fur, 3, 9 + bob, 8, 4);
        px(g, dark, 5, 9 + bob, 1, 2);
        px(g, dark, 8, 9 + bob, 1, 2);
        px(g, fur, 9, 5 + bob, 5, 5);
        px(g, fur, 10, 3 + bob, 2, 2);
        px(g, PINK, 11, 4 + bob, 1, 1);
        px(g, LIGHT, 13, 7 + bob, 2, 2);
        px(g, PINK, 14, 7 + bob, 1, 1);
        if (frame % 25 == 0) px(g, LINE, 12, 7 + bob, 1, 1);
        else px(g, LINE, 12, 6 + bob, 1, 2);
        px(g, LINE, 14, 9 + bob, 2, 1);
    }

    // tidur melingkar
    private void sleep(Graphics2D g, int frame) {
        Color fur = fur(), dark = dark();
        int b = (frame / 6) % 2;
        px(g, fur, 2, 12 + b, 9, 4 - b);
        px(g, fur, 3, 11 + b, 7, 1);
        px(g, dark, 4, 11 + b, 1, 2);
        px(g, dark, 6, 11 + b, 1, 2);
        px(g, dark, 8, 11 + b, 1, 2);
        px(g, dark, 1, 12, 1, 4);
        px(g, fur, 9, 11, 5, 5);
        px(g, fur, 9, 9, 2, 2);
        px(g, fur, 12, 9, 2, 2);
        px(g, PINK, 10, 10, 1, 1);
        px(g, PINK, 12, 10, 1, 1);
        px(g, LINE, 9, 13, 2, 1);
        px(g, LINE, 12, 13, 2, 1);
        px(g, LIGHT, 10, 14, 3, 1);
        px(g, PINK, 11, 14, 1, 1);
        drawZzz(g, frame, 10, 6);
    }

    // duduk meringkuk seperti roti
    private void loaf(Graphics2D g, int frame) {
        Color fur = fur(), dark = dark();
        int b = (frame / 6) % 2;
        px(g, dark, 13, 14, 2, 1);
        px(g, fur, 4, 10 + b, 8, 1);
        px(g, fur, 3, 11 + b, 10, 5 - b);
        px(g, dark, 5, 11 + b, 1, 2);
        px(g, dark, 8, 11 + b, 1, 2);
        px(g, dark, 11, 11 + b, 1, 2);
        px(g, LIGHT, 5, 14, 2, 2);
        px(g, LIGHT, 9, 14, 2, 2);
        px(g, fur, 4, 5, 8, 6);
        px(g, fur, 4, 3, 2, 2);
        px(g, fur, 10, 3, 2, 2);
        px(g, PINK, 5, 4, 1, 1);
        px(g, PINK, 10, 4, 1, 1);
        px(g, LIGHT, 6, 8, 4, 2);
        px(g, PINK, 7, 8, 2, 1);
        px(g, LINE, 5, 7, 2, 1);                 // mata setengah merem, puas
        px(g, LINE, 9, 7, 2, 1);
        px(g, LINE, 2, 8, 2, 1);
        px(g, LINE, 12, 8, 2, 1);
    }

    @Override
    protected String[] lines(Mood mood) {
        switch (mood) {
            case HAPPY: return Lang.pick(new String[]{"*purr*", "Enaknya", "Terus-terus"},
                                         new String[]{"*purr*", "That's nice", "Keep going"});
            case ANGRY: return Lang.pick(new String[]{"Heh. Stop.", "Udah woi", "Gua cakar nih"},
                                         new String[]{"Hey. Stop.", "Enough is enough", "I swear I'll scratch u"});
            case SAD:   return Lang.pick(new String[]{"...", "Kenapa sih?", "Ya Tuhan"},
                                         new String[]{"...", "Why would you do that?", "Oh My God"});
            case DIZZY: return Lang.pick(new String[]{"Kok muter semua ini", "Pusing coy", "Turunin sekarang."},
                                         new String[]{"Why everything's spinning", "I'm so dizzy", "Put me down."});
            default:    return Lang.pick(new String[]{"Hm?", "Ya?", "Meong"},
                                         new String[]{"Hm?", "Yes?", "Meow"});
        }
    }
}
