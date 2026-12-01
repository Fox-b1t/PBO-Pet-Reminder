Pet Reminder - cara menjalankan
===============================
Butuh JDK 11+ (cek: javac -version)

Kompilasi : javac -encoding UTF-8 -d out -sourcepath src src/app/Main.java
Jalankan  : java -cp out app.Main

Atau buka folder ini di VS Code / IntelliJ / NetBeans, tandai folder src sebagai
source folder, lalu jalankan app/Main.java.

Struktur package (folder src/)
------------------------------
app          Main (titik mulai), Storage (simpan/baca file), Lang (teks 2 bahasa)
pet          Pet (kelas abstrak) + Cat, Dog, Bunny, Slime, dan Pets (pabrik pet)
reminder     Reminder (kelas abstrak) + Daily, Interval, Deadline, Once, ReminderManager
game         Stats (level, koin, streak), Badges, FocusTimer, MonsterEvent
ui           PetWindow (jendela pet), GestureDetector, Bubble, MonsterWindow,
             ReminderDialog, Tray, UI (tema warna/font), PixelFont
ui.widget    Komponen pixel: PixelButton, PixelLabel, PixelCard, PixelBar, ...
ui.settings  Jendela pengaturan: AppWindow + satu kelas per tab
             (PetTab, QuestTab, FocusTab, BadgeTab, ShopTab) dan kartu-kartunya

Menambah pet baru
-----------------
1. Buat kelas turunan Pet di package pet (contoh: Fox extends Pet).
2. Tambah satu baris di Pets: register("fox", Fox::new);
Daftar pet hanya ditulis di satu tempat, jadi pilihan pet dan pembuatan pet selalu cocok.

Pet terasa hidup
----------------
- Pet menyapa sesuai jam (pagi, siang, sore, malam, tengah malam). Kucing malas siang hari,
  anjing paling semangat pagi hari (contoh override greetingFor).
- Pet punya rasa lapar dan energi (0-100). Lapar = minta snack, ngantuk/malam = tidur.
- Kasih snack lewat klik kanan atau tombol di tab Teman (bayar koin).
- Klik OKE di reminder makan = pet ikut makan bareng.
- Buka app setelah lama ditinggal: "Kamu balik! Aku kangen ...".
- Header jendela pengaturan menampilkan hari ke berapa kalian bersama.

Kontrol pet
-----------
- Klik                         : pet bereaksi (5 klik cepat = kesal)
- Gerakkan mouse di atas pet   : dielus
- Drag                         : diangkat (lepas di udara = jatuh)
- Drag bolak-balik cepat       : digoyang
- Klik kanan                   : menu (Pengaturan, Ingatkan sekali, Kasih snack, Fokus, Jangan ganggu,
                                 Ganti pet, Tes reminder, Keluar)
- Ikon system tray             : Pengaturan, Panggil pet, Jangan ganggu, Keluar

Jendela pengaturan: tab Teman / Quest / Fokus / Lencana / Toko. Bahasa (Indonesia / English) ada di tab Teman.
Pengaturan disimpan di <folder user>/.pet-reminder/settings.properties (hapus file ini untuk reset semuanya).
