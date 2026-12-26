<div align="center">

<img src="media/readme/hero.svg" alt="OrbDock" width="100%">

![Android](https://img.shields.io/badge/Android-5.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Versi](https://img.shields.io/badge/Versi-6.2.2-22d3ee?style=for-the-badge)
![Lisensi](https://img.shields.io/badge/Lisensi-Apache%202.0-a78bfa?style=for-the-badge)

**Peluncur mengambang yang tidak menghalangi layarmu.**

[⬇️ Unduh](https://github.com/ganjarboy033/OrbDock/releases) • [✨ Fitur](#-fitur) • [🛠️ Build](#️-build)

</div>

## 🌀 Cara kerjanya

<div align="center"><img src="media/readme/demo.svg" alt="Animasi bola memanjang jadi kapsul aplikasi" width="90%"></div>

| Aksi | Hasil |
|---|---|
| Ketuk | Bola membuka kapsul aplikasi dan aksi cepat |
| Seret | Pindahkan, lalu menempel ke tepi layar |
| Geser ke atas | Buka daftar aplikasi (jika gestur aktif) |
| Geser kiri/kanan | Atur volume (saat kapsul terbuka atau posisi terkunci) |

## ✨ Fitur

- 🫧 **Bola ala AssistiveTouch** dengan arah kapsul otomatis, mendatar, atau menurun.
- 🚀 **Start menu, aplikasi terbaru, pin, dan sembunyikan aplikasi.**
- 🪟 **Jendela mengambang** (Android 7+) dan **mode desktop** (Android 10+, layar eksternal). Dukungan tergantung perangkat.
- 🎛️ **Kontrol cepat:** senter, screenshot, kunci layar, volume, kecerahan, dan media.
- 🧊 **Glass UI**, auto-hide pintar, pengunci posisi, dan mode hemat daya.
- 📊 **Monitor:** baterai, jam, kecepatan internet, RAM, dan suhu baterai.
- 🌏 **Bahasa** Indonesia, Sunda, dan Inggris.

<details>
<summary><b>🔐 Izin yang mungkin diminta</b></summary>

- **Tampil di atas aplikasi lain:** untuk bola mengambang.
- **Akses penggunaan:** untuk daftar aplikasi terbaru.
- Beberapa fitur lanjutan butuh perintah `adb`.

</details>

## 🛠️ Build

Butuh **JDK 21** dan Android SDK 34.

```bash
./gradlew assembleDebug
```

APK ada di `app/build/outputs/apk/debug/` (arm64-v8a dan armeabi-v7a).

## ❤️ Kredit

OrbDock dikembangkan dari [Taskbar](https://github.com/farmerbb/Taskbar) karya Braden Farmer, di bawah [Apache License 2.0](LICENSE). Lihat juga [NOTICE](NOTICE).
