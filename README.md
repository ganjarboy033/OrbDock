https://github.com/ganjarboy033/OrbDock/blob/main/media/logo/1798302460890.jpg
![Logo OrbDock](https://github.com/ganjarboy033/OrbDock/blob/main/media/logo/1798302460890.jpg?raw=true)


**OrbDock** menghadirkan menu *start* dan baki aplikasi terbaru (*recent apps tray*) di atas layar yang dapat diakses kapan saja—meningkatkan produktivitas dan mengubah tablet atau ponsel Android Anda menjadi mesin *multitasking* sejati!

OrbDock mendukung **Desktop Mode** bawaan Android 10+, memungkinkan Anda menghubungkan perangkat yang kompatibel ke layar eksternal dan menjalankan aplikasi dalam jendela yang dapat diubah ukurannya layaknya PC. Pada perangkat Android 7.0+, OrbDock juga dapat meluncurkan aplikasi dalam jendela mengambang (*freeform windows*) tanpa perlu layar eksternal maupun akses *root*!

OrbDock juga dapat digunakan pada Android TV (melalui *sideload*) dan Chrome OS—jadikan OrbDock sebagai peluncur aplikasi Android sekunder di Chromebook Anda, atau ubah perangkat TV Box Anda menjadi PC berbasis Android.

## Fitur Utama
* **Start Menu** — Menampilkan semua aplikasi yang terpasang di perangkat, dapat diatur dalam tampilan daftar (*list*) atau kisi (*grid*).
* **Recent Apps Tray** — Menampilkan aplikasi yang baru saja digunakan agar Anda dapat berpindah antar aplikasi dengan cepat.
* **Dapat Diciutkan & Disembunyikan** — Tampilkan saat dibutuhkan, sembunyikan saat layar ingin terlihat bersih.
* **Kustomisasi Luas** — Berbagai pilihan pengaturan untuk menyesuaikan tampilan dan perilaku OrbDock sesuai keinginan Anda.
* **Sematkan & Blokir Aplikasi** — Sematkan aplikasi favorit atau sembunyikan aplikasi yang tidak ingin ditampilkan.
* **Ramah Keyboard & Mouse** — Dirancang agar nyaman digunakan bersama perangkat periferal eksternal.
* **Gratis, Open Source & Tanpa Iklan** — 100% gratis untuk digunakan dan dikembangkan bersama.

#### Mode Desktop (Android 10+, memerlukan layar eksternal)
OrbDock mendukung fitur mode desktop bawaan Android 10+. Hubungkan perangkat Android 10+ yang kompatibel ke layar eksternal dan jalankan aplikasi dalam jendela yang ukurannya dapat diubah. Antarmuka OrbDock akan berjalan di layar eksternal, sementara *launcher* utama tetap berjalan di ponsel Anda.

Mode desktop memerlukan adaptor USB-ke-HDMI (atau *lapdock*) serta perangkat yang mendukung output video. Selain itu, beberapa pengaturan mungkin memerlukan pemberian izin khusus melalui `adb`.

Untuk memulai, buka aplikasi **OrbDock** dan pilih **"Desktop mode"**, lalu centang kotak yang tersedia dan ikuti panduan penyiapan di layar. Untuk informasi lebih lanjut, ketuk ikon tanda tanya `(?)` di sudut kanan atas.

#### Mode Jendela Freeform (Android 7.0+, tanpa layar eksternal)
OrbDock memungkinkan Anda meluncurkan aplikasi dalam jendela mengambang (*freeform*) langsung di layar perangkat Android 7.0+ tanpa memerlukan akses *root* (khusus Android 8.0, 8.1, dan 9, diperlukan perintah `adb shell` satu kali saat penyiapan awal).

Ikuti langkah berikut untuk mengaktifkan mode *freeform*:
1. Centang opsi **"Freeform window support"** di dalam aplikasi OrbDock.
2. Ikuti petunjuk yang muncul pada *pop-up* untuk mengaktifkan pengaturan yang diperlukan (penyiapan satu kali).
3. Buka halaman *Recent Apps* di perangkat Anda dan bersihkan semua aplikasi yang terbuka.
4. Jalankan OrbDock, lalu pilih aplikasi untuk membukanya dalam jendela *freeform*.

Untuk panduan lebih lengkap, buka menu **"Help & instructions for freeform mode"** di dalam aplikasi.

## Log Perubahan (Changelog)
Untuk melihat fitur baru dan pembaruan terbaru pada OrbDock, kunjungi halaman [CHANGELOG.md](https://github.com/ganjarboy033/OrbDock/blob/master/CHANGELOG.md).

## Unduh
*(Anda dapat menambahkan tautan rilis APK GitHub, Play Store, atau F-Droid di bagian ini setelah aplikasi dipublikasikan.)*

* **GitHub Releases**: [Unduh APK Terbaru](https://github.com/ganjarboy033/OrbDock/releases)

## Cara Build dari Source Code
### Prasyarat
* Windows / macOS / Linux
* JDK 8
* Android SDK
* Koneksi internet (untuk mengunduh dependensi)

Setelah semua prasyarat terpenuhi, pastikan *environment variable* `ANDROID_HOME` sudah mengarah ke direktori Android SDK Anda, lalu jalankan perintah berikut di direktori utama proyek:

```bash
./gradlew assembleFreeDebug
Setelah proses build selesai, file APK yang siap dipasang di perangkat Android dapat ditemukan di direktori:
app/build/outputs/apk/free/debug
​Menjalankan Pengujian (Unit Test)
​OrbDock menggunakan Robolectric sebagai framework pengujian unit. Jalankan seluruh rangkaian tes dengan perintah:

./gradlew testFreeDebug




Untuk menghasilkan laporan code coverage menggunakan Jacoco (tersimpan di app/build/jacoco/jacocoHtml):



./gradlew jacocoTestFreeDebugUnitTestReport




Intent intent = new Intent("com.farmerbb.taskbar.APPLY_ICON_PACK");
intent.putExtra("android.intent.extra.PACKAGE_NAME", "com.iconpack.name");
startActivity(intent);



(Catatan: Ubah action intent di atas jika package name aplikasi OrbDock sudah Anda ganti.)
​Kontribusi
​Pull request selalu terbuka! Silakan baca panduan kontribusi untuk informasi lebih lanjut.
​Kredit & Lisensi
​OrbDock dikembangkan berdasarkan proyek open source Taskbar di bawah lisensi Apache-2.0. Terima kasih kepada seluruh kontributor asli Taskbar, termasuk komunitas Android-x86 dan Bliss OS.
