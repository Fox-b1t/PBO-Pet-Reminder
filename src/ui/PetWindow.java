package ui;

import app.Lang;
import pet.Pet;
import pet.Pets;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.util.Random;

import game.Stats;

/**
 * Window transparan tanpa border yang menampilkan pet.
 * Perilaku: jalan, tingkah khas (mandi, loaf, loncat, ...), tidur kalau lama dicuekin, makan,
 * jatuh kalau dilepas di udara, dielus / ditap / digoyang / digeser.
 * Mood mempengaruhi perilaku: senang = lebih aktif, sedih = lambat & sering diam.
 */
public class PetWindow extends JWindow {

    private static final int LOOP_MS = 30;     // fisika & gerak halus
    private static final int ANIM_EVERY = 5;   // 5 loop = 1 tick animasi (150 ms)

    private Pet pet;
    private final Bubble bubble = new Bubble();
    private final MonsterWindow monsterWindow = new MonsterWindow();
    private final JPopupMenu popup = new JPopupMenu();
    private final Random rnd = new Random();
    private final PetPanel panel = new PetPanel();
    private final Timer moodReset;

    private Pet.Pose pose = Pet.Pose.STAND;
    private int poseTicks = 30;       // sisa tick pose
    private int poseT = 0;            // tick sejak pose dimulai
    private int frame = 0;
    private int sub = 0;
    private boolean facingRight = true;
    private boolean dragging = false;
    private boolean falling = false;
    private double vy = 0;
    private double walkAcc = 0;
    private boolean walkEnabled = true;
    private long nextSleepAt;
    private long lastFed = 0;
    private int slowTicks = 0;
    private String lastGreeting = null;          // supaya sapaan jam tidak diulang-ulang
    private Runnable onPetChanged;
    private Runnable onInteraction;              // untuk notifikasi MonsterEvent
    private java.util.function.Supplier<String> tapInfo = () -> null;

    // mengenali goyang / elus / klik beruntun
    private final GestureDetector gestures = new GestureDetector();
    // efek monster: guncang layar
    private int shakeFrames = 0;
    private int shakeIntensity = 6;

    public PetWindow(Pet pet) {
        this.pet = pet;
        setAlwaysOnTop(true);
        setBackground(new Color(0, 0, 0, 0));
        panel.setOpaque(false);
        setContentPane(panel);
        setSize(pet.getSize(), pet.getSize());
        Rectangle a = screenArea();
        setLocation(a.x + a.width - getWidth() - 140, groundY());
        scheduleSleep();

        moodReset = new Timer(4000, e -> this.pet.setMood(Pet.Mood.IDLE));
        moodReset.setRepeats(false);

        installMouse();
        new Timer(LOOP_MS, e -> loop()).start();
        new Timer(20_000, e -> slowTick()).start();
    }

    // ================= API untuk luar =================
    public Pet getPet() { return pet; }
    public JPopupMenu getPopupMenu() { return popup; }
    public Pet.Pose getPose() { return pose; }
    public int getPoseT() { return poseT; }
    public int getFrame() { return frame; }
    public boolean isFacingRight() { return facingRight; }
    public boolean isWalkEnabled() { return walkEnabled; }
    public void setWalkEnabled(boolean b) { walkEnabled = b; if (!b && pose == Pet.Pose.WALK) startPose(Pet.Pose.STAND, 20); }
    public void setOnPetChanged(Runnable r) { onPetChanged = r; }
    public void setOnInteraction(Runnable r) { onInteraction = r; }
    public void setTapInfo(java.util.function.Supplier<String> s) { tapInfo = s; }

    public void setPet(Pet p) {
        this.pet = p;
        startPose(Pet.Pose.STAND, 20);
        refreshSize();
        if (onPetChanged != null) onPetChanged.run();
    }

    // ganti jenis pet, pertahankan ukuran, happiness, dan nama (kalau sudah diubah)
    public void changeSpecies(String key) {
        if (pet.getKey().equals(key)) return;
        Pet old = pet;
        Pet next = Pets.create(key);
        if (!old.hasDefaultName()) next.setName(old.getName());
        next.setScale(old.getScale());
        next.setHappiness(old.getHappiness());
        next.setHunger(old.getHunger());
        next.setEnergy(old.getEnergy());
        next.setAccessory(old.getAccessory());
        setPet(next);
    }

    // dipanggil setelah ukuran pet berubah: window ikut menyesuaikan, posisi kaki tetap
    public void refreshSize() {
        int s = pet.getSize();
        int nx = getX() + (getWidth() - s) / 2;
        setSize(s, s);
        setLocation(clampToScreen(nx, groundY()));
        if (bubble.isVisible()) bubble.follow(anchor());
        panel.repaint();
    }

    // pet bicara biasa (hilang sendiri)
    public void say(String text) {
        bubble.display(text, anchor(), 3000, null, null);
    }

    // pet mengingatkan, dengan tombol Oke / Nanti
    public void remind(String text, Runnable onDone, Runnable onSnooze, Runnable onIgnore) {
        touch();
        pet.setMood(Pet.Mood.IDLE);
        startPose(Pet.Pose.STAND, 40);
        bubble.display(text, anchor(), 15000, onDone, onSnooze, onIgnore);
    }

    // pet senang (dipakai saat quest selesai). levelUp = ikut beraksi
    public void celebrate(String text, boolean levelUp) {
        react(Pet.Mood.HAPPY, text);
        if (levelUp) play();
        else startPose(Pet.Pose.EAT, 30);       // hadiah kecil: pet makan snack
    }

    // sapaan sesuai jam (pagi/siang/sore/malam), dipakai saat app dibuka
    public void greet() {
        lastGreeting = pet.greetingFor(LocalTime.now());
        say(lastGreeting);
    }

    /**
     * Kasih snack: bayar koin, lapar berkurang, pet makan.
     * @return true kalau snack benar-benar diberikan
     */
    public boolean feed(Stats stats) {
        touch();
        if (pet.getHunger() < 15) { say(Lang.t("feed.full")); return false; }
        if (!stats.spend(Stats.SNACK_PRICE)) { say(Lang.t("feed.broke")); return false; }
        pet.eat(45);
        pet.setMood(Pet.Mood.HAPPY);
        startPose(Pet.Pose.EAT, 30);
        say(Lang.t("feed.yum"));
        moodReset.restart();
        return true;
    }

    // pengguna menyelesaikan reminder makan: pet ikut makan ("makan bareng")
    public void eatTogether() {
        touch();
        pet.eat(30);
        pet.setMood(Pet.Mood.HAPPY);
        startPose(Pet.Pose.EAT, 40);
        say(Lang.t("meal.together"));
        moodReset.restart();
    }

    // ajak main: pet memamerkan tingkah khasnya
    public void play() {
        touch();
        pet.setMood(Pet.Mood.IDLE);
        pet.changeHappiness(+4);
        Pet.Pose[] sp = pet.getSpecials();
        Pet.Pose s = sp[rnd.nextInt(sp.length)];
        startPose(s, pet.specialTicks(s));
    }

    // panggil pet ke tengah layar (berguna kalau pet kelihatan hilang)
    public void summon() {
        Rectangle a = screenArea();
        falling = false;
        dragging = false;
        setLocation(a.x + a.width / 2 - getWidth() / 2, groundY());
        startPose(Pet.Pose.STAND, 30);
        say(Lang.t("summon"));
    }

    // efek guncang layar (untuk monster)
    public void shake(int frames, int intensity) {
        shakeFrames = frames;
        shakeIntensity = intensity;
    }

    // peringatan awal monster: monster muncul dari kiri, pet menghadap ke kiri & kaget
    public void monsterWarning(String text, int monsterHp, boolean canSnooze, Runnable onFight, Runnable onSnooze) {
        touch();
        facingRight = false;
        pet.setMood(Pet.Mood.SURPRISED);
        startPose(Pet.Pose.STAND, 60);
        shake(30, 8);
        monsterWindow.appear(monsterHp);
        bubble.display(text, anchor(), 60_000,
                Lang.t("monster.fight"), Lang.t("monster.snooze2h"),
                onFight, canSnooze ? onSnooze : null, null);
        moodReset.restart();
    }

    // monster kena serangan saat quest selesai: pet siap tempur (bukan makan!)
    public void monsterDamaged(int remainingHp, String text) {
        touch();
        facingRight = false;
        monsterWindow.setHp(remainingHp);
        monsterWindow.flashHit();
        pet.setMood(Pet.Mood.ANGRY);
        startPose(Pet.Pose.STAND, 30);
        softSay(text);
        moodReset.restart();
    }

    // monster menembakkan bola api ke arah pet; pet baru kesakitan saat bola api kena badan!
    public void monsterHit(String text) {
        touch();
        facingRight = false;
        pet.setMood(Pet.Mood.SURPRISED);
        monsterWindow.shootFireball(getBounds(), () -> {
            pet.changeHappiness(-8);
            shake(16, 6);
            react(Pet.Mood.DIZZY, text);
        });
    }

    // user tunda 2 jam
    public void monsterPostponed(String text) {
        monsterWindow.disappear();
        say(text);
    }

    // monster kalah (pet lega & senang) atau pergi (pet pingsan sebentar)
    public void monsterEnd(String text, boolean defeated) {
        monsterWindow.disappear();
        if (defeated) {
            touch();
            pet.changeHappiness(+10);
            pet.setMood(Pet.Mood.HAPPY);
            startPose(Pet.Pose.JUMP, 24);
            softSay(text);
            moodReset.restart();
        } else {
            pet.changeHappiness(-12);
            shake(15, 5);
            touch();
            pet.setMood(Pet.Mood.DIZZY);
            startPose(Pet.Pose.SLEEP, 45);
            softSay(text);
            moodReset.restart();
        }
    }

    // ================= Loop: fisika, gerak, pose =================
    private Rectangle screenArea() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    }

    private int groundY() {
        Rectangle a = screenArea();
        return a.y + a.height - getHeight();
    }

    private Point clampToScreen(int x, int y) {
        Rectangle a = screenArea();
        int cx = Math.max(a.x, Math.min(x, a.x + a.width - getWidth()));
        int cy = Math.max(a.y, Math.min(y, a.y + a.height - getHeight()));
        return new Point(cx, cy);
    }

    private Rectangle anchor() {
        Rectangle b = getBounds();
        int off = pet.getTopOffset();
        b.y += off;
        b.height -= off;
        return b;
    }

    private void loop() {
        // efek guncang (monster)
        if (shakeFrames > 0) {
            shakeFrames--;
            int dx = (rnd.nextInt(shakeIntensity * 2 + 1) - shakeIntensity);
            int dy = (rnd.nextInt(shakeIntensity * 2 + 1) - shakeIntensity);
            int gY = groundY();
            setLocation(clampToScreen(getX() + dx, gY + dy));
            if (shakeFrames == 0) setLocation(getX(), gY);
        }

        // jatuh karena gravitasi
        if (falling && !dragging) {
            vy = Math.min(vy + 1.5, 45);
            int ground = groundY();
            int ny = getY() + (int) vy;
            if (ny >= ground) {
                ny = ground;
                falling = false;
                double speed = vy;
                vy = 0;
                setLocation(getX(), ny);
                land(speed);
            } else {
                setLocation(getX(), ny);
            }
        }
        // jalan halus — kecepatan dipengaruhi mood
        if (!dragging && !falling && pose == Pet.Pose.WALK && !bubble.isVisible()) {
            double speedMult = moodSpeedMultiplier();
            walkAcc += Math.max(2, getWidth() / 12) * speedMult / (double) ANIM_EVERY;
            int d = (int) walkAcc;
            walkAcc -= d;
            if (d != 0) {
                Rectangle a = screenArea();
                int nx = getX() + (facingRight ? d : -d);
                if (nx < a.x) { nx = a.x; facingRight = true; }
                else if (nx > a.x + a.width - getWidth()) { nx = a.x + a.width - getWidth(); facingRight = false; }
                setLocation(nx, getY());
            }
        }
        if (++sub % ANIM_EVERY == 0) animTick();
        if (bubble.isVisible()) bubble.follow(anchor());
        panel.repaint();
    }

    // mood mempengaruhi kecepatan jalan
    private double moodSpeedMultiplier() {
        if (pet.getHappiness() > 80) return 1.3;    // senang = lincah
        if (pet.getHappiness() < 30) return 0.6;    // sedih = lambat
        return 1.0;
    }

    private void animTick() {
        frame++;
        poseT++;
        if (dragging || falling) return;

        // lompatan = window naik turun
        int ground = groundY();
        if (pose == Pet.Pose.JUMP) setLocation(getX(), ground - pet.jumpOffset(poseT));
        else if (getY() != ground && shakeFrames == 0) setLocation(getX(), ground);

        long now = System.currentTimeMillis();
        if (pose == Pet.Pose.SLEEP) {
            if (--poseTicks <= 0) { scheduleSleep(); startPose(Pet.Pose.STAND, 25); }
            return;
        }
        if (now >= nextSleepAt && !bubble.isVisible() && pet.getMood() == Pet.Mood.IDLE) {
            startPose(Pet.Pose.SLEEP, 300 + rnd.nextInt(300));
            return;
        }
        if (bubble.isVisible() && pose == Pet.Pose.WALK) startPose(Pet.Pose.STAND, 20);
        if (--poseTicks <= 0) pickPose();
    }

    private void pickPose() {
        if (pet.getMood() != Pet.Mood.IDLE) { poseTicks = 10; return; }
        int r = rnd.nextInt(100);
        Pet.Pose[] sp = pet.getSpecials();

        // Mood mempengaruhi pilihan pose
        int walkChance = walkEnabled ? 40 : 0;
        int specialChance = 30;
        if (pet.getHappiness() > 80) {
            // Senang: lebih sering main (special poses)
            specialChance = 50;
            walkChance = walkEnabled ? 30 : 0;
        } else if (pet.getHappiness() < 30) {
            // Sedih: lebih sering diam
            walkChance = walkEnabled ? 20 : 0;
            specialChance = 15;
        }

        if (r < walkChance) {
            facingRight = rnd.nextBoolean();
            startPose(Pet.Pose.WALK, 15 + rnd.nextInt(40));
        } else if (r < walkChance + specialChance) {
            Pet.Pose s = sp[rnd.nextInt(sp.length)];
            startPose(s, pet.specialTicks(s) + rnd.nextInt(10));
        } else {
            startPose(Pet.Pose.STAND, 20 + rnd.nextInt(40));
        }
    }

    private void startPose(Pet.Pose p, int ticks) {
        pose = p;
        poseTicks = ticks;
        poseT = 0;
        walkAcc = 0;
    }

    private void land(double speed) {
        if (speed > 34) {
            pet.changeHappiness(-2);
            react(Pet.Mood.DIZZY, Lang.t("fall.hard"));
        } else {
            startPose(Pet.Pose.STAND, 20);
        }
    }

    private void scheduleSleep() {
        // Pet sedih, ngantuk, atau sudah malam = lebih cepat tidur
        boolean tired = pet.getHappiness() < 30 || pet.isSleepy() || Pet.isNight(LocalTime.now());
        int base = tired ? 30_000 : 90_000;
        int range = tired ? 40_000 : 90_000;
        nextSleepAt = System.currentTimeMillis() + base + rnd.nextInt(range);
    }

    // dipanggil tiap ada interaksi: bangunkan pet dan tunda tidur
    private void touch() {
        scheduleSleep();
        if (pose == Pet.Pose.SLEEP) startPose(Pet.Pose.STAND, 25);
        if (onInteraction != null) onInteraction.run();
    }

    /** Tiap 20 detik; tiap 3x (1 menit) happiness turun sedikit.
     *  Pet juga menunjukkan mood secara spontan. */
    private void slowTick() {
        if (++slowTicks % 3 != 0) return;
        pet.passMinute(pose == Pet.Pose.SLEEP);
        boolean free = pose != Pet.Pose.SLEEP && !bubble.isVisible() && !dragging && !falling;

        // Ganti waktu (pagi -> siang, dst.): pet menyapa sekali
        String greeting = pet.greetingFor(LocalTime.now());
        if (free && !greeting.equals(lastGreeting)) {
            lastGreeting = greeting;
            softSay(greeting);
            return;
        }
        // Lapar: pet ngode minta snack
        if (free && pet.isHungry() && rnd.nextInt(4) == 0) {
            react(Pet.Mood.SAD, rnd.nextBoolean() ? Lang.t("need.hungry.1") : Lang.t("need.hungry.2"));
            return;
        }
        // Ngantuk atau sudah malam: pamit tidur
        if (free && (pet.isSleepy() || Pet.isNight(LocalTime.now())) && rnd.nextInt(4) == 0) {
            softSay(Lang.t(pet.isSleepy() ? "need.sleepy.1" : "need.night"));
            startPose(Pet.Pose.SLEEP, 400 + rnd.nextInt(300));
            return;
        }

        // Pet sedih dan sendirian
        if (pet.getHappiness() < 30 && pose != Pet.Pose.SLEEP && !bubble.isVisible()
                && !dragging && !falling && rnd.nextInt(3) == 0) {
            String[] lonely = Lang.pick(
                    new String[]{Lang.t("pet.lonely.1"), Lang.t("pet.lonely.2"), Lang.t("pet.lonely.3")},
                    new String[]{Lang.t("pet.lonely.1"), Lang.t("pet.lonely.2"), Lang.t("pet.lonely.3")});
            react(Pet.Mood.SAD, lonely[rnd.nextInt(lonely.length)]);
        }

        // Pet sangat senang: kadang bersenandung
        if (pet.getHappiness() > 80 && pose != Pet.Pose.SLEEP && !bubble.isVisible()
                && !dragging && !falling && rnd.nextInt(5) == 0) {
            String[] happy = Lang.pick(
                    new String[]{Lang.t("pet.happy.idle.1"), Lang.t("pet.happy.idle.2"), Lang.t("pet.happy.idle.3")},
                    new String[]{Lang.t("pet.happy.idle.1"), Lang.t("pet.happy.idle.2"), Lang.t("pet.happy.idle.3")});
            softSay(happy[rnd.nextInt(happy.length)]);
        }
    }

    // ================= Interaksi =================
    private void softSay(String text) {
        if (!bubble.isSticky()) bubble.display(text, anchor(), 2500, null, null);
    }

    private void react(Pet.Mood mood, String text) {
        touch();
        pet.setMood(mood);
        if (pose != Pet.Pose.STAND && !dragging && !falling) startPose(Pet.Pose.STAND, 30);
        softSay(text);
        moodReset.restart();
    }

    private void onTap() {
        String info = tapInfo.get();
        if (info != null) { touch(); softSay(info); return; }
        if (gestures.tap(System.currentTimeMillis())) {
            pet.changeHappiness(-3);
            react(Pet.Mood.ANGRY, pet.react(Pet.Mood.ANGRY));
        } else {
            react(Pet.Mood.HAPPY, pet.react(Pet.Mood.IDLE));
        }
    }

    private void onPetted() {
        pet.changeHappiness(+5);
        react(Pet.Mood.HAPPY, pet.react(Pet.Mood.HAPPY));
    }

    private void onShaken() {
        pet.changeHappiness(-5);
        Pet.Mood[] options = {Pet.Mood.ANGRY, Pet.Mood.SAD, Pet.Mood.DIZZY};
        Pet.Mood m = options[rnd.nextInt(options.length)];
        pet.setMood(m);
        softSay(pet.react(m));
        moodReset.restart();
    }

    private void installMouse() {
        MouseAdapter ma = new MouseAdapter() {
            Point pressScreen, winStart;
            boolean moved, popupShown;

            @Override public void mousePressed(MouseEvent e) {
                popupShown = false;
                touch();
                if (e.isPopupTrigger()) { showPopup(e); return; }
                pressScreen = e.getLocationOnScreen();
                winStart = getLocation();
                moved = false;
                gestures.startDrag(e.getXOnScreen(), System.currentTimeMillis());
            }

            @Override public void mouseDragged(MouseEvent e) {
                if (popupShown || pressScreen == null) return;
                int dx = e.getXOnScreen() - pressScreen.x;
                int dy = e.getYOnScreen() - pressScreen.y;
                if (!moved && Math.abs(dx) + Math.abs(dy) > 4) moved = true;
                if (!moved) return;
                if (!dragging) {                       // baru diangkat: pet kaget
                    dragging = true;
                    falling = false;
                    startPose(Pet.Pose.FALL, 99999);
                }
                setLocation(clampToScreen(winStart.x + dx, winStart.y + dy));

                if (gestures.dragTo(e.getXOnScreen(), System.currentTimeMillis())) onShaken();
            }

            @Override public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) { showPopup(e); return; }
                if (dragging) {
                    dragging = false;
                    setLocation(clampToScreen(getX(), getY()));
                    if (getY() < groundY() - 2) { falling = true; vy = 0; }    // jatuh ke bawah
                    else startPose(Pet.Pose.STAND, 20);
                } else if (!popupShown && !moved) {
                    onTap();
                }
                pressScreen = null;
            }

            @Override public void mouseMoved(MouseEvent e) {
                if (gestures.mouseMoved(e.getPoint(), System.currentTimeMillis())) onPetted();
            }

            @Override public void mouseExited(MouseEvent e) { gestures.mouseExited(); }

            private void showPopup(MouseEvent e) {
                popupShown = true;
                popup.show(e.getComponent(), e.getX(), e.getY());
            }
        };
        panel.addMouseListener(ma);
        panel.addMouseMotionListener(ma);
    }

    // ================= Gambar =================
    private class PetPanel extends JPanel {
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setComposite(AlphaComposite.Clear);          // bersihkan biar nggak ada "jejak"
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setComposite(AlphaComposite.SrcOver);
            if (!facingRight) { g.translate(getWidth(), 0); g.scale(-1, 1); }
            pet.draw(g, pose, frame, poseT);
            pet.drawAccessory(g, pose, frame, poseT);
            g.dispose();
        }
    }
}
