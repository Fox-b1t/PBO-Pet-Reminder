package game;

import reminder.DeadlineReminder;
import reminder.Reminder;
import reminder.ReminderManager;

import javax.swing.Timer;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sistem monster:
 * - Melacak task yang ditunda/diabaikan (daftar pending).
 * - Pemicu: maksimal 1x sehari, jika ada >= 3 task pending yang sudah lewat >= 2 jam.
 * - Tidak muncul saat Fokus / DND / Crunch (ada Deadline <= 24 jam).
 * - Peringatan awal: [Lawan sekarang] atau [Nanti 2 jam] (maks 2x tunda/hari).
 * - Jika dibiarkan 30 menit -> monster pergi dengan penalti kecil (pet pingsan sebentar, bukan reset).
 */
public class MonsterEvent {

    public interface Listener {
        // peringatan awal: monster muncul di kiri, user pilih Lawan / Nanti 2 jam
        void onMonsterWarning(int monsterHp, boolean canSnooze);
        // ajukan satu task pending ke user
        void onMonsterChallenge(Reminder quest, int remaining, int monsterHp);
        // user menyelesaikan quest saat monster -> monster kena damage
        void onMonsterDamaged(int remaining, int monsterHp);
        // monster dikalahkan!
        void onMonsterDefeated();
        // user menunda quest saat monster -> monster menembak bola api
        void onMonsterAttack();
        // monster pergi karena kalah/timeout/semua ditunda -> pet pingsan sebentar
        void onMonsterFled();
        // user memilih tunda 2 jam
        void onMonsterPostponed();
    }

    private static final int MIN_PENDING = 3;
    private static final long PENDING_AGE_HOURS = 2;
    private static final int MAX_DAILY_SNOOZE = 2;
    private static final long TIMEOUT_MS = 30 * 60 * 1000L; // 30 menit tidak direspon

    private final ReminderManager manager;
    private final Listener listener;
    private final Timer checkTimer;
    private final Timer abandonTimer;

    private final Map<Reminder, LocalDateTime> pendingSince = new LinkedHashMap<>();

    private boolean active = false;
    private int monsterHp = 0;
    private List<Reminder> battleQuests = new ArrayList<>();
    private int currentQuestIndex = 0;

    private LocalDate lastMonsterDate = null;
    private LocalDate snoozeDate = null;
    private int dailySnoozes = 0;
    private long postponeUntil = 0;

    public MonsterEvent(ReminderManager manager, Listener listener) {
        this.manager = manager;
        this.listener = listener;
        this.checkTimer = new Timer(5 * 60 * 1000, e -> check());
        this.abandonTimer = new Timer((int) TIMEOUT_MS, e -> onAbandonTimeout());
        this.abandonTimer.setRepeats(false);
    }

    public void start() { checkTimer.start(); }
    public void stop() { checkTimer.stop(); abandonTimer.stop(); }
    public boolean isActive() { return active; }
    public int getMonsterHp() { return monsterHp; }

    // catat task ke daftar pending (saat di-snooze atau diabaikan)
    public void addPending(Reminder r) {
        if (r != null) pendingSince.putIfAbsent(r, LocalDateTime.now());
    }

    // hapus task dari daftar pending (saat diselesaikan)
    public void clearPending(Reminder r) {
        pendingSince.remove(r);
    }

    public int getPendingCount() { return pendingSince.size(); }

    // mode crunch: apakah ada DeadlineReminder aktif dalam 24 jam ke depan?
    private boolean isCrunchTime(LocalDateTime now) {
        for (Reminder r : manager.getReminders()) {
            if (!r.isEnabled()) continue;
            if (r instanceof DeadlineReminder) {
                Duration left = Duration.between(now, ((DeadlineReminder) r).getDeadline());
                if (!left.isNegative() && left.toHours() <= 24) return true;
            }
        }
        return false;
    }

    private List<Reminder> findEligiblePending(LocalDateTime now) {
        List<Reminder> list = new ArrayList<>();
        for (Map.Entry<Reminder, LocalDateTime> e : pendingSince.entrySet()) {
            Reminder r = e.getKey();
            if (!r.isEnabled()) continue;
            if (Duration.between(e.getValue(), now).toHours() >= PENDING_AGE_HOURS) {
                list.add(r);
            }
        }
        return list;
    }

    private void check() {
        if (active) return;
        if (manager.isDoNotDisturb() || manager.isFocusMode()) return;

        long nowMs = System.currentTimeMillis();
        if (nowMs < postponeUntil) return;

        LocalDate today = LocalDate.now();
        if (today.equals(lastMonsterDate)) return; // maksimal 1x sehari

        LocalDateTime now = LocalDateTime.now();
        if (isCrunchTime(now)) return; // mode crunch: monster menunggu

        List<Reminder> eligible = findEligiblePending(now);
        if (eligible.size() < MIN_PENDING) return;

        lastMonsterDate = today;
        startWarning(eligible);
    }

    // tombol "Summon monster" untuk demo presentasi
    public void forceCheck() {
        if (active) return;
        List<Reminder> list = new ArrayList<>(pendingSince.keySet());
        if (list.isEmpty()) {
            for (Reminder r : manager.getReminders()) {
                if (r.isEnabled()) list.add(r);
            }
        }
        if (!list.isEmpty()) startWarning(list);
    }

    private void startWarning(List<Reminder> quests) {
        active = true;
        battleQuests = new ArrayList<>(quests);
        currentQuestIndex = 0;
        monsterHp = battleQuests.size();
        abandonTimer.restart();

        LocalDate today = LocalDate.now();
        if (!today.equals(snoozeDate)) {
            snoozeDate = today;
            dailySnoozes = 0;
        }
        listener.onMonsterWarning(monsterHp, dailySnoozes < MAX_DAILY_SNOOZE);
    }

    // user klik [Lawan sekarang]
    public void acceptBattle() {
        if (!active) return;
        abandonTimer.restart();
        nextChallenge();
    }

    // user klik [Nanti 2 jam]
    public void postponeBattle() {
        if (!active) return;
        abandonTimer.stop();
        active = false;
        dailySnoozes++;
        postponeUntil = System.currentTimeMillis() + 2 * 60 * 60 * 1000L;
        lastMonsterDate = null; // boleh muncul lagi setelah 2 jam
        listener.onMonsterPostponed();
    }

    // user menyelesaikan quest saat monster menyerang
    public void questCompleted() {
        if (!active) return;
        abandonTimer.restart();
        if (currentQuestIndex < battleQuests.size()) {
            pendingSince.remove(battleQuests.get(currentQuestIndex));
        }
        monsterHp--;
        currentQuestIndex++;
        if (monsterHp <= 0 || currentQuestIndex >= battleQuests.size()) {
            abandonTimer.stop();
            active = false;
            listener.onMonsterDefeated();
        } else {
            listener.onMonsterDamaged(monsterHp, battleQuests.size());
            scheduleNextChallenge(1800);
        }
    }

    // user menolak/menunda quest saat monster
    public void questSnoozed() {
        if (!active) return;
        abandonTimer.restart();
        listener.onMonsterAttack();
        currentQuestIndex++;
        if (currentQuestIndex >= battleQuests.size()) {
            abandonTimer.stop();
            active = false;
            scheduleFlee(1600);
        } else {
            scheduleNextChallenge(1800);
        }
    }

    // tampilkan quest berikutnya ke user
    public void nextChallenge() {
        if (!active || currentQuestIndex >= battleQuests.size()) return;
        Reminder r = battleQuests.get(currentQuestIndex);
        listener.onMonsterChallenge(r, battleQuests.size() - currentQuestIndex, monsterHp);
    }

    private void onAbandonTimeout() {
        if (!active) return;
        active = false;
        listener.onMonsterFled();
    }

    private void scheduleNextChallenge(int delayMs) {
        Timer t = new Timer(delayMs, e -> nextChallenge());
        t.setRepeats(false);
        t.start();
    }

    private void scheduleFlee(int delayMs) {
        Timer t = new Timer(delayMs, e -> listener.onMonsterFled());
        t.setRepeats(false);
        t.start();
    }

    // batalkan event monster (misalnya user masuk DND/Focus mode)
    public void cancel() {
        if (active) {
            abandonTimer.stop();
            active = false;
            listener.onMonsterPostponed();
        }
    }
}
