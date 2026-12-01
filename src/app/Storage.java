package app;

import game.Stats;
import pet.Pet;
import pet.Pets;
import reminder.DailyReminder;
import reminder.DeadlineReminder;
import reminder.IntervalReminder;
import reminder.OnceReminder;
import reminder.Reminder;
import reminder.ReminderManager;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

// simpan & baca pengaturan ke file ~/.pet-reminder/settings.properties
public final class Storage {

    private static final Path FILE =
            Paths.get(System.getProperty("user.home"), ".pet-reminder", "settings.properties");

    private Storage() { }

    public static Properties load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
                p.load(r);
            } catch (IOException e) {
                System.err.println("Gagal membaca pengaturan: " + e.getMessage());
            }
        }
        return p;
    }

    public static synchronized void save(Pet pet, boolean walkEnabled, ReminderManager manager, Stats stats) {
        Properties p = new Properties();
        p.setProperty("pet.type", pet.getKey());
        p.setProperty("pet.name", pet.getName());
        p.setProperty("pet.scale", String.valueOf(pet.getScale()));
        p.setProperty("pet.happiness", String.valueOf(pet.getHappiness()));
        p.setProperty("pet.hunger", String.valueOf(pet.getHunger()));
        p.setProperty("pet.energy", String.valueOf(pet.getEnergy()));
        p.setProperty("lastSeen", String.valueOf(System.currentTimeMillis()));
        p.setProperty("pet.walk", String.valueOf(walkEnabled));
        p.setProperty("dnd", String.valueOf(manager.isDoNotDisturb()));
        p.setProperty("lang", Lang.code());
        stats.save(p);

        List<Reminder> list = new ArrayList<>(manager.getReminders());
        p.setProperty("reminder.count", String.valueOf(list.size()));
        for (int i = 0; i < list.size(); i++) list.get(i).save(p, "reminder." + i + ".");

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer w = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                p.store(w, "Pet Reminder");
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan pengaturan: " + e.getMessage());
        }
    }

    public static Pet readPet(Properties p) {
        Pet pet = Pets.create(p.getProperty("pet.type"));
        pet.setName(p.getProperty("pet.name"));
        try { pet.setScale(Integer.parseInt(p.getProperty("pet.scale", "4"))); }
        catch (NumberFormatException ignored) { }
        try { pet.setHappiness(Integer.parseInt(p.getProperty("pet.happiness", "70"))); }
        catch (NumberFormatException ignored) { }
        try { pet.setHunger(Integer.parseInt(p.getProperty("pet.hunger", "20"))); }
        catch (NumberFormatException ignored) { }
        try { pet.setEnergy(Integer.parseInt(p.getProperty("pet.energy", "80"))); }
        catch (NumberFormatException ignored) { }
        return pet;
    }

    // kapan app terakhir disimpan (milidetik), 0 kalau belum pernah
    public static long readLastSeen(Properties p) {
        try { return Long.parseLong(p.getProperty("lastSeen", "0")); }
        catch (NumberFormatException e) { return 0; }
    }

    public static List<Reminder> readReminders(Properties p) {
        List<Reminder> result = new ArrayList<>();
        int count;
        try { count = Integer.parseInt(p.getProperty("reminder.count", "0")); }
        catch (NumberFormatException e) { return result; }
        for (int i = 0; i < count; i++) {
            String k = "reminder." + i + ".";
            try {
                String msg = p.getProperty(k + "message", "");
                Reminder r;
                switch (p.getProperty(k + "type", "")) {
                    case "daily":    r = new DailyReminder(msg, LocalTime.parse(p.getProperty(k + "time"))); break;
                    case "interval": r = new IntervalReminder(msg, Integer.parseInt(p.getProperty(k + "minutes"))); break;
                    case "deadline": r = new DeadlineReminder(msg, LocalDateTime.parse(p.getProperty(k + "deadline"))); break;
                    case "once":     r = new OnceReminder(msg, LocalDateTime.parse(p.getProperty(k + "at"))); break;
                    default: continue;
                }
                r.setEnabled(Boolean.parseBoolean(p.getProperty(k + "enabled", "true")));
                result.add(r);
            } catch (RuntimeException e) {
                System.err.println("Reminder #" + i + " rusak, dilewati.");
            }
        }
        return result;
    }
}
