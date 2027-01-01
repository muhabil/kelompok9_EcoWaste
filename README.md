# EcoWaste (XML + Room + RecyclerView + Fragment) - Kelompok 9

Kotlin, ViewBinding, Room (SQLite), RecyclerView, Fragment, Navigation Drawer.

## Cara menjalankan
1. Android Studio: File > Open > pilih folder `EcoWaste` (berisi `settings.gradle.kts`).
2. Tunggu Gradle Sync. Gradle JDK sebaiknya 17.
3. Run di emulator/HP (minSdk 24).
Versi: AGP 8.0.2, Kotlin 1.8.21, compileSdk 33, Room 2.5.2, Gradle wrapper 8.5.

## Akun demo
- User : user@ecowaste.com / user123
- Admin (hanya 1 akun, tidak ditampilkan di Login): admin@ecowaste.com / EcoAdmin@9
(Di halaman Login ada kotak "Coba Akun Demo?" yang mengisi otomatis.)

## Pembagian fitur (sesuai tugas kelompok)
1. Database & Setup: `data/` (Room: tabel user & sampah), query total berat & total poin di `SampahDao`.
2. Auth & Akun: `SplashActivity`, `RegisterActivity`, `LoginActivity` (validasi + sesi `SessionManager`), `ProfilFragment` + Logout.
3. Dashboard/List/Edukasi: `HomeFragment`, `RiwayatFragment` (RecyclerView `SampahAdapter`), `EdukasiFragment`.
4. CRUD & Poin: `FormSampahActivity` (tambah/edit, poin otomatis), `DetailSampahActivity`, hapus dengan konfirmasi.

## Fitur tambahan
- Dua peran: User dan Admin, menu Navigation Drawer berbeda.
- Beranda: penjelasan SDGs (12, 11, 13, 14, 15) dan alur pengolahan sampah + 3R.
- Statistik user: grafik donat, batang, garis, lencana.
- Dashboard admin: grafik donat/batang/garis, insight, top 5, aktivitas terbaru. Memantau database lewat Flow, jadi berubah langsung saat ada setoran baru.
- Simulasi setoran (saklar, kecepatan, tambah 1, reset) di dashboard admin.
- Ubah nama akun di Profil.

## Skenario demo
0. Semua data mulai dari 0 (tidak ada data contoh).
1. Login user > Tambah Sampah > Simpan, logout, login admin: angka dan grafik bertambah sesuai poin.
2. Opsional: Simulasi Setoran di dashboard admin menambah data acak; tombol Reset ke 0 mengembalikan semuanya.
