package game;

import reminder.ReminderManager;

import javax.swing.Timer;

// timer sesi fokus (ala Pomodoro). Selama berjalan, reminder dijeda (Do Not Disturb)
public class FocusTimer {

    public interface Listener {
        void onStart(int minutes);
        void onFinish();
        void onCancel();
    }

    private final ReminderManager manager;
    private final Listener listener;
    private final Timer timer;
    private long endAt;
    private int totalSeconds;
    private boolean running;

    public FocusTimer(ReminderManager manager, Listener listener) {
        this.manager = manager;
        this.listener = listener;
        this.timer = new Timer(500, e -> tick());
    }

    public boolean isRunning() { return running; }
    public int getTotalSeconds() { return totalSeconds; }

    public int getRemainingSeconds() {
        if (!running) return 0;
        return (int) Math.max(0, (endAt - System.currentTimeMillis() + 999) / 1000);
    }

    public void start(int minutes) {
        if (running) return;
        running = true;
        totalSeconds = minutes * 60;
        endAt = System.currentTimeMillis() + totalSeconds * 1000L;
        manager.setFocusMode(true);
        timer.start();
        listener.onStart(minutes);
    }

    public void cancel() {
        if (!running) return;
        stopInternal();
        listener.onCancel();
    }

    private void tick() {
        if (running && System.currentTimeMillis() >= endAt) {
            stopInternal();
            listener.onFinish();
        }
    }

    private void stopInternal() {
        running = false;
        timer.stop();
        manager.setFocusMode(false);
    }

    public static String format(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}
