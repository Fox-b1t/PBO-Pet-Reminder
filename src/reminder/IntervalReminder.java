package reminder;

import app.Lang;

import java.time.LocalDateTime;
import java.util.Properties;

// muncul berulang tiap N menit (contoh: minum air)
public class IntervalReminder extends Reminder {

    private final int minutes;

    public IntervalReminder(String message, int minutes) {
        super(message);
        this.minutes = minutes;
        this.lastFired = LocalDateTime.now();   // hitung dari saat app dibuka
    }

    public int getMinutes() { return minutes; }

    @Override
    protected boolean isDue(LocalDateTime now) {
        return !now.isBefore(lastFired.plusMinutes(minutes));
    }

    @Override public String getKey() { return "interval"; }
    @Override public String getTypeLabel() { return Lang.t("type.interval"); }
    @Override public String getSchedule() { return Lang.t("sched.interval", minutes); }

    @Override
    public LocalDateTime getNextDue(LocalDateTime now) {
        LocalDateTime next = lastFired.plusMinutes(minutes);
        return next.isBefore(now) ? now : next;
    }

    @Override
    public void save(Properties p, String prefix) {
        super.save(p, prefix);
        p.setProperty(prefix + "minutes", String.valueOf(minutes));
    }
}
