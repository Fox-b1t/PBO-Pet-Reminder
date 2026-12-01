package reminder;

import app.Lang;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Properties;

// muncul sekali sehari di jam tertentu (maks 90 menit setelah jam itu)
public class DailyReminder extends Reminder {

    private final LocalTime time;

    public DailyReminder(String message, LocalTime time) {
        super(message);
        this.time = time;
    }

    public LocalTime getTime() { return time; }

    @Override
    protected boolean isDue(LocalDateTime now) {
        if (lastFired != null && lastFired.toLocalDate().equals(now.toLocalDate())) return false;
        long minutes = Duration.between(time, now.toLocalTime()).toMinutes();
        return minutes >= 0 && minutes < 90;
    }

    @Override public String getKey() { return "daily"; }
    @Override public String getTypeLabel() { return Lang.t("type.daily"); }
    @Override public String getSchedule() { return Lang.t("sched.daily", time); }

    @Override
    public LocalDateTime getNextDue(LocalDateTime now) {
        LocalDateTime next = now.toLocalDate().atTime(time);
        if (isDue(now)) return now;
        if (next.isBefore(now)) next = next.plusDays(1);
        return next;
    }

    @Override
    public void save(Properties p, String prefix) {
        super.save(p, prefix);
        p.setProperty(prefix + "time", time.toString());
    }
}
