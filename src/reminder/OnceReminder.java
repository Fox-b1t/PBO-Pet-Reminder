package reminder;

import app.Lang;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

// muncul satu kali pada waktu tertentu, lalu otomatis nonaktif
public class OnceReminder extends Reminder {

    private final LocalDateTime at;

    public OnceReminder(String message, LocalDateTime at) {
        super(message);
        this.at = at;
    }

    public LocalDateTime getAt() { return at; }

    @Override
    protected boolean isDue(LocalDateTime now) {
        return lastFired == null && !now.isBefore(at);
    }

    @Override
    public void markFired(LocalDateTime now) {
        super.markFired(now);
        setEnabled(false);                      // sekali saja
    }

    @Override
    public LocalDateTime getNextDue(LocalDateTime now) {
        if (lastFired != null) return null;
        return at.isBefore(now) ? now : at;
    }

    @Override public String getKey() { return "once"; }
    @Override public String getTypeLabel() { return Lang.t("type.once"); }
    @Override public String getSchedule() {
        return Lang.t("sched.once", at.format(DateTimeFormatter.ofPattern("dd MMM HH:mm")));
    }

    @Override
    public void save(Properties p, String prefix) {
        super.save(p, prefix);
        p.setProperty(prefix + "at", at.toString());
    }
}
