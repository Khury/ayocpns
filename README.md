# ayocpns

Aplikasi Android untuk latihan SKD CPNS.

Menu tes: SKD utuh, TWK, TIU (Pematangan TIU dan TIU sebenarnya), dan TKP. Yang sudah dibangun baru **Pematangan TIU**, latihan konsep TIU yang bisa dikerjakan tanpa coretan; menu lainnya menampilkan pemberitahuan bahwa fiturnya belum dibangun.

Beranda menampilkan passing grade SKD 2026 (TWK 65/150, TIU 80/175, TKP 166/225), target nilai pribadi per tes yang bisa diatur sendiri, dan grafik nilai 10 percobaan terakhir dengan garis passing grade dan target.

## Fitur

- 5 paket soal, masing-masing 35 soal (sama dengan jumlah soal TIU di SKD 2026).
- Komposisi per paket: 8 silogisme dasar, 12 persen ↔ pecahan, 8 angka hafalan, 7 figural.
- Timer 33:20 (waktu SKD 100 menit ÷ 3). Saat waktu habis muncul pemberitahuan, tetapi pengerjaan tetap bisa dilanjutkan; waktu lebihnya ditampilkan.
- Lama pengerjaan dicatat, total dan per soal (termasuk saat soal dibuka kembali).
- Urutan pilihan jawaban diacak setiap kali tes dimulai dan tetap sama selama tes itu. Jika paket pernah dikerjakan, jawaban benar dipindah dari huruf sebelumnya. Review memakai urutan yang sama seperti saat tes.
- Soal bisa dilewati, lalu dibuka kembali lewat tombol Sebelumnya atau panel navigasi nomor soal.
- Review: soal, jawaban yang dipilih, dan jawaban benar kalau jawaban salah atau kosong, beserta konsep dan penjelasan singkat.
- Hasil per konsep (benar per kategori dan rata-rata waktu per soal) untuk melihat konsep mana yang paling membantu.
- Mode terang, mode malam, atau ikuti sistem (tombol di pojok kanan atas, pilihan disimpan).
- Soal ditampilkan dalam kotak tersendiri, terpisah dari pilihan jawaban.
- Nomor soal berkode warna: hijau = sudah dijawab, abu-abu = belum, bingkai = soal aktif. Tampil sebagai baris nomor di atas soal dan sebagai panel navigasi lengkap.
- Riwayat semua percobaan. Semua data disimpan lokal di perangkat (Room/SQLite), tanpa server.

Skor mengikuti TIU: benar 5, salah atau kosong 0 (maksimal 175).

Acuan aturan: KepmenPANRB No. 674 Tahun 2026, SKD 110 soal (TWK 30, TIU 35, TKP 45) dalam 100 menit.

## APK

APK debug terbaru ada di folder [`apk/`](apk/).

## Tech stack

Kotlin, Jetpack Compose (Material 3), Navigation Compose, Room. minSdk 26 (Android 8.0), targetSdk 35.

## Struktur

- `data/questions/`: bank soal. Soal dibangkitkan secara deterministik dari seed paket, jadi isi paket selalu sama dan review tetap cocok dengan soal yang dikerjakan. Mengubah generator akan mengubah isi paket dan membuat review lama tidak cocok lagi.
- `data/db/`: Room (tabel `attempts` dan `attempt_answers`).
- `ui/`: layar beranda, tes, hasil, review, riwayat. Gambar figural digambar dengan Canvas (`ui/components/FigurePanel.kt`).

## Build

```bash
./gradlew :app:testDebugUnitTest   # uji bank soal
./gradlew :app:assembleDebug       # APK di app/build/outputs/apk/debug/
```

Butuh JDK 17+ dan Android SDK (platform 35). Buka folder ini di Android Studio, atau isi `sdk.dir` di `local.properties`.
