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

## Update 25 Des 2026 (Tahap 2)
- User: ikon sudah ada, minta lanjut tahap berikutnya.
- Versi 0.2.0: daftar perangkat input/output, listener cabut/pasang, peringatan speaker, unit test klasifikasi.
- Status: ditulis; BELUM di-build, test BELUM dijalankan, BELUM diuji di HP.
- Berikutnya: uji headset dicabut/dipasang, kirim screenshot, lalu setujui Tahap 3 (Oboe, suara ke headset).

## Hasil uji Tahap 2 (25 Des 2026, screenshot user)
- Build 0.2.0 jalan di HP; daftar perangkat tampil.
- Nama perangkat dilaporkan sebagai ASUS_AI2201.
- Headset kabel (h2w) terdeteksi sebagai input (id 330) dan output (id 325), keduanya dilaporkan hingga 2 kanal (belum diverifikasi).
- Mic internal (id 20, 21) dilaporkan hingga 6 kanal.
- Tipe 16 = FM tuner, tipe 25 = remote submix; label sudah ditambahkan (belum di-build).
- Belum dikonfirmasi: daftar berubah saat headset dicabut/dipasang.
- Berikutnya: Tahap 3 (menunggu persetujuan).

## Uji cabut headset (25 Des 2026, 22:22)
- Headset dicabut: kartu headset hilang dari daftar Output (lolos).
- Daftar Input (bagian headset) dan peringatan speaker tidak terlihat di screenshot, belum dikonfirmasi.
- Berikutnya: Tahap 3, menunggu balasan "lanjut Tahap 3".

## Uji pasang ulang headset (25 Des 2026, 22:25)
- Headset dipasang lagi: muncul kembali di Input dengan id baru (339). Lolos.
- Tahap 2: device tested (daftar, cabut, pasang). Peringatan speaker belum dikonfirmasi.
- Label tipe 16/25 belum ada di APK yang dipakai; ikut build berikutnya.
- Berikutnya: Tahap 3, menunggu persetujuan.

## Tahap 3 (25 Des 2026), versi 0.3.0
- User menyetujui Tahap 3.
- Dibuat: engine Oboe 1.9.3 (input 2 kanal, fallback mono; output stereo), ring buffer SPSC, Start/Stop, slider volume (awal 30%), statistik aktual.
- Ring buffer: LULUS tes g++ dengan ThreadSanitizer di container.
- Engine, UI, APK: BELUM di-build, BELUM diuji di HP.
- Batasan: berhenti saat app ke background/layar mati (foreground service = Tahap 7); audio focus belum ada; drift hanya dikoreksi kasar (skip frame); Start diblokir tanpa headset.
- Uji: Start, bicara/ketuk, Stop berulang, cabut headset saat aktif, screenshot statistik.

\n## Perbaikan gain passthrough\n- Gain lama dibatasi 0..1; 100% berarti unity gain (0 dB), bukan amplifikasi.\n- Peak input lama dibulatkan ke integer persen; sinyal <1% tampil sebagai 0%.\n- Revisi: gain 0..4×, default 1×; linked stereo peak limiter ceiling 0.95 dan release sekitar 80 ms; peak tampil dengan desimal dan dBFS.\n- Jalur mono/stereo, ring buffer, sample rate, dan routing dasar tidak diubah.\n- Source diubah; build dan uji perangkat BELUM dijalankan.\n- Limiter sederhana tanpa lookahead, bukan loudness compressor/AGC. Gain tinggi dapat menaikkan noise latar.\n- Uji bertahap 1×, 1.5×, 2×, lalu 3× dengan volume headset rendah.\n