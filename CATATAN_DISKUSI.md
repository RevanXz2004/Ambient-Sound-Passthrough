# AmbientSense: Catatan Diskusi
Terakhir diperbarui: 25 Des 2026

## Cara lanjut di akun lain
Unggah file ini, `AmbientSense.zip`, lalu minta: "Lanjutkan dari catatan ini."
(Spesifikasi ada di `docs/` dalam zip.)

## Permintaan
- Dokumen spesifikasi AmbientSense adalah acuan utama.
- Kerjakan per tahap, mulai Tahap 1; tunggu persetujuan sebelum lanjut.
- Jangan klaim berhasil jika belum diuji.
- Setiap poin diskusi dicatat dalam file md berbentuk poin.

## Hasil audit
- Belum ada proyek kode, hanya spesifikasi.
- Container Claude: tanpa Android SDK/NDK, Gradle, javac, internet. Build tidak bisa dilakukan di sana.

## Tahap 1
- Dibuat: skeleton Compose, izin mikrofon, stub JNI/CMake, workflow GitHub Actions, README.
- Build: BELUM dijalankan. Uji perangkat: BELUM.

## Langkah berikutnya
- [ ] Push ke GitHub, cek Actions; kirim log bila gagal.
- [ ] Pasang APK, cek teks "Native: JNI OK (C++17)" dan izin mikrofon.
- [ ] Setujui Tahap 2 (deteksi perangkat dan capability).

## Update 25 Des 2026 (hasil uji Tahap 1)
- APK terpasang di HP: "JNI OK (C++17)" dan izin mikrofon diberikan (dari screenshot).
- Tidak ada suara di headset: wajar, engine audio belum dibuat (Tahap 3).
- Ikon dari gambar user dipasang, versi 0.1.1. Belum di-build.
- Menunggu persetujuan: Tahap 2 (deteksi perangkat), lalu Tahap 3 (suara ke headset).
