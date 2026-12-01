package app;

import game.FocusTimer;
import game.MonsterEvent;
import game.Stats;
import pet.Pets;
import reminder.DailyReminder;
import reminder.DeadlineReminder;
import reminder.IntervalReminder;
import reminder.Reminder;
import reminder.ReminderManager;
import ui.PetWindow;
import ui.ReminderDialog;
import ui.Tray;
import ui.settings.AppWindow;

import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    // simpan semua data. Storage cukup menerima data pet, bukan jendela tampilannya
    private static void saveAll(PetWindow pw, ReminderManager manager, Stats stats) {
        Storage.save(pw.getPet(), pw.isWalkEnabled(), manager, stats);
    }

    // reminder soal makan (bawaan atau buatan sendiri yang menyebut makan/sarapan)
    static boolean isMealReminder(Reminder r) {
        String m = r.getBaseMessage().toLowerCase();
        for (String w : new String[]{"makan", "sarapan", "breakfast", "lunch", "dinner", "eat"})
            if (m.contains(w)) return true;
        return false;
    }

    /** Reminder bawaan (sesuai bahasa yang aktif) supaya app langsung berguna tanpa setting.
     *  Deadline contoh selalu 7 hari dari sekarang, jadi tidak pernah basi. */
    public static List<Reminder> defaultReminders() {
        List<Reminder> list = new ArrayList<>();
        list.add(new DailyReminder(Lang.t("def.breakfast"), LocalTime.of(7, 30)));
        list.add(new DailyReminder(Lang.t("def.lunch"), LocalTime.of(12, 0)));
        list.add(new DailyReminder(Lang.t("def.dinner"), LocalTime.of(19, 0)));
        list.add(new IntervalReminder(Lang.t("def.water"), 60));
        list.add(new IntervalReminder(Lang.t("def.break"), 90));
        list.add(new DeadlineReminder(Lang.t("def.project"), LocalDate.now().plusDays(7).atTime(23, 59)));
        return list;
    }

    // sapaan pertama: perkenalan, "kangen" kalau lama ditinggal, atau sapaan sesuai jam
    private static void greetOnStart(PetWindow pw, boolean firstRun, long lastSeen) {
        if (firstRun || lastSeen <= 0) { pw.say(Lang.t("greet", pw.getPet().getName())); return; }
        long minutesAway = Duration.ofMillis(System.currentTimeMillis() - lastSeen).toMinutes();
        pw.getPet().passTimeAway(minutesAway);
        if (minutesAway >= 60) pw.say(Lang.t("welcome.back", Lang.duration(Duration.ofMinutes(minutesAway))));
        else pw.greet();
    }

    private static void start() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { }

        Properties props = Storage.load();
        boolean firstRun = props.isEmpty();
        Lang.setByCode(props.getProperty("lang"));
        Stats stats = new Stats();
        stats.load(props);

        PetWindow[] pwh = new PetWindow[1];          // supaya bisa dipakai di lambda sebelum dibuat
        ReminderManager[] mgh = new ReminderManager[1];
        MonsterEvent[] meh = new MonsterEvent[1];

        ReminderManager manager = new ReminderManager((reminder, message) -> {
            if (meh[0] != null && meh[0].isActive()) return;
            PetWindow pw = pwh[0];
            pw.remind(message,
                    () -> {                         // klik "Selesai"
                        int beforeCoins = stats.getCoins();
                        boolean up = stats.complete();
                        int earned = stats.getCoins() - beforeCoins;
                        if (meh[0] != null) meh[0].clearPending(reminder);
                        pw.getPet().changeHappiness(+6);
                        pw.celebrate(up ? Lang.t("levelup", stats.getLevel())
                                        : Lang.t("done.streak", earned, stats.getStreak()), up);
                        if (isMealReminder(reminder)) {          // reminder makan: pet ikut makan
                            Timer t = new Timer(3200, ev -> pw.eatTogether());
                            t.setRepeats(false);
                            t.start();
                        }
                        saveAll(pw, mgh[0], stats);
                    },
                    () -> {                         // klik "Nanti"
                        reminder.snooze(10, LocalDateTime.now());
                        if (meh[0] != null) meh[0].addPending(reminder);
                        pw.say(Lang.t("snoozed"));
                    },
                    () -> {                         // diabaikan: streak putus + masuk pending
                        stats.breakStreak();
                        if (meh[0] != null) meh[0].addPending(reminder);
                    });
        });
        mgh[0] = manager;

        (firstRun ? defaultReminders() : Storage.readReminders(props)).forEach(manager::add);
        manager.setDoNotDisturb(Boolean.parseBoolean(props.getProperty("dnd", "false")));

        PetWindow petWindow = new PetWindow(Storage.readPet(props));
        petWindow.getPet().setAccessory(stats.getEquippedAccessory());
        petWindow.setWalkEnabled(Boolean.parseBoolean(props.getProperty("pet.walk", "true")));
        pwh[0] = petWindow;

        MonsterEvent monster = new MonsterEvent(manager, new MonsterEvent.Listener() {
            @Override public void onMonsterWarning(int monsterHp, boolean canSnooze) {
                petWindow.monsterWarning(Lang.t("monster.appear"), monsterHp, canSnooze,
                        () -> meh[0].acceptBattle(),
                        () -> meh[0].postponeBattle());
            }
            @Override public void onMonsterChallenge(Reminder quest, int remaining, int monsterHp) {
                String msg = Lang.t("monster.challenge", quest.getBaseMessage(), remaining);
                petWindow.remind(msg,
                        () -> {
                            quest.markFired(LocalDateTime.now());
                            stats.completeMonsterTask();
                            petWindow.getPet().changeHappiness(+8);
                            meh[0].questCompleted();
                            saveAll(petWindow, manager, stats);
                        },
                        () -> {
                            quest.snooze(10, LocalDateTime.now());
                            meh[0].questSnoozed();
                        },
                        () -> meh[0].questSnoozed());
            }
            @Override public void onMonsterDamaged(int remaining, int monsterHp) {
                petWindow.monsterDamaged(remaining, Lang.t("monster.damaged", remaining));
            }
            @Override public void onMonsterDefeated() {
                stats.defeatMonster();
                petWindow.monsterEnd(Lang.t("monster.defeated"), true);
                saveAll(petWindow, manager, stats);
            }
            @Override public void onMonsterAttack() {
                stats.monsterDamage();
                petWindow.monsterHit(Lang.t("monster.attack"));
                saveAll(petWindow, manager, stats);
            }
            @Override public void onMonsterFled() {
                stats.monsterDamage();
                petWindow.monsterEnd(Lang.t("monster.fled"), false);
                saveAll(petWindow, manager, stats);
            }
            @Override public void onMonsterPostponed() {
                petWindow.monsterPostponed(Lang.t("monster.postponed"));
            }
        });
        meh[0] = monster;

        FocusTimer focus = new FocusTimer(manager, new FocusTimer.Listener() {
            @Override public void onStart(int minutes) { petWindow.say(Lang.t("focus.say.start", minutes)); }
            @Override public void onFinish() {
                boolean up = stats.completeFocus();
                petWindow.getPet().changeHappiness(+8);
                petWindow.celebrate(up ? Lang.t("levelup", stats.getLevel()) : Lang.t("focus.say.end"), up);
                saveAll(petWindow, manager, stats);
            }
            @Override public void onCancel() { petWindow.say(Lang.t("focus.say.cancel")); }
        });
        petWindow.setTapInfo(() -> focus.isRunning()
                ? Lang.t("focus.say.left", FocusTimer.format(focus.getRemainingSeconds())) : null);

        AppWindow app = new AppWindow(petWindow, manager, stats, focus);
        Runnable openSettings = () -> { app.refresh(); app.setVisible(true); app.toFront(); };

        petWindow.setOnPetChanged(() -> {
            Tray.refreshIcon(petWindow.getPet());
            app.updateIcon();
            saveAll(petWindow, manager, stats);
        });

        // ----- Menu klik kanan pada pet (disusun ulang saat bahasa berganti) -----
        JPopupMenu menu = petWindow.getPopupMenu();
        JCheckBoxMenuItem dnd = new JCheckBoxMenuItem();
        menu.addPopupMenuListener(new PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(PopupMenuEvent e) { dnd.setSelected(manager.isDoNotDisturb()); }
            @Override public void popupMenuWillBecomeInvisible(PopupMenuEvent e) { }
            @Override public void popupMenuCanceled(PopupMenuEvent e) { }
        });
        dnd.addActionListener(e -> {
            manager.setDoNotDisturb(dnd.isSelected());
            if (dnd.isSelected()) monster.cancel();
            petWindow.say(Lang.t(dnd.isSelected() ? "dnd.on" : "dnd.off"));
            saveAll(petWindow, manager, stats);
        });

        Runnable buildMenu = () -> {
            menu.removeAll();
            JMenuItem open = new JMenuItem(Lang.t("menu.settings"));
            open.addActionListener(e -> openSettings.run());

            JMenuItem once = new JMenuItem(Lang.t("menu.once"));
            once.addActionListener(e -> {
                Reminder r = ReminderDialog.show(null, null, "once");
                if (r != null) { manager.add(r); app.refresh(); saveAll(petWindow, manager, stats); }
            });

            JMenuItem focusItem = new JMenuItem(Lang.t(focus.isRunning() ? "menu.focus.stop" : "menu.focus.start"));
            focusItem.addActionListener(e -> { if (focus.isRunning()) focus.cancel(); else focus.start(25); });

            JMenuItem feed = new JMenuItem(Lang.t("feed.menu", Stats.SNACK_PRICE));
            feed.addActionListener(e -> { if (petWindow.feed(stats)) { app.refresh(); saveAll(petWindow, manager, stats); } });

            JMenuItem test = new JMenuItem(Lang.t("menu.test"));
            test.addActionListener(e -> {
                List<Reminder> all = manager.getReminders();
                if (!all.isEmpty()) manager.fireNow(all.get((int) (Math.random() * all.size())));
            });

            JMenuItem testMonster = new JMenuItem(Lang.t("menu.monster"));
            testMonster.addActionListener(e -> monster.forceCheck());

            dnd.setText(Lang.t("menu.dnd"));

            JMenuItem swap = new JMenuItem(Lang.t("menu.swap"));
            swap.addActionListener(e -> {
                int i = 0;
                for (int k = 0; k < Pets.KEYS.length; k++) if (Pets.KEYS[k].equals(petWindow.getPet().getKey())) i = k;
                petWindow.changeSpecies(Pets.KEYS[(i + 1) % Pets.KEYS.length]);
                petWindow.say(Lang.t("hello.pet", petWindow.getPet().getName()));
            });

            JMenuItem quit = new JMenuItem(Lang.t("menu.quit"));
            quit.addActionListener(e -> System.exit(0));

            menu.add(open);
            menu.add(once);
            menu.add(feed);
            menu.add(focusItem);
            menu.add(dnd);
            menu.add(swap);
            menu.add(test);
            menu.add(testMonster);
            menu.addSeparator();
            menu.add(quit);
        };
        buildMenu.run();
        Lang.onChange(buildMenu);
        // label "mulai/hentikan fokus" ikut kondisi
        menu.addPopupMenuListener(new PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(PopupMenuEvent e) { buildMenu.run(); }
            @Override public void popupMenuWillBecomeInvisible(PopupMenuEvent e) { }
            @Override public void popupMenuCanceled(PopupMenuEvent e) { }
        });

        // ----- Simpan otomatis -----
        new Timer(60_000, e -> saveAll(petWindow, manager, stats)).start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> saveAll(petWindow, manager, stats)));

        Tray.install(petWindow, manager, openSettings);
        petWindow.setVisible(true);
        manager.start();
        monster.start();
        greetOnStart(petWindow, firstRun, Storage.readLastSeen(props));
    }
}
