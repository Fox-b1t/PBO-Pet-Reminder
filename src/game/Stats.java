package game;

import pet.Pet;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

// statistik gamifikasi: XP, level, streak, jumlah quest selesai, koin, aksesoris, dan monster
public class Stats {

    public static final int XP_PER_LEVEL = 50;
    public static final int SNACK_PRICE = 10;

    private int xp;
    private int streak;
    private int bestStreak;
    private int done;
    private int focusDone;
    private int coins;
    private int monstersDefeated;
    private int totalCoinsEarned;
    private final Set<String> unlockedAccessories = new HashSet<>();
    private String equippedAccessory = Pet.Accessory.NONE.name();
    private LocalDate firstDay = LocalDate.now();     // hari pertama app dipakai

    public Stats() {
        unlockedAccessories.add(Pet.Accessory.NONE.name());
    }

    public int getXp() { return xp; }
    // hari ke berapa pet dan pengguna bersama (hari pertama = 1)
    public int getDaysTogether(LocalDate today) { return (int) ChronoUnit.DAYS.between(firstDay, today) + 1; }
    public int getLevel() { return 1 + xp / XP_PER_LEVEL; }
    public int getXpInLevel() { return xp % XP_PER_LEVEL; }
    public int getStreak() { return streak; }
    public int getBestStreak() { return bestStreak; }
    public int getDone() { return done; }
    public int getFocusDone() { return focusDone; }
    public int getCoins() { return coins; }
    public int getMonstersDefeated() { return monstersDefeated; }
    public int getTotalCoinsEarned() { return totalCoinsEarned; }

    public boolean hasAccessory(Pet.Accessory a) {
        return a == Pet.Accessory.NONE || unlockedAccessories.contains(a.name());
    }

    public Pet.Accessory getEquippedAccessory() {
        return Pet.Accessory.fromKey(equippedAccessory);
    }

    public void setEquippedAccessory(Pet.Accessory a) {
        if (a != null && hasAccessory(a)) equippedAccessory = a.name();
    }

    // beli aksesoris pakai koin; otomatis dipakai kalau berhasil
    public boolean buyAccessory(Pet.Accessory a) {
        if (a == null || hasAccessory(a)) return true;
        if (!spend(a.price)) return false;
        unlockedAccessories.add(a.name());
        equippedAccessory = a.name();
        return true;
    }

    // dipanggil saat reminder diselesaikan (klik Oke). Mengembalikan true kalau naik level
    public boolean complete() {
        int before = getLevel();
        int bonus = Math.min(streak, 5) * 2;
        xp += 10 + bonus;
        int earned = 10 + bonus;
        coins += earned;
        totalCoinsEarned += earned;
        streak++;
        done++;
        bestStreak = Math.max(bestStreak, streak);
        return getLevel() > before;
    }

    // sesi fokus selesai: XP tetap, tidak mempengaruhi streak. Mengembalikan true kalau naik level
    public boolean completeFocus() {
        int before = getLevel();
        xp += 15;
        coins += 15;
        totalCoinsEarned += 15;
        focusDone++;
        return getLevel() > before;
    }

    // dipanggil saat reminder diselesaikan saat monster menyerang. Bonus koin
    public boolean completeMonsterTask() {
        int before = getLevel();
        xp += 15;
        int earned = 20;
        coins += earned;
        totalCoinsEarned += earned;
        streak++;
        done++;
        bestStreak = Math.max(bestStreak, streak);
        return getLevel() > before;
    }

    // monster dikalahkan! Bonus koin + XP
    public void defeatMonster() {
        monstersDefeated++;
        xp += 25;
        int bonus = 50;
        coins += bonus;
        totalCoinsEarned += bonus;
    }

    // monster menyerang pet / pet kalah: kehilangan sebagian kecil koin & streak putus (tidak reset total)
    public void monsterDamage() {
        streak = 0;
        int penalty = Math.min(coins, Math.max(5, coins / 10));
        coins = Math.max(0, coins - penalty);
    }

    public void breakStreak() { streak = 0; }

    // kurangi koin (untuk belanja)
    public boolean spend(int amount) {
        if (coins < amount) return false;
        coins -= amount;
        return true;
    }

    public void save(Properties p) {
        p.setProperty("stats.xp", String.valueOf(xp));
        p.setProperty("stats.streak", String.valueOf(streak));
        p.setProperty("stats.best", String.valueOf(bestStreak));
        p.setProperty("stats.done", String.valueOf(done));
        p.setProperty("stats.focus", String.valueOf(focusDone));
        p.setProperty("stats.coins", String.valueOf(coins));
        p.setProperty("stats.monsters", String.valueOf(monstersDefeated));
        p.setProperty("stats.totalCoins", String.valueOf(totalCoinsEarned));
        p.setProperty("stats.acc.unlocked", String.join(",", unlockedAccessories));
        p.setProperty("stats.acc.equipped", equippedAccessory);
        p.setProperty("stats.firstDay", firstDay.toString());
    }

    public void load(Properties p) {
        xp = num(p, "stats.xp");
        streak = num(p, "stats.streak");
        bestStreak = num(p, "stats.best");
        done = num(p, "stats.done");
        focusDone = num(p, "stats.focus");
        coins = num(p, "stats.coins");
        monstersDefeated = num(p, "stats.monsters");
        totalCoinsEarned = num(p, "stats.totalCoins");
        unlockedAccessories.clear();
        unlockedAccessories.add(Pet.Accessory.NONE.name());
        String raw = p.getProperty("stats.acc.unlocked", "");
        for (String s : raw.split(",")) {
            if (!s.isBlank()) unlockedAccessories.add(s.trim());
        }
        equippedAccessory = p.getProperty("stats.acc.equipped", Pet.Accessory.NONE.name());
        try { firstDay = LocalDate.parse(p.getProperty("stats.firstDay", LocalDate.now().toString())); }
        catch (RuntimeException e) { firstDay = LocalDate.now(); }
        if (!unlockedAccessories.contains(equippedAccessory)) equippedAccessory = Pet.Accessory.NONE.name();
    }

    private static int num(Properties p, String key) {
        try { return Math.max(0, Integer.parseInt(p.getProperty(key, "0"))); }
        catch (NumberFormatException e) { return 0; }
    }
}
