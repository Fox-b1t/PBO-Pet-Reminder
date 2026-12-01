package pet;

import app.Lang;

import java.awt.Color;
import java.awt.Graphics2D;
import java.time.LocalTime;

// anjing Biscuit. Pose khas: SIT (duduk, lidah keluar, ekor kibas) dan PLAYBOW (ajak main)
public class Dog extends Pet {

    private static final Color FUR = new Color(0xD9A066);
    private static final Color DARK = new Color(0x9A5B2E);
    private static final Color WHITE = new Color(0xF6EBDD);
    private static final Color TONGUE = new Color(0xFF6F7D);
    private static final Color BONE = new Color(0xFFF6E0);

    public Dog() { super("Biscuit"); }

    @Override public String getSpecies() { return Lang.t("species.dog"); }
    @Override public String getKey() { return "dog"; }
    @Override public Pose[] getSpecials() { return new Pose[]{Pose.SIT, Pose.PLAYBOW}; }
    @Override public int specialTicks(Pose p) { return p == Pose.SIT ? 60 : 36; }

    // anjing paling semangat di pagi hari
    @Override public String greetingFor(LocalTime now) {
        int h = now.getHour();
        if (h >= 5 && h < 11) return Lang.t("greet.dog.morning");
        return super.greetingFor(now);
    }

    @Override
    public void draw(Graphics2D g, Pose pose, int frame, int t) {
        switch (pose) {
            case WALK:    side(g, frame); break;
            case SLEEP:   sleep(g, frame); break;
            case SIT:     sit(g, frame); break;
            case PLAYBOW: playbow(g, frame); break;
            default:      front(g, pose, frame, t);
        }
    }

    private void head(Graphics2D g, int y, Mood m, int frame) {
        px(g, FUR, 3, y, 10, 7);
        px(g, DARK, 2, y, 2, 5);                // kuping terkulai
        px(g, DARK, 12, y, 2, 5);
        px(g, WHITE, 5, y + 4, 6, 3);
        px(g, LINE, 7, y + 4, 2, 1);
        drawEyes(g, frame, y + 2, m);
    }

    private void front(Graphics2D g, Pose pose, int frame, int t) {
        Mood m = eff(pose);
        int bob = (pose == Pose.EAT) ? 0 : (frame / 4) % 2;
        int w = frame % 2;
        px(g, FUR, 12, 10, 2, 1);                // ekor kibas
        px(g, FUR, 13, 8 + w, 1, 2);
        px(g, FUR, 4, 11 + bob, 8, 3);
        px(g, WHITE, 6, 11 + bob, 4, 3);
        int legY = (pose == Pose.FALL) ? 13 : 14;
        px(g, FUR, 4, legY, 2, 2);
        px(g, FUR, 10, legY, 2, 2);
        px(g, WHITE, 4, legY + 1, 2, 1);
        px(g, WHITE, 10, legY + 1, 2, 1);
        head(g, 4 + bob, m, frame);
        if (pose == Pose.EAT) {
            if (frame % 2 == 0) px(g, MOUTH, 6, 10 + bob, 4, 1);
            int bw = Math.max(1, 4 - t / 8);     // tulang di depan kaki
            px(g, BONE, 6, 14, bw, 1);
            px(g, BONE, 6, 15, Math.min(bw, 1), 1);
            px(g, BONE, 6 + bw - 1, 15, 1, 1);
        } else if (pose == Pose.FALL) {
            px(g, MOUTH, 7, 10 + bob, 2, 1);
        } else if (m == Mood.HAPPY) {
            px(g, TONGUE, 7, 10 + bob, 2, 1);
        }
    }

    private void side(Graphics2D g, int frame) {
        int bob = frame % 2;
        boolean a = frame % 2 == 0;
        px(g, FUR, 2, 8, 1, 1);
        px(g, FUR, 1, 6 + (frame % 2), 1, 3);     // ekor naik
        px(g, FUR, 3, 13, 2, a ? 3 : 2);
        px(g, FUR, 5, 13, 2, a ? 2 : 3);
        px(g, FUR, 8, 13, 2, a ? 3 : 2);
        px(g, FUR, 10, 13, 2, a ? 2 : 3);
        px(g, FUR, 3, 9 + bob, 8, 4);
        px(g, WHITE, 5, 12 + bob, 4, 1);
        px(g, FUR, 9, 5 + bob, 5, 5);
        px(g, DARK, 9, 5 + bob, 2, 4);
        px(g, WHITE, 13, 7 + bob, 2, 3);
        px(g, LINE, 14, 7 + bob, 1, 1);
        px(g, LINE, 12, 6 + bob, 1, 2);
    }

    private void sleep(Graphics2D g, int frame) {
        int b = (frame / 6) % 2;
        px(g, FUR, 2, 12 + b, 9, 4 - b);
        px(g, FUR, 3, 11 + b, 7, 1);
        px(g, FUR, 1, 13, 1, 3);
        px(g, FUR, 9, 11, 5, 5);
        px(g, DARK, 9, 11, 2, 4);
        px(g, WHITE, 12, 13, 2, 2);
        px(g, LINE, 13, 13, 1, 1);
        px(g, LINE, 11, 12, 2, 1);
        px(g, WHITE, 10, 15, 2, 1);
        drawZzz(g, frame, 10, 6);
    }

    private void sit(Graphics2D g, int frame) {
        int w = frame % 2;
        px(g, FUR, 12, 14 + w, 3, 1);            // ekor kibas di lantai
        px(g, FUR, 4, 10, 8, 6);
        px(g, WHITE, 6, 10, 4, 5);
        px(g, FUR, 3, 13, 2, 3);
        px(g, FUR, 11, 13, 2, 3);
        px(g, WHITE, 5, 14, 2, 2);
        px(g, WHITE, 9, 14, 2, 2);
        head(g, 3, Mood.HAPPY, frame);
        px(g, TONGUE, 7, 9, 2, 1 + (frame / 2) % 2);   // ngos-ngosan
    }

    private void playbow(Graphics2D g, int frame) {
        int w = frame % 2;
        px(g, FUR, 1 + w, 5, 1, 3);              // ekor tegak, kibas
        px(g, FUR, 2, 8, 4, 4);                  // pantat naik
        px(g, FUR, 3, 12, 2, 4);
        px(g, FUR, 6, 10, 3, 4);
        px(g, WHITE, 6, 12, 3, 2);
        px(g, FUR, 9, 12, 2, 4);                 // kaki depan menekuk
        px(g, WHITE, 9, 15, 2, 1);
        px(g, FUR, 11, 11, 4, 4);                // kepala rendah
        px(g, DARK, 11, 11, 2, 3);
        px(g, WHITE, 13, 13, 2, 2);
        px(g, LINE, 14, 13, 1, 1);
        px(g, LINE, 13, 12, 1, 1);
        if ((frame / 2) % 2 == 0) px(g, TONGUE, 13, 15, 1, 1);
    }

    @Override
    protected String[] lines(Mood mood) {
        switch (mood) {
            case HAPPY: return Lang.pick(new String[]{"Guk guk", "SERU BANGET", "*kibas ekor*"},
                                         new String[]{"Woof woof", "I'M SO HAPPY", "*wags tail*"});
            case ANGRY: return Lang.pick(new String[]{"Grr. Stop.", "Heii, pelan-pelan", "Udahh"},
                                         new String[]{"Grr. Stop.", "Heyy, easy", "Enoughh"});
            case SAD:   return Lang.pick(new String[]{"*merengek*", "Kenapa?", "plis T_T"},
                                         new String[]{"*whimper*", "Why?", "please T_T"});
            case DIZZY: return Lang.pick(new String[]{"Nooo", "Stopp", "Pusing bangett"},
                                         new String[]{"Spinning", "Oh myy..", "Soo dizzyy"});
            default:    return Lang.pick(new String[]{"Guk??", "Yaaa?", "Ada apa??"},
                                         new String[]{"Woof??", "Yesss?", "What's up??"});
        }
    }
}
