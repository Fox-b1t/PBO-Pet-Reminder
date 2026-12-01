package reminder;

import javax.swing.Timer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// mengecek semua reminder tiap beberapa detik, lalu memberi tahu Listener (pet)
public class ReminderManager {

    public interface Listener {
        void onReminder(Reminder reminder, String message);
    }

    private static final long COOLDOWN_MS = 60_000;   // jeda minimal antar popup

    private final List<Reminder> reminders = new ArrayList<>();
    private final Listener listener;
    private final Timer timer;
    private boolean doNotDisturb = false;
    private boolean focusMode = false;
    private long lastPopup = 0;

    public ReminderManager(Listener listener) {
        this.listener = listener;
        this.timer = new Timer(10_000, e -> check());
    }

    public void start() { timer.start(); }
    public void stop() { timer.stop(); }

    public void add(Reminder r) { reminders.add(r); }
    public void remove(Reminder r) { reminders.remove(r); }
    public void replace(int index, Reminder r) { reminders.set(index, r); }
    public void clear() { reminders.clear(); }
    public List<Reminder> getReminders() { return Collections.unmodifiableList(reminders); }

    // reminder aktif yang paling dekat waktunya (null kalau tidak ada)
    public Reminder findNext(LocalDateTime now) {
        Reminder best = null;
        LocalDateTime bestAt = null;
        for (Reminder r : reminders) {
            if (!r.isEnabled()) continue;
            LocalDateTime at = r.getNextDue(now);
            if (at != null && (bestAt == null || at.isBefore(bestAt))) { best = r; bestAt = at; }
        }
        return best;
    }

    // jumlah reminder yang sedang aktif
    public int countEnabled() {
        int n = 0;
        for (Reminder r : reminders) if (r.isEnabled()) n++;
        return n;
    }

    public boolean isDoNotDisturb() { return doNotDisturb; }
    public void setDoNotDisturb(boolean dnd) { this.doNotDisturb = dnd; }
    public boolean isFocusMode() { return focusMode; }
    public void setFocusMode(boolean on) { this.focusMode = on; }

    private void check() {
        if (doNotDisturb || focusMode) return;
        if (System.currentTimeMillis() - lastPopup < COOLDOWN_MS) return;
        LocalDateTime now = LocalDateTime.now();
        for (Reminder r : reminders) {
            if (r.shouldFire(now)) {
                fire(r, now);
                return;                 // satu popup per pengecekan, biar nggak ganggu
            }
        }
    }

    // dipakai untuk tombol "Tes reminder" (mengabaikan jadwal)
    public void fireNow(Reminder r) {
        fire(r, LocalDateTime.now());
    }

    private void fire(Reminder r, LocalDateTime now) {
        r.markFired(now);
        lastPopup = System.currentTimeMillis();
        listener.onReminder(r, r.getMessage(now));
    }
}
