package pet;

import app.Lang;

import java.awt.Color;
import java.awt.Graphics2D;

// slime Jelly. Pose khas: JUMP (loncat-loncat) dan PUDDLE (meleleh jadi genangan)
public class Slime extends Pet {

    private static final int[] JUMP_TOP = {10, 7, 5, 5, 5, 6, 7, 10};
    private static final Color GEM = new Color(0x4CC9F0);

    public Slime() { super("Jelly"); }

    @Override public String getSpecies() { return Lang.t("species.slime"); }
    @Override public String getKey() { return "slime"; }
    @Override public Pose[] getSpecials() { return new Pose[]{Pose.JUMP, Pose.PUDDLE}; }
    @Override public int specialTicks(Pose p) { return p == Pose.JUMP ? 32 : 55; }
    @Override protected int topRow() { return 5; }
    @Override protected int headTopRow(Pose pose, int frame) {
        if (pose == Pose.JUMP) return JUMP_TOP[Math.floorMod(frame, 8)];
        if (pose == Pose.FALL) return 6;
        return 8 + (frame / 4) % 2;
    }

    private void body(Graphics2D g, Color c, int top) {
        int h = 16 - top;
        if (top <= 6) {                       // memanjang saat melompat / jatuh
            px(g, c, 6, top, 4, 1);
            px(g, c, 4, top + 1, 8, 1);
            px(g, c, 3, top + 2, 10, h - 2);
        } else {
            px(g, c, 5, top, 6, 1);
            px(g, c, 3, top + 1, 10, 1);
            px(g, c, 2, top + 2, 12, h - 2);
        }
        px(g, new Color(255, 255, 255, 140), 4, top + 1, 2, 1);
    }

    @Override
    public void draw(Graphics2D g, Pose pose, int frame, int t) {
        Mood m = eff(pose);
        Color c = (getMood() == Mood.ANGRY) ? new Color(0xE57A5B) : new Color(0x6BD66B);
        int top;
        switch (pose) {
            case PUDDLE: puddle(g, c, frame); return;
            case WALK: {
                int hop = (frame % 2 == 0) ? -1 : 0;
                top = 8 + frame % 2;
                g.translate(0, hop * getScale());
                body(g, c, top);
                px(g, LINE, 9, top + 3, 1, 2);      // tampak samping: mata geser ke arah jalan
                px(g, LINE, 12, top + 3, 1, 2);
                g.translate(0, -hop * getScale());
                return;
            }
            case SLEEP:
                top = 10 + (frame / 6) % 2;
                body(g, c, top);
                px(g, LINE, 4, top + 3, 2, 1);
                px(g, LINE, 10, top + 3, 2, 1);
                drawZzz(g, frame, 11, 6);
                return;
            case JUMP:
                top = JUMP_TOP[Math.floorMod(t, 8)];
                body(g, c, top);
                drawEyes(g, frame, top + 3, Mood.HAPPY);
                px(g, LINE, 7, top + 6, 2, 1);
                return;
            case FALL:
                top = 6;
                body(g, c, top);
                drawEyes(g, frame, top + 3, Mood.SURPRISED);
                px(g, LINE, 7, top + 6, 2, 2);
                return;
            default:
                top = 8 + (frame / 4) % 2;
                body(g, c, top);
                drawEyes(g, frame, top + 3, m);
                if (pose == Pose.EAT) {             // makan permata, terlihat di dalam badan
                    int w = Math.max(1, 3 - t / 10);
                    px(g, GEM, 8 - w / 2, top + 6, w, w);
                    if (frame % 2 == 0) px(g, LINE, 7, top + 5, 2, 1);
                } else if (m == Mood.HAPPY || m == Mood.SAD) {
                    px(g, LINE, 7, top + 6, 2, 1);
                }
        }
    }

    // meleleh jadi genangan, mata mengintip, gelembung muncul
    private void puddle(Graphics2D g, Color c, int frame) {
        px(g, c, 3, 13, 10, 1);
        px(g, c, 1, 14, 14, 2);
        px(g, new Color(255, 255, 255, 140), 4, 14, 2, 1);
        int eye = (frame % 30 == 0) ? 0 : 1;
        px(g, LINE, 6, 12 + (1 - eye), 1, eye + 1);
        px(g, LINE, 9, 12 + (1 - eye), 1, eye + 1);
        int bx = 3 + ((frame / 4) % 4) * 3;                 // gelembung
        px(g, c, bx, 12, 2, 1);
        if ((frame / 2) % 2 == 0) px(g, c, bx, 11, 1, 1);
    }

    @Override
    protected String[] lines(Mood mood) {
        switch (mood) {
            case HAPPY: return Lang.pick(new String[]{"Blop", "Squish", "Enak sekalii"},
                                         new String[]{"Blop", "Squish", "Satisfying"});
            case ANGRY: return Lang.pick(new String[]{"Blub. Stop.", "Aku meleleh", "Udah."},
                                         new String[]{"Blub. Stop.", "I'm melting", "NO."});
            case SAD:   return Lang.pick(new String[]{"...blop.", "AW, sakit!", "..."},
                                         new String[]{"...blop.", "AW, that hurt!", "..."});
            case DIZZY: return Lang.pick(new String[]{"Blip blop", "Semuanya berputar", "Duhhh"},
                                         new String[]{"Blip blop", "Everything's jiggling", "Ughhh"});
            default:    return Lang.pick(new String[]{"Blup?", "Hai", "Ya?"},
                                         new String[]{"Blup?", "Hi", "Yeah?"});
        }
    }
}
