package ui;

import app.Lang;
import pet.Pet;
import reminder.ReminderManager;

import javax.swing.Timer;
import java.awt.*;
import java.awt.image.BufferedImage;

// ikon di system tray: jalan pintas kalau pet tidak kelihatan
public final class Tray {

    private static TrayIcon icon;

    private Tray() { }

    // gambar pet (tampak depan) menjadi ikon
    public static BufferedImage render(Pet pet, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        double k = (double) size / pet.getSize();
        g.scale(k, k);
        pet.draw(g, Pet.Pose.STAND, 1, 0);
        g.dispose();
        return img;
    }

    public static void refreshIcon(Pet pet) {
        if (icon != null) icon.setImage(render(pet, 32));
    }

    public static void install(PetWindow pw, ReminderManager manager, Runnable openSettings) {
        if (!SystemTray.isSupported()) return;
        PopupMenu menu = new PopupMenu();

        MenuItem settings = new MenuItem();
        settings.addActionListener(e -> openSettings.run());
        MenuItem summon = new MenuItem();
        summon.addActionListener(e -> pw.summon());
        MenuItem dnd = new MenuItem();
        dnd.addActionListener(e -> manager.setDoNotDisturb(!manager.isDoNotDisturb()));
        MenuItem quit = new MenuItem();
        quit.addActionListener(e -> System.exit(0));

        menu.add(settings);
        menu.add(summon);
        menu.add(dnd);
        menu.addSeparator();
        menu.add(quit);

        Runnable labels = () -> {
            settings.setLabel(Lang.t("menu.settings"));
            summon.setLabel(Lang.t("tray.summon"));
            quit.setLabel(Lang.t("menu.quit"));
            dnd.setLabel(Lang.t("tray.dnd", Lang.t(manager.isDoNotDisturb() ? "on" : "off")));
        };
        labels.run();
        new Timer(1000, e -> labels.run()).start();

        icon = new TrayIcon(render(pw.getPet(), 32), "Pet Reminder", menu);
        icon.setImageAutoSize(true);
        icon.addActionListener(e -> openSettings.run());      // klik dua kali ikon
        try {
            SystemTray.getSystemTray().add(icon);
        } catch (AWTException ex) {
            System.err.println("Tray tidak bisa dipasang: " + ex.getMessage());
        }
    }
}
