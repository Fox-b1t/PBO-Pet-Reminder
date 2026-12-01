package pet;

import app.Lang;

import java.awt.Color;
import java.awt.Graphics2D;

// kelinci Mimi. Pose khas: JUMP (binky, loncat girang) dan EARS (telinga gerak-gerak)
public class Bunny extends Pet {

    private static final Color FUR = new Color(0xF5F1EA);
    private static final Color SHADE = new Color(0xD8CCBE);
    private static final Color PINK = new Color(0xFFB3C1);
    private static final Color CARROT = new Color(0xFF8C1A);
    private static final Color LEAF = new Color(0x4CAF50);

    public Bunny() { super("Mimi"); }

    @Override public String getSpecies() { return Lang.t("species.bunny"); }
    @Override public String getKey() { return "bunny"; }
    @Override public Pose[] getSpecials() { return new Pose[]{Pose.JUMP, Pose.EARS}; }
    @Override public int specialTicks(Pose p) { return p == Pose.JUMP ? 32 : 40; }
    @Override protected int topRow() { return 0; }
    @Override protected int headTopRow(Pose pose, int frame) {
        int bob = (pose == Pose.EAT || pose == Pose.EARS) ? 0 : (frame / 4) % 2;
        return 5 + bob;
    }

    @Override
    public void draw(Graphics2D g, Pose pose, int frame, int t) {
        switch (pose) {
            case WALK:  hop(g, frame); break;
            case SLEEP: sleep(g, frame); break;
            default:    front(g, pose, frame, t);
        }
    }

    private void front(Graphics2D g, Pose pose, int frame, int t) {
        Mood m = (pose == Pose.JUMP) ? Mood.HAPPY : eff(pose);
        int ph = Math.floorMod(t, 8);
        boolean air = pose == Pose.JUMP && ph >= 1 && ph <= 6;
        int bob = (pose == Pose.EAT || pose == Pose.EARS) ? 0 : (frame / 4) % 2;
        int es = 0;                                          // geser ujung telinga
        if (pose == Pose.EARS) es = new int[]{0, 1, 0, -1}[(frame / 2) % 4];
        if (pose == Pose.JUMP || pose == Pose.FALL) es = (frame % 2 == 0) ? 1 : -1;

        px(g, FUR, 4, 2 + bob, 2, 3);                        // telinga
        px(g, FUR, 10, 2 + bob, 2, 3);
        px(g, FUR, 4 + es, bob, 2, 2);
        px(g, FUR, 10 - es, bob, 2, 2);
        px(g, PINK, 5, 2 + bob, 1, 2);
        px(g, PINK, 10, 2 + bob, 1, 2);
        px(g, FUR, 3, 5 + bob, 10, 6);                       // kepala
        drawEyes(g, frame, 7 + bob, m);
        px(g, PINK, 7, 9 + bob, 2, 1);
        if (pose == Pose.EAT && frame % 2 == 0) px(g, LINE, 7, 10 + bob, 2, 1);
        if (pose == Pose.FALL) px(g, MOUTH, 7, 10 + bob, 2, 1);
        px(g, FUR, 4, 11 + bob, 8, 3);                       // badan
        px(g, SHADE, 12, 12 + bob, 2, 2);                    // ekor bulat
        if (air) {                                           // kaki terentang di udara
            px(g, SHADE, 1, 11, 3, 2);
            px(g, SHADE, 12, 11, 3, 2);
        } else if (pose == Pose.FALL) {
            px(g, SHADE, 3, 13, 4, 2);
            px(g, SHADE, 9, 13, 4, 2);
        } else {
            px(g, SHADE, 3, 14, 4, 2);
            px(g, SHADE, 9, 14, 4, 2);
        }
        if (pose == Pose.EAT) {                              // wortel di depan badan
            int w = Math.max(1, 4 - t / 8);
            px(g, CARROT, 6, 12, w, 2);
            if (w == 4) px(g, LEAF, 5, 12, 1, 2);
        }
    }

    // berjalan sambil meloncat kecil
    private void hop(Graphics2D g, int frame) {
        int up = (frame % 2 == 0) ? -1 : 0;
        g.translate(0, up * getScale());
        px(g, FUR, 9, 1, 2, 5);
        px(g, PINK, 10, 2, 1, 3);
        px(g, SHADE, 11, 3, 2, 3);
        px(g, FUR, 9, 6, 5, 5);
        px(g, FUR, 13, 8, 2, 2);
        px(g, PINK, 14, 8, 1, 1);
        px(g, LINE, 12, 7, 1, 2);
        px(g, FUR, 3, 9, 8, 5);
        px(g, SHADE, 1, 10, 2, 2);
        px(g, SHADE, 3, 14, 4, 2);
        px(g, SHADE, 9, 14, 3, 2);
        g.translate(0, -up * getScale());
    }

    private void sleep(Graphics2D g, int frame) {
        int b = (frame / 6) % 2;
        px(g, FUR, 2, 12 + b, 9, 4 - b);
        px(g, FUR, 3, 11 + b, 7, 1);
        px(g, SHADE, 1, 13, 2, 2);
        px(g, FUR, 4, 10, 6, 2);                             // telinga rebah di punggung
        px(g, PINK, 5, 11, 4, 1);
        px(g, FUR, 9, 11, 5, 5);
        px(g, LINE, 10, 13, 2, 1);
        px(g, PINK, 13, 14, 1, 1);
        drawZzz(g, frame, 11, 5);
    }

    @Override
    protected String[] lines(Mood mood) {
        switch (mood) {
            case HAPPY: return Lang.pick(new String[]{"*telinga turun*", "Cihuyy", "Terus-terus"},
                                         new String[]{"*ear twitch*", "Oww, that's nice", "Again pls"});
            case ANGRY: return Lang.pick(new String[]{"Hmph", "Jangan", "Udah woi!"},
                                         new String[]{"Hmph", "Don't", "Stop playing me!"});
            case SAD:   return Lang.pick(new String[]{"*sniff*", "Nangis nih..", "..."},
                                         new String[]{"*sniff*", "Don't scare me", "..."});
            case DIZZY: return Lang.pick(new String[]{"PUSING", "Telingaku lepas ini", "WOI!"},
                                         new String[]{"I'M SPINNING", "My ears are gone", "I'M SICK!"});
            default:    return Lang.pick(new String[]{"Hm?", "Yup?", "*sniff*"},
                                         new String[]{"Hm?", "Yes?", "*sniff*"});
        }
    }
}
