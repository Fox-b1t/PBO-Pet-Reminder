package reminder;

import java.time.LocalDateTime;
import java.util.Properties;

// kelas abstrak reminder. Subclass menentukan KAPAN reminder harus muncul (isDue)
public abstract class Reminder {

    private final String message;
    private boolean enabled = true;
    private LocalDateTime snoozedUntil;
    protected LocalDateTime lastFired;

    protected Reminder(String message) {
        this.message = message;
    }

    public String getBaseMessage() { return message; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    // pesan yang ditampilkan (boleh di-override, misal Deadline menghitung sisa waktu)
    public String getMessage(LocalDateTime now) { return message; }

    // kunci jenis untuk penyimpanan: daily / interval / deadline
    public abstract String getKey();
    // nama jenis untuk ditampilkan (sesuai bahasa)
    public abstract String getTypeLabel();
    // jadwal singkat untuk ditampilkan di tabel
    public abstract String getSchedule();

    public String describe() { return getTypeLabel() + " " + getSchedule() + "  -  " + message; }

    // simpan ke Properties; subclass menambah datanya sendiri (panggil super.save)
    public void save(Properties p, String prefix) {
        p.setProperty(prefix + "type", getKey());
        p.setProperty(prefix + "message", message);
        p.setProperty(prefix + "enabled", String.valueOf(enabled));
    }

    protected abstract boolean isDue(LocalDateTime now);

    // kapan reminder ini akan muncul berikutnya (null kalau tidak akan muncul lagi)
    public abstract LocalDateTime getNextDue(LocalDateTime now);

    public final boolean shouldFire(LocalDateTime now) {
        if (!enabled) return false;
        if (snoozedUntil != null) return !now.isBefore(snoozedUntil);
        return isDue(now);
    }

    public void markFired(LocalDateTime now) {
        lastFired = now;
        snoozedUntil = null;
    }

    public void snooze(int minutes, LocalDateTime now) {
        snoozedUntil = now.plusMinutes(minutes);
    }

    @Override public String toString() { return describe(); }
}
