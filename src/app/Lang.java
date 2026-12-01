package app;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// teks dua bahasa (Indonesia / English). Semua string yang tampil ke pengguna lewat sini
public final class Lang {

    public enum L { ID, EN }

    private static L current = Locale.getDefault().getLanguage().equals("id") ? L.ID : L.EN;
    private static final Map<String, String[]> T = new HashMap<>();
    private static final List<Runnable> listeners = new ArrayList<>();

    private Lang() { }

    private static void add(String key, String id, String en) { T.put(key, new String[]{id, en}); }

    public static L get() { return current; }
    public static boolean isId() { return current == L.ID; }
    public static String code() { return current == L.ID ? "id" : "en"; }

    public static void set(L l) {
        if (l == current) return;
        current = l;
        for (Runnable r : new ArrayList<>(listeners)) r.run();
    }

    public static void setByCode(String code) { if ("id".equals(code)) current = L.ID; else if ("en".equals(code)) current = L.EN; }
    public static void onChange(Runnable r) { listeners.add(r); }

    public static String t(String key) {
        String[] v = T.get(key);
        return v == null ? key : v[current == L.ID ? 0 : 1];
    }

    public static String t(String key, Object... args) { return String.format(t(key), args); }

    public static String[] pick(String[] id, String[] en) { return current == L.ID ? id : en; }

    // durasi singkat: "25 min", "2 h 10 min", "1 d 3 h"
    public static String duration(Duration d) {
        long min = Math.max(0, d.toMinutes());
        long days = min / 1440, hours = (min % 1440) / 60, mins = min % 60;
        boolean id = isId();
        if (days > 0) return days + (id ? " h " : " d ") + hours + (id ? " j" : " h");
        if (hours > 0) return hours + (id ? " j " : " h ") + mins + (id ? " mnt" : " min");
        return Math.max(1, mins) + (id ? " mnt" : " min");
    }

    static {
        // ---- umum ----
        add("app.title", "Pet Reminder", "Pet Reminder");
        add("ok", "OKE", "OK");
        add("yes", "YA", "YES");
        add("cancel", "BATAL", "CANCEL");
        add("save", "SIMPAN", "SAVE");
        add("info", "Info", "Info");

        // ---- jenis hewan ----
        add("species.cat", "Kucing", "Cat");
        add("species.dog", "Anjing", "Dog");
        add("species.bunny", "Kelinci", "Bunny");
        add("species.slime", "Slime", "Slime");

        // ---- tab ----
        add("tab.pet", "PELIHARAAN", "PET");
        add("tab.quests", "QUEST", "QUESTS");
        add("tab.focus", "FOKUS", "FOCUS");
        add("tab.badges", "LENCANA", "BADGES");
        add("tab.shop", "TOKO", "SHOP");

        // ---- header ----
        add("hello", "HALO, %s!", "HELLO, %s!");
        add("sub", "%s  |  Streak %d (terbaik %d)  |  Quest Selesai %d", "%s  |  Streak %d (best %d)  |  Quests Done %d");
        add("bar.level", "LEVEL %d   %d / %d XP", "LEVEL %d   %d / %d XP");
        add("bar.mood", "MOOD %d / 100", "MOOD %d / 100");
        add("bar.coins", "KOIN %d", "COINS %d");
        add("next.none", "Belum ada pengingat berikutnya", "No upcoming reminder");
        add("next.fmt", "Berikutnya: %s (%s)", "Next: %s (%s)");
        add("next.in", "dalam %s", "in %s");
        add("next.now", "sekarang", "now");

        // ---- tab teman ----
        add("pet.choose", "PILIH TEMAN", "CHOOSE A PET");
        add("pet.selected", "DIPILIH", "SELECTED");
        add("pet.select", "pilih", "select");
        add("form.name", "NAMA", "NAME");
        add("form.size", "UKURAN", "SIZE");
        add("size.s", "KECIL", "SMALL");
        add("size.m", "SEDANG", "MEDIUM");
        add("size.l", "BESAR", "LARGE");
        add("form.walk", "BOLEH JALAN-JALAN", "WANDER AROUND");
        add("form.dnd", "JANGAN GANGGU", "DO NOT DISTURB");
        add("form.lang", "BAHASA", "LANGUAGE");
        add("lang.id", "INDONESIA", "INDONESIA");
        add("lang.en", "ENGLISH", "ENGLISH");
        add("btn.summon", "PANGGIL PET", "CALL PET");

        // ---- toko aksesoris ----
        add("shop.title", "TOKO (KOIN: %d)", "SHOP (COINS: %d)");
        add("acc.none", "POLOS", "NONE");
        add("acc.bow", "PITA", "BOW");
        add("acc.cap", "TOPI", "CAP");
        add("acc.glasses", "KACAMATA", "GLASSES");
        add("acc.crown", "MAHKOTA", "CROWN");
        add("shop.equipped", "DIPAKAI", "EQUIPPED");
        add("shop.equip", "PAKAI", "EQUIP");
        add("shop.buy", "BELI %d", "BUY %d");
        add("shop.broke", "Koin belum cukup! Kumpulkan %d koin dari quest atau fokus.", "Not enough coins! Earn %d coins from quests or focus.");

        // ---- quest ----
        add("quests.title", "DAFTAR QUEST", "YOUR QUESTS");
        add("quests.add", "+ QUEST BARU", "+ NEW QUEST");
        add("quests.reset", "RESET", "RESET");
        add("quests.empty", "Belum ada quest.", "No quests yet.");
        add("quest.edit", "UBAH", "EDIT");
        add("quest.delete", "Hapus quest ini?", "Delete this quest?");
        add("quest.delete.title", "Hapus", "Delete");
        add("quest.reset.msg", "Kembalikan semua quest ke bawaan?", "Restore all quests to defaults?");
        add("quest.reset.title", "Reset", "Reset");
        add("type.daily", "HARIAN", "DAILY");
        add("type.interval", "INTERVAL", "INTERVAL");
        add("type.deadline", "DEADLINE", "DEADLINE");
        add("type.once", "SEKALI", "ONCE");
        add("sched.daily", "Jam %s", "At %s");
        add("sched.interval", "Tiap %d menit", "Every %d min");
        add("sched.once", "Sekali, %s", "Once, %s");
        add("quest.due", "berikutnya dalam %s", "next in %s");
        add("quest.dueNow", "waktunya sekarang", "due now");
        add("quest.past", "sudah lewat", "past");

        // ---- dialog quest ----
        add("dlg.new", "Quest baru", "New quest");
        add("dlg.edit", "Ubah quest", "Edit quest");
        add("dlg.type", "JENIS", "TYPE");
        add("dlg.msg", "PESAN", "MESSAGE");
        add("dlg.sched", "JADWAL", "SCHEDULE");
        add("dlg.empty", "Pesan tidak boleh kosong.", "The message can't be empty.");
        add("dlg.daily", "Muncul tiap hari pada jam:", "Shows up every day at:");
        add("dlg.interval", "Muncul berulang tiap (menit):", "Repeats every (minutes):");
        add("dlg.deadline.date", "Tanggal batas (tgl / bln / thn):", "Due date (day / month / year):");
        add("dlg.deadline.time", "Jam batas:", "Due time:");
        add("dlg.once", "Muncul sekali, beberapa menit lagi:", "Shows up once, in (minutes):");

        // ---- fokus ----
        add("focus.title", "SESI FOKUS", "FOCUS SESSION");
        add("focus.desc", "Pengingat dijeda selama sesi fokus. Setelah selesai dapatkan XP dan koin.",
                "Reminders are paused during a focus session. You earn XP and coins when it ends.");
        add("focus.start", "MULAI", "START");
        add("focus.stop", "BERHENTI", "STOP");
        add("focus.min", "%d MENIT", "%d MIN");
        add("focus.custom", "ATAU ATUR SENDIRI (MENIT)", "OR SET YOUR OWN (MINUTES)");
        add("focus.idle", "Pilih durasi lalu mulai.", "Pick a length and start.");
        add("focus.running", "Sedang fokus...", "Focusing...");
        add("focus.done.count", "Sesi selesai: %d", "Sessions completed: %d");

        // ---- lencana ----
        add("badges.title", "LENCANA  %d / %d", "BADGES  %d / %d");
        add("b.first", "Langkah Pertama", "First Step");
        add("b.first.d", "Selesaikan 1 quest", "Complete 1 quest");
        add("b.ten", "Rajin", "Regular");
        add("b.ten.d", "Selesaikan 10 quest", "Complete 10 quests");
        add("b.fifty", "Konsisten", "Consistent");
        add("b.fifty.d", "Selesaikan 50 quest", "Complete 50 quests");
        add("b.s3", "Beruntun", "On a Roll");
        add("b.s3.d", "Streak 3", "Reach a streak of 3");
        add("b.s7", "Seminggu Penuh", "Full Week");
        add("b.s7.d", "Streak 7", "Reach a streak of 7");
        add("b.l3", "Level 3", "Level 3");
        add("b.l3.d", "Capai level 3", "Reach level 3");
        add("b.l5", "Level 5", "Level 5");
        add("b.l5.d", "Capai level 5", "Reach level 5");
        add("b.f1", "Fokus", "Focused");
        add("b.f1.d", "Selesaikan 1 sesi fokus", "Finish 1 focus session");
        add("b.f5", "Mode Dalam", "Deep Work");
        add("b.f5.d", "Selesaikan 5 sesi fokus", "Finish 5 focus sessions");
        // Koin badges
        add("b.c100", "Penabung", "Saver");
        add("b.c100.d", "Kumpulkan 100 koin", "Earn 100 coins total");
        add("b.c500", "Kaya Raya", "Wealthy");
        add("b.c500.d", "Kumpulkan 500 koin", "Earn 500 coins total");
        // Monster badges
        add("b.m1", "Pembunuh Monster", "Monster Slayer");
        add("b.m1.d", "Kalahkan 1 monster", "Defeat 1 monster");
        add("b.m5", "Legenda", "Legend");
        add("b.m5.d", "Kalahkan 5 monster", "Defeat 5 monsters");

        // ---- bubble & pet ----
        add("bubble.done", "OKE", "DONE");
        add("bubble.later", "BENTAR", "LATER");
        add("greet", "Halo, aku %s. Klik kanan padaku untuk membuka menu.", "Hello, I'm %s. Right-click me for options.");
        add("snoozed", "Oke, 10 menit lagi ya.", "Fine, I'll bug you again in 10 minutes.");
        add("summon", "Aku di sini.", "I'm here.");
        add("done.streak", "Mantap! +%d koin. Streak %d.", "Nice! +%d coins. Streak %d.");
        add("levelup", "Naik level! Sekarang level %d!", "Level up! You're now level %d!");
        add("fall.hard", "Aduh, jauh banget jatuhnya.", "Ouch, that was a long fall.");
        add("dnd.on", "Mode jangan ganggu aktif.", "Do not disturb is on.");
        add("dnd.off", "Pengingat aktif.", "Reminders are back on.");
        add("hello.pet", "Halo, aku %s.", "Hi, I'm %s.");

        // ---- fokus pada pet ----
        add("focus.say.start", "Fokus dimulai: %d menit.", "Focus started: %d minutes.");
        add("focus.say.left", "Fokus sisa: %s.", "Focus: %s left.");
        add("focus.say.end", "Sesi fokus selesai! +15 koin.", "Focus session complete! +15 coins.");
        add("focus.say.cancel", "Sesi fokus dibatalkan.", "Focus session cancelled.");

        // ---- mood & interaksi pet ----
        add("pet.lonely.1", "Sepi banget nih.", "It's been quiet.");
        add("pet.lonely.2", "Hei, masih di hidup?", "Hey, still there?");
        add("pet.lonely.3", "Elus aku yaa kalau sempat.", "Pet me when you have a minute.");
        add("pet.happy.idle.1", "Senangnya hati ini~", "What a great day~");
        add("pet.happy.idle.2", "*bersenandung*", "*humming*");
        add("pet.happy.idle.3", "Kamu keren deh.", "You're so cool.");
        add("pet.sad.idle.1", "*menghela napas*", "*sighs*");
        add("pet.sad.idle.2", "Aku agak sedih...", "I'm a bit sad...");
        add("pet.sad.idle.3", "Perhatiin aku dong.", "Give me some attention.");

        // ---- monster ----
        add("monster.appear", "OH NO, MONSTER!", "OH NO, A MONSTER!");
        add("monster.fight", "LAWAN", "FIGHT NOW");
        add("monster.snooze2h", "NANTI 2 JAM", "LATER (2H)");
        add("monster.postponed", "Oke, monsternya pulang bentar. ", "Okay, the monster will go elsewhere first.");
        add("monster.shake", "Gempa! Tanah bergetar!", "Earthquake! The ground is shaking!");
        add("monster.challenge", "Selesaikan \"%s\" untuk menyerang monster! (%d sisa)",
                "Complete \"%s\" to attack the monster! (%d left)");
        add("monster.damaged", "SERANGAN BERHASIL! Monster terluka! (HP: %d)", "ATTACK HIT! The monster is hurt! (HP: %d)");
        add("monster.attack", "ADUH! Monster menembak bola api! Mood -8!", "OUCH! Monster shot a fireball! Mood -8!");
        add("monster.defeated", "MONSTER KALAH! +50 koin & +25 XP!!!", "MONSTER DEFEATED! +50 coins & +25 XP!!!");
        add("monster.fled", "Pet pingsan, Monster pergi.", "Pet fainted. The monster left.");
        add("monster.badge", "Lencana baru: Pembunuh Monster!", "New badge: Monster Slayer!");

        // ---- menu ----
        add("menu.settings", "Pengaturan", "Settings");
        add("menu.test", "Tes reminder", "Test reminder");
        add("menu.once", "Ingatkan sekali", "Remind me once");
        add("menu.focus.start", "Mulai fokus 25 menit", "Start 25-min focus");
        add("menu.focus.stop", "Hentikan fokus", "Stop focus");
        add("menu.dnd", "Jangan ganggu", "Do not disturb");
        add("menu.swap", "Ganti teman", "Switch pet");
        add("menu.quit", "Keluar", "Quit");
        add("menu.monster", "Panggil monster (tes)", "Summon monster (test)");
        add("tray.summon", "Panggil pet ke sini", "Bring pet here");
        add("tray.dnd", "Jangan ganggu: %s", "Do not disturb: %s");
        add("on", "AKTIF", "ON");
        add("off", "MATI", "OFF");

        // ---- reminder bawaan ----
        add("def.breakfast", "Sarapan dulu, jangan langsung ngopi.", "Breakfast first, coffee later.");
        add("def.lunch", "Udah makan siang?", "Lunch yet?");
        add("def.dinner", "Makan malem dulu, kerjaan bisa nunggu.", "Dinner first, the work can wait.");
        add("def.water", "Minum dulu, biar ga dehidrasi.", "Take a sip of water, stay hydrated.");
        add("def.break", "Udah lama duduk nih. Berdiri bentar, stretching.", "You've been sitting a while. Stand up and stretch.");
        add("def.project", "Ngumpulin Final Project PBO", "Submit PBO final project");
        // ---- pet terasa hidup ----
        add("greet.morning", "Pagi! Udah sarapan belum?", "Morning! Had breakfast yet?");
        add("greet.noon", "Siang! Jangan lupa makan siang ya.", "Afternoon! Don't skip lunch.");
        add("greet.afternoon", "Sore~ Capek? Semangat yaa!.", "Hey~ Tired? Take a little break.");
        add("greet.evening", "Malam! Gimana harimu?", "Evening! How was your day?");
        add("greet.late", "Kok belum tidur sih..", "Why are you still up..?");
        add("greet.cat.noon", "Siang-siang gini enaknya tidur... *nguap*", "Midday is for napping... *yawn*");
        add("greet.dog.morning", "PAGI!! Ayo semangat hari ini!", "MORNING!! Let's go, big day!");
        add("welcome.back", "Kamu balik! Aku kangen %s.", "You're back! I missed you for %s.");
        add("together.days", "Udah ke-%d hari kita bareng!", "Day %d together!");
        add("together.label", "Hari ke-%d", "Day %d");
        add("need.hungry.1", "Laper... ada snack nggak?", "So hungry... got a snack?");
        add("need.hungry.2", "*perut bunyi*", "*tummy rumbles*");
        add("need.sleepy.1", "Ngantuk... *nguap*", "Sleepy... *yawn*");
        add("need.night", "Udah malem, aku tidur duluan ya...", "It's late, I'm going to sleep...");
        add("feed.menu", "Kasih snack (%d koin)", "Give a snack (%d coins)");
        add("feed.btn", "KASIH SNACK -%d", "SNACK -%d");
        add("feed.yum", "Nyam! Makasih~", "Yum! Thank you~");
        add("feed.full", "Aku masih kenyang kok.", "I'm still full.");
        add("feed.broke", "Koinnya kurang. Selesaikan quest dulu.", "Not enough coins. Finish a quest first!");
        add("meal.together", "Makan bareng! Nyam~", "Eating together! Yum~");
        add("play.btn", "AJAK MAIN", "PLAY");
        add("bar.hunger", "KENYANG %d", "FULL %d");
        add("bar.energy", "ENERGI %d", "ENERGY %d");
        add("status.title", "KONDISI %s", "%s'S STATUS");
        add("status.hungry", "Lagi lapar, kasih snack plis.", "I'm hungry. Maybe give a snack?");
        add("status.sleepy", "Lagi ngantuk, biarkan dia tidur.", "Sleepy. Let it nap.");
        add("status.sad", "Lagi sedih, elus atau ajak main dong!", "Feeling down. Try petting or playing with me.");
        add("status.good", "Senang dan sehat!", "Happy and healthy!");
        add("bubble.reminder", "HEI!", "HEY!");
        add("quests.summary", "%d quest aktif", "%d active quests");
        add("quests.summary.next", "%d quest aktif  -  berikutnya: %s", "%d active quests  -  next: %s");
        add("deadline.msg", "\"%s\" tinggal %s lagi.", "\"%s\" is due in %s.");
    }
}
