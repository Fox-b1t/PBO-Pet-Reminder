package reminder;

import app.Lang;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

// makin dekat deadline, makin sering mengingatkan
public class DeadlineReminder extends Reminder {

    private final LocalDateTime deadline;

    public DeadlineReminder(String task, LocalDateTime deadline) {
        super(task);
        this.deadline = deadline;
    }

    public LocalDateTime getDeadline() { return deadline; }

    private long intervalMinutes(long hoursLeft) {
        if (hoursLeft > 48) return 12 * 60;
        if (hoursLeft > 24) return 6 * 60;
        if (hoursLeft > 6)  return 3 * 60;
        return 60;
    }

    @Override
    protected boolean isDue(LocalDateTime now) {
        Duration left = Duration.between(now, deadline);
        if (left.isNegative() || left.isZero()) return false;
        if (lastFired == null) return true;
        return !now.isBefore(lastFired.plusMinutes(intervalMinutes(left.toHours())));
    }

    @Override
    public LocalDateTime getNextDue(LocalDateTime now) {
        Duration left = Duration.between(now, deadline);
        if (left.isNegative() || left.isZero()) return null;
        if (lastFired == null) return now;
        LocalDateTime next = lastFired.plusMinutes(intervalMinutes(left.toHours()));
        return next.isBefore(now) ? now : next;
    }

    @Override
    public String getMessage(LocalDateTime now) {
        Duration left = Duration.between(now, deadline);
        return Lang.t("deadline.msg", getBaseMessage(), Lang.duration(left));
    }

    @Override public String getKey() { return "deadline"; }
    @Override public String getTypeLabel() { return Lang.t("type.deadline"); }
    @Override public String getSchedule() { return deadline.format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")); }

    @Override
    public void save(Properties p, String prefix) {
        super.save(p, prefix);
        p.setProperty(prefix + "deadline", deadline.toString());
    }
}
