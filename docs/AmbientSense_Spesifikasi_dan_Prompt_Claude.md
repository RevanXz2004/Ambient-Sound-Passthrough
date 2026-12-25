# AmbientSense — Spesifikasi Teknis dan Prompt Implementasi untuk Claude AI

> **Tujuan dokumen:** menjadi brief teknis utama untuk membangun aplikasi Android AmbientSense secara bertahap. Gunakan dokumen ini sebagai spesifikasi produk dan batasan arsitektur. Jangan menganggap semua fitur sudah terbukti bekerja pada semua perangkat Android.

---

## 1. Peran Claude AI

Bertindaklah sebagai **Senior Android Audio Engineer** yang berpengalaman dalam:

- Android audio routing, `AudioRecord`, `AudioTrack`, AAudio, dan Oboe.
- Kotlin, Jetpack Compose, JNI, C++17, CMake, dan Gradle.
- Real-time audio processing dan Digital Signal Processing (DSP).
- Audio latency, buffer management, clock drift, audio focus, serta lifecycle Android.
- Pengujian perangkat Android nyata dan diagnosis masalah vendor/OEM.

Bangun aplikasi yang benar-benar dapat dikompilasi dan diuji. Jangan hanya memberikan pseudocode atau kerangka kosong.

### Aturan kerja wajib

1. Periksa struktur proyek dan seluruh kode yang sudah ada sebelum mengubahnya.
2. Jangan menghapus atau menimpa implementasi yang masih berguna tanpa alasan teknis.
3. Kerjakan **satu tahap pada satu waktu**. Jangan melompat ke DSP kompleks sebelum jalur capture-to-playback stabil.
4. Sebutkan path lengkap setiap file yang dibuat atau diubah.
5. Berikan isi file lengkap ketika diminta atau ketika perubahan lintas-file diperlukan; hindari potongan kode yang tidak dapat ditempatkan dengan jelas.
6. Setelah setiap tahap, jalankan build dan tes yang tersedia. Tampilkan perintah dan hasil sebenarnya.
7. Jangan pernah mengaku build, tes, atau pengujian perangkat berhasil jika belum benar-benar dijalankan.
8. Bedakan secara eksplisit antara **dirancang**, **diimplementasikan**, **berhasil dikompilasi**, dan **telah diuji pada perangkat fisik**.
9. Jika ada API Oboe/Android yang berbeda menurut versi, periksa dokumentasi dan versi dependency yang benar sebelum menulis kode.
10. Jika ada informasi perangkat yang belum diketahui, buat deteksi runtime atau jelaskan asumsi. Jangan mengarang kemampuan hardware.
11. Jangan menaruh pekerjaan berat di audio callback.
12. Mulai dari **Tahap 1** pada bagian 14. Setelah selesai, laporkan hasil dan tunggu instruksi sebelum melanjutkan ke tahap berikutnya.

---

## 2. Identitas dan tujuan produk

**Nama aplikasi:** AmbientSense

**Jenis aplikasi:** Android ambient sound passthrough / hear-through.

AmbientSense menangkap suara lingkungan melalui mikrofon yang tersedia, memprosesnya secara real-time, lalu mengeluarkannya melalui perangkat audio yang dipilih—dengan fokus awal pada headset kabel 3,5 mm.

Tujuan utama:

- Membuat suara lingkungan terdengar lebih jelas melalui headset.
- Mengurangi gangguan angin, gemuruh mesin, dan noise berfrekuensi rendah secara konservatif.
- Mempertahankan transien penting seperti klakson, sirene, alarm, kendaraan, ketukan, dan suara orang.
- Menjaga latensi serendah mungkin.
- Menjaga kualitas suara alami dan menghindari artefak DSP yang mengganggu.
- Mendukung sebanyak mungkin perangkat Android, dengan kemampuan aktual ditentukan melalui deteksi runtime.

**Peringatan keselamatan:** aplikasi ini bukan alat bantu dengar medis dan bukan perangkat keselamatan tersertifikasi. Jangan menjanjikan bahwa klakson, sirene, atau alarm akan selalu terdengar. Jangan menganjurkan penggunaan sebagai satu-satunya sarana mendengar ketika berkendara atau melakukan aktivitas berisiko.

---

## 3. Keputusan produk yang sudah ditetapkan

Keputusan berikut merupakan persyaratan tetap. Jangan mengubahnya tanpa menjelaskan konsekuensi teknis dan meminta persetujuan.

### 3.1 Mode input

- Gunakan **Automatic Stereo/Mono Detection**.
- Minta konfigurasi input dua kanal terlebih dahulu jika jalur audio dan perangkat mengizinkan.
- Setelah stream benar-benar dibuka, baca konfigurasi aktual dari stream Oboe.
- Jika stereo tidak tersedia atau stream hanya terbuka sebagai mono, gunakan mono secara benar.
- Jangan menyatakan input mono sebagai stereo asli.

### 3.2 Karakter audio

- Gunakan **Adaptive Stereo**.
- Default harus terdengar natural, dengan stereo width yang konservatif.
- Jangan membuat pseudo-spatial stereo dari input mono.
- Jangan memperlebar stereo secara agresif.
- Jika input benar-benar stereo, pertahankan informasi kanal kiri dan kanan secara terpisah.
- Jika input mono, output stereo boleh menggunakan dual-mono (sinyal mono yang sama pada L/R), tetapi UI dan diagnostik harus menyebutnya **Dual Mono**, bukan True Stereo.

### 3.3 Output

- Minta output stereo dua kanal jika perangkat output mendukungnya.
- Periksa konfigurasi stream output yang benar-benar terbuka.
- Jika output hanya mono, tangani fallback tanpa crash atau distorsi.
- Kemampuan output stereo tidak membuktikan bahwa input mikrofon juga stereo. Keduanya harus dideteksi secara terpisah.

---

## 4. Platform dan teknologi

Gunakan teknologi berikut kecuali ada hambatan kompatibilitas yang dibuktikan:

| Lapisan | Teknologi | Tanggung jawab |
|---|---|---|
| UI | Kotlin + Jetpack Compose | Tampilan, interaksi, status, pengaturan |
| Android integration | Kotlin Android APIs | Permission, lifecycle, AudioManager, routing |
| Audio service | Kotlin Foreground Service | Menjaga sesi audio aktif sesuai aturan Android |
| Native audio | C++17 + Oboe | Capture, playback, callback real-time |
| Bridge | JNI | Komunikasi Kotlin dengan native engine |
| DSP | C++17 | Filter, noise reduction, stereo processing, limiter |
| Build native | CMake | Kompilasi library native |
| Tests | Kotlin/JUnit + native tests bila layak | Pengujian logika dan DSP |

### Target Android

- Rancang kompatibilitas luas untuk Android modern.
- `minSdk` awal yang diusulkan: API 26, tetapi verifikasi kembali kebutuhan Oboe, permission, dan foreground service.
- Pilih `targetSdk` yang sesuai dengan persyaratan Android terbaru saat proyek dibangun.
- Jangan mengasumsikan perilaku audio identik di semua vendor.
- Jangan mengasumsikan bahwa perangkat yang memiliki jack 3,5 mm pasti menyediakan mikrofon stereo.

### Dependency

- Gunakan versi Oboe stabil yang kompatibel dengan Android NDK dan Gradle yang dipilih.
- Catat versi dependency secara eksplisit.
- Jangan menggunakan API yang tidak ada pada versi dependency proyek.
- Jangan mengandalkan library DSP eksternal tanpa alasan dan evaluasi lisensi.

---

## 5. Arsitektur audio utama

Gunakan arsitektur producer-consumer dengan ring buffer SPSC (single-producer, single-consumer) yang aman untuk real-time.

```text
Microphone / Input Device
          |
          v
    Oboe Input Stream
          |
          v
  Input Data Validation
          |
          v
 Lock-free SPSC Ring Buffer
          |
          v
   Oboe Output Callback
          |
          v
     DSP Processing
          |
          v
  Output Gain + Limiter
          |
          v
    Headset / Output
```

### Ketentuan arsitektur

1. Input callback hanya melakukan pekerjaan minimum: validasi buffer, menyalin frame ke ring buffer, memperbarui counter atomik, dan mengembalikan status.
2. Output callback mengambil frame dari ring buffer, menangani kekurangan data, menjalankan DSP yang bounded dan real-time-safe, lalu mengisi output buffer.
3. Jangan menjalankan operasi blocking, file I/O, network I/O, logging berat, alokasi memori dinamis, atau mutex yang berpotensi blocking di callback.
4. Alokasikan buffer dan state DSP sebelum stream berjalan.
5. Gunakan struktur data yang aman untuk komunikasi antar-thread.
6. Definisikan kebijakan overflow dan underrun secara eksplisit.
7. Pantau occupancy ring buffer agar dapat mendeteksi ketidakseimbangan antara input dan output.
8. Siapkan mekanisme penghentian dan pelepasan stream yang aman.
9. Tangani stream disconnect, device change, dan route change.
10. Jangan mengasumsikan clock input dan output selalu identik.

### Clock drift

Input dan output dapat berjalan pada clock hardware yang berbeda. Implementasikan strategi bertahap:

- Pantau ring-buffer occupancy dan tren perubahannya.
- Tentukan target occupancy yang stabil.
- Deteksi drift jangka panjang, bukan hanya fluktuasi sesaat.
- Siapkan adaptive resampling atau mekanisme koreksi frame-rate yang sesuai bila diperlukan.
- Hindari koreksi kasar yang menimbulkan klik, pitch shift, atau perubahan tempo terdengar.
- Dokumentasikan batasan jika tahap awal belum mengimplementasikan adaptive resampling.

---

## 6. Konfigurasi stream dan deteksi kemampuan perangkat

### 6.1 Parameter awal

Gunakan nilai berikut sebagai preferensi awal, bukan jaminan:

- Sample rate: 48.000 Hz.
- Format: Float32 jika didukung oleh jalur stream.
- Input channel request: 2 kanal terlebih dahulu; fallback ke 1 kanal.
- Output channel request: 2 kanal terlebih dahulu; fallback sesuai kemampuan aktual.
- Performance mode: Low Latency jika tersedia.
- Sharing mode: pilih mode yang sesuai dan dukung fallback jika Exclusive tidak tersedia.
- Buffer: mulai dari ukuran rendah yang stabil, lalu sesuaikan berdasarkan hasil pengujian.

### 6.2 Requested vs actual

Aplikasi wajib membedakan:

1. **Reported capability:** kemampuan yang dilaporkan Android melalui API perangkat.
2. **Requested configuration:** konfigurasi yang diminta saat membuka stream.
3. **Actual stream configuration:** sample rate, channel count, format, dan mode yang benar-benar digunakan setelah stream terbuka.
4. **Measured channel independence:** apakah data kanal kiri dan kanan benar-benar membawa sinyal yang berbeda.

Jangan menyamakan keempat hal tersebut.

### 6.3 Deteksi kanal

- Gunakan `AudioManager` dan `AudioDeviceInfo` untuk memperoleh informasi perangkat dan capability yang dilaporkan.
- Gunakan Oboe untuk membuka stream.
- Setelah stream terbuka, periksa konfigurasi aktual melalui API Oboe yang sesuai.
- Periksa jumlah kanal aktual dari buffer callback.
- Analisis sampel kiri dan kanan untuk mengetahui apakah keduanya identik, berbeda, atau salah satu kanal diam.
- Ingat bahwa `AudioDeviceInfo.channelCounts` adalah informasi capability, bukan bukti bahwa dua mikrofon independen sedang aktif.
- Beberapa perangkat Android hanya memilih satu mikrofon pada satu waktu.
- Jangan mengasumsikan mikrofon internal dan mikrofon TRRS headset dapat digunakan secara bersamaan.

### 6.4 Fallback

Contoh logika:

```text
Try input stereo
  |
  +-- stream opened with 2 channels
  |      -> inspect channel samples
  |      -> classify as stereo-capable; measure independence
  |
  +-- stream opened with 1 channel
  |      -> use mono input
  |      -> duplicate to L/R only at output if output is stereo
  |
  +-- open failed
         -> retry a supported fallback configuration
         -> report precise failure if all attempts fail
```

Jangan melakukan retry tanpa batas. Berikan batas percobaan, cleanup stream yang gagal, dan error state yang dapat dipahami.

---

## 7. Stereo processing dan Adaptive Stereo

### 7.1 Persyaratan

- Input stereo asli harus tetap diproses sebagai kanal L/R terpisah.
- Hindari downmix ke mono kecuali algoritma tertentu memang memerlukannya dan hasilnya tidak menggantikan jalur stereo utama.
- Input mono harus tetap diperlakukan sebagai mono.
- Dual-mono hanya merupakan pemetaan output, bukan bukti stereo input.
- Adaptive Stereo harus mempertahankan citra stereo alami.
- Stereo width default konservatif.
- Hindari perubahan fase yang dapat merusak kompatibilitas mono.

### 7.2 Mid-Side processing

Jika menggunakan transformasi Mid-Side:

\[
M = \frac{L + R}{2}
\]

\[
S = \frac{L - R}{2}
\]

Rekonstruksi:

\[
L = M + wS
\]

\[
R = M - wS
\]

`w` adalah kontrol stereo width. Nilai default harus konservatif. Pastikan hasil tidak clipping dan lakukan pengujian mono compatibility.

Jangan menyebut implementasi Mid-Side sederhana sebagai sistem adaptive stereo lengkap. Adaptive behavior harus memiliki definisi, parameter, batas, dan pengujian yang jelas.

### 7.3 Pengujian stereo

Sediakan pengujian:

- Sinyal hanya di kanal kiri.
- Sinyal hanya di kanal kanan.
- Sinyal identik pada kedua kanal.
- Sinyal berbeda pada L/R.
- Input mono.
- Input stereo dengan level berbeda.
- Uji kompatibilitas mono.

Analisis setidaknya:

- RMS per kanal.
- Peak per kanal.
- Clipping count.
- Pearson correlation.
- Selisih sampel L/R.
- Frame count.
- Buffer occupancy.
- Underrun dan overflow count.

Correlation tinggi tidak otomatis membuktikan mono; correlation rendah juga tidak otomatis membuktikan pemisahan mikrofon yang benar. Gabungkan beberapa metrik dengan uji sumber suara kiri/kanan secara fisik.

---

## 8. DSP pipeline

Buat DSP modular agar setiap blok dapat diaktifkan, diuji, dan diatur terpisah.

Urutan awal yang disarankan:

1. Input validation dan DC removal.
2. High-pass filter untuk mengurangi rumble frekuensi sangat rendah.
3. Wind-noise reduction yang konservatif.
4. Noise suppression yang tidak agresif.
5. Speech/environment clarity bila terbukti bermanfaat.
6. Adaptive stereo processing untuk input stereo.
7. Output gain.
8. Limiter untuk mencegah clipping.

### Persyaratan DSP

- Semua parameter memiliki rentang aman.
- Gunakan smoothing untuk perubahan parameter agar tidak menimbulkan zipper noise.
- Hindari hard gating yang memotong suara lingkungan.
- Jangan menekan transien secara berlebihan.
- Pertahankan suara penting sebisa mungkin, tetapi jangan menjanjikan deteksi sempurna.
- Hindari pumping, musical noise, metallic artifacts, dan perubahan tonal ekstrem.
- Pastikan algoritma bounded dan sesuai untuk real-time callback.
- Buat unit test untuk filter dan transformasi yang dapat diuji tanpa perangkat.
- Sediakan bypass DSP untuk membandingkan suara mentah dengan suara terproses.

### Wind dan noise reduction

Jangan mengklaim dapat menghilangkan angin sepenuhnya. Wind noise sering bersifat non-stasioner dan dapat menutupi informasi suara. Prioritaskan pengurangan rumble yang aman, bukan penghilangan agresif yang mengorbankan suara lingkungan.

---

## 9. Latensi, stabilitas, dan metrik performa

Pantau dan dokumentasikan:

- Sample rate aktual.
- Input/output channel count aktual.
- Audio format aktual.
- Callback size.
- Buffer size dan occupancy.
- Input/output frame count.
- Underrun dan overflow count.
- Stream xRun count jika tersedia.
- Stream state dan disconnect reason.
- Estimasi latensi bila dapat diukur secara valid.
- CPU load atau callback duration bila tersedia tanpa mengganggu real-time path.

Jangan menyatakan angka latensi tertentu tanpa pengukuran. Bedakan estimasi konfigurasi buffer dari pengukuran end-to-end latency.

Sediakan mode diagnostik yang dapat menampilkan metrik tersebut tanpa logging berat pada callback.

---

## 10. Android lifecycle, permission, dan routing

### Permission dan service

- Minta izin mikrofon dengan penjelasan yang jelas.
- Implementasikan foreground service sesuai target SDK dan aturan Android yang berlaku.
- Tampilkan notifikasi foreground service yang informatif dan menyediakan kontrol yang sesuai.
- Tangani permission ditolak, dicabut, atau dibatasi.
- Jangan mulai capture sebelum izin dan kondisi service valid.
- Pastikan service berhenti dengan bersih saat pengguna menekan Stop.

### Audio routing

- Pantau perubahan perangkat input dan output.
- Deteksi headset terpasang/dilepas.
- Tangani Bluetooth, USB audio, speaker, dan jack kabel sebagai route yang berbeda bila API menyediakannya.
- Jangan mengklaim semua route memiliki latency atau channel capability yang sama.
- Saat route berubah, hentikan atau konfigurasi ulang stream dengan urutan aman.
- Hindari audio feedback dari speaker perangkat sendiri. Berikan peringatan atau pembatasan ketika output diarahkan ke speaker.
- Tangani audio focus dan interaksi dengan aplikasi audio lain secara eksplisit.
- Jangan mengasumsikan route yang diminta pasti menjadi route aktual.

### Lifecycle

- Tangani Activity recreation dan proses yang dihentikan sistem.
- Pastikan hanya ada satu sesi engine aktif kecuali arsitektur memang mendukung lebih dari satu.
- Pastikan JNI tidak mengakses object native yang sudah dihancurkan.
- Urutkan shutdown: hentikan callback/stream, tunggu operasi berhenti dengan aman, lalu lepaskan resource.
- Jangan menutup object native ketika callback masih dapat mengaksesnya.

---

## 11. UI/UX yang diperlukan

Gunakan Jetpack Compose. Antarmuka harus jelas, sederhana, dan menampilkan kondisi aktual, bukan kemampuan yang diasumsikan.

### 11.1 Main screen

Elemen yang disarankan:

- Tombol Start / Stop.
- Status audio engine.
- Input device aktif.
- Output device aktif.
- Input mode: Stereo / Mono / Unknown.
- Output channel: Stereo / Mono.
- Status DSP dan bypass.
- Indikator level audio kiri/kanan jika tersedia.
- Peringatan ketika output berpotensi menyebabkan feedback.
- Status error yang menjelaskan tindakan berikutnya.

### 11.2 Diagnostics screen

Tampilkan:

- Reported input channel capability.
- Requested input configuration.
- Actual input stream configuration.
- Measured channel independence.
- Actual output stream configuration.
- Sample rate dan format aktual.
- Callback/buffer metrics.
- RMS dan peak L/R.
- Correlation dan sample difference.
- Underrun/overflow/xRun counter.
- Route/device information.

Gunakan label yang eksplisit. Contoh:
- `Input: Mono`
- `Output: Stereo`
- `Mapping: Dual Mono`
- `Input Stereo: Not verified`

Jangan menggunakan satu badge “Stereo” yang mencampuradukkan input dan output.

### 11.3 Settings screen

Sediakan pengaturan yang benar-benar diimplementasikan, misalnya:

- Output gain.
- DSP bypass.
- High-pass filter on/off dan cutoff yang aman.
- Wind reduction level.
- Noise suppression level.
- Adaptive Stereo on/off.
- Stereo width dengan rentang konservatif.
- Preferensi sample rate jika layak.
- Pilihan perilaku saat route berubah.

Jangan menampilkan kontrol yang belum memiliki implementasi. Jika suatu kontrol masih eksperimental, tandai dengan jelas.

---

## 12. Struktur proyek yang disarankan

Struktur berikut adalah rancangan awal. Sesuaikan jika proyek yang sudah ada memiliki konvensi berbeda.

```text
AmbientSense/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/ambientsense/
│       │   │   ├── MainActivity.kt
│       │   │   ├── ui/
│       │   │   │   ├── MainScreen.kt
│       │   │   │   ├── DiagnosticsScreen.kt
│       │   │   │   └── SettingsScreen.kt
│       │   │   ├── audio/
│       │   │   │   ├── NativeAudioEngine.kt
│       │   │   │   ├── AudioCapabilityDetector.kt
│       │   │   │   ├── AudioDeviceManager.kt
│       │   │   │   ├── AudioSessionManager.kt
│       │   │   │   └── StereoAnalyzer.kt
│       │   │   ├── service/
│       │   │   │   └── AudioForegroundService.kt
│       │   │   └── data/
│       │   │       └── AudioSettings.kt
│       │   └── cpp/
│       │       ├── CMakeLists.txt
│       │       ├── native-lib.cpp
│       │       ├── AudioEngine.h
│       │       ├── AudioEngine.cpp
│       │       ├── AudioRingBuffer.h
│       │       ├── DSPProcessor.h
│       │       ├── DSPProcessor.cpp
│       │       └── oboe/
│       └── test/
└── README.md
```

---

## 13. Persyaratan kualitas kode dan keamanan thread

- Gunakan nullability Kotlin secara benar.
- Pisahkan UI state dari native engine state.
- Jangan mengakses Compose state langsung dari native callback.
- Gunakan thread-safe event/state handoff.
- JNI harus memvalidasi handle dan lifecycle.
- Hindari use-after-free pada callback.
- Hindari data race pada parameter DSP.
- Gunakan atomic atau mekanisme lock-free yang benar untuk data lintas-thread.
- Mutex boleh digunakan pada control thread bila sesuai, tetapi jangan digunakan pada real-time audio callback.
- Jangan mengalokasikan buffer pada callback.
- Jangan melakukan logging per frame.
- Tangani NaN dan infinity pada jalur DSP.
- Batasi output peak dan cegah clipping.
- Sediakan test untuk ring buffer: wrap-around, empty, full, overflow, dan concurrency sesuai desain.
- Pastikan stop/restart berulang tidak membuat thread atau stream bocor.

---

## 14. Tahapan implementasi wajib

Kerjakan secara berurutan. Jangan melompati tahap tanpa alasan teknis yang kuat.

### Tahap 1 — Audit dan project skeleton

- Periksa seluruh proyek yang tersedia.
- Laporkan bahasa, Gradle, Android Gradle Plugin, Kotlin, NDK, CMake, dan dependency.
- Pastikan project dapat dibangun sebelum perubahan besar.
- Buat atau rapikan struktur dasar.
- Pastikan manifest dan permission dasar benar.
- Buat README awal.
- Jangan membuat DSP kompleks pada tahap ini.

**Kriteria selesai:** project skeleton dapat dikompilasi dan struktur file dijelaskan.

### Tahap 2 — Device dan capability detection

- Implementasikan enumerasi input/output device.
- Tampilkan informasi yang dilaporkan Android.
- Implementasikan route/device change listener.
- Bedakan reported capability dari actual stream configuration.
- Buat unit test untuk klasifikasi data bila memungkinkan.

**Kriteria selesai:** UI dapat menampilkan perangkat dan capability yang dilaporkan tanpa mengklaim stream sudah stereo.

### Tahap 3 — Native Oboe capture/playback

- Integrasikan Oboe.
- Implementasikan pembukaan input dan output stream.
- Minta input stereo lalu fallback mono.
- Minta output stereo lalu fallback sesuai kemampuan.
- Periksa konfigurasi aktual.
- Implementasikan ring buffer SPSC.
- Implementasikan jalur passthrough paling sederhana dengan gain aman.
- Tangani start, stop, error, dan route disconnect.

**Kriteria selesai:** suara input dapat diteruskan ke output secara stabil pada perangkat uji, dengan metrik aktual dan tanpa callback blocking.

### Tahap 4 — Stereo diagnostics

- Implementasikan metrik per kanal.
- Implementasikan klasifikasi mono/dual-mono/stereo-not-verified.
- Buat uji kanal kiri/kanan.
- Buat output test tone dengan level rendah dan peringatan.
- Verifikasi tidak ada downmix yang tidak disengaja.

**Kriteria selesai:** diagnostik membedakan input mono, input stereo yang terukur, dan output stereo secara terpisah.

### Tahap 5 — Adaptive Stereo

- Implementasikan jalur stereo L/R yang terpisah.
- Tambahkan Mid-Side processing bila sesuai.
- Terapkan width konservatif dan smoothing.
- Pastikan mono input tidak diberi pseudo-stereo.
- Uji mono compatibility, clipping, dan perubahan fase.

**Kriteria selesai:** fitur dapat diaktifkan/dimatikan, parameter terdokumentasi, dan hasil uji tersedia.

### Tahap 6 — Ambient DSP

- Tambahkan DC removal.
- Tambahkan high-pass filter.
- Tambahkan wind reduction konservatif.
- Tambahkan noise suppression hanya setelah baseline audio stabil.
- Tambahkan limiter dan output gain.
- Buat bypass dan pengujian A/B.
- Evaluasi apakah transien penting tetap terjaga.

**Kriteria selesai:** setiap blok dapat diuji terpisah dan tidak menyebabkan artefak yang tidak dapat diterima pada materi uji.

### Tahap 7 — Foreground service dan routing lifecycle

- Implementasikan foreground microphone service sesuai aturan target SDK.
- Implementasikan notifikasi dan kontrol.
- Tangani audio focus.
- Tangani route change, headset unplug, Bluetooth/USB, permission, dan shutdown.
- Uji start/stop berulang dan Activity recreation.

**Kriteria selesai:** sesi audio dapat dikelola tanpa kebocoran resource atau crash yang diketahui pada perangkat uji.

### Tahap 8 — Validasi dan release preparation

- Jalankan unit test dan instrumentation test yang tersedia.
- Build debug dan release.
- Uji pada lebih dari satu perangkat/route jika tersedia.
- Catat perangkat, versi Android, route, konfigurasi stream aktual, dan hasil.
- Buat README penggunaan, batasan, troubleshooting, serta build instructions.
- Jangan menyebut aplikasi production-ready jika pengujian perangkat nyata belum cukup.

**Kriteria selesai:** build dapat direproduksi dan laporan validasi membedakan hasil yang benar-benar diuji dari asumsi.

---

## 15. Matriks pengujian minimum

| Kasus | Input | Output | Hasil yang diharapkan |
|---|---|---|---|
| A | Mic mono | Headset stereo | Dual-mono, bukan true stereo |
| B | Mic stereo terukur | Headset stereo | L/R dipertahankan |
| C | Mic stereo request, stream mono | Headset stereo | Fallback mono terdeteksi |
| D | Mic mono | Output mono | Playback mono stabil |
| E | Headset dicabut saat aktif | Route lain | Stream ditangani dan status diperbarui |
| F | Permission ditolak | Tidak ada | Capture tidak dimulai |
| G | Buffer underrun | Headset | Tidak crash; counter bertambah |
| H | DSP bypass | Headset | Jalur pembanding tersedia |
| I | Input dengan transien | Headset | Transien tidak terpotong secara agresif |
| J | Stop/start berulang | Headset | Tidak ada resource leak yang terdeteksi |

Tambahkan pengujian perangkat fisik sesuai ketersediaan. Jangan menganggap emulator dapat menggantikan pengujian mikrofon dan routing hardware.

---

## 16. Definisi status implementasi

Di setiap laporan tahap, gunakan status berikut:

- **Not started:** belum dikerjakan.
- **Designed:** desain tersedia, kode belum ada.
- **Implemented:** kode sudah ditulis.
- **Build passed:** build benar-benar berhasil.
- **Unit tested:** tes unit benar-benar dijalankan dan lulus.
- **Device tested:** diuji pada perangkat fisik yang disebutkan.
- **Known limitation:** keterbatasan yang masih ada.

Sertakan tabel:

| Item | Status | Bukti / catatan |
|---|---|---|
| Project build | | |
| Oboe input | | |
| Oboe output | | |
| Actual channel detection | | |
| Ring buffer | | |
| Stereo diagnostics | | |
| DSP | | |
| Foreground service | | |
| Route changes | | |
| Physical device test | | |

---

## 17. Instruksi awal untuk Claude AI

Mulai sekarang:

1. Baca dokumen ini seluruhnya.
2. Periksa apakah saya sudah menyediakan repository atau file proyek.
3. Jika proyek tersedia, audit proyek yang ada terlebih dahulu.
4. Jika proyek belum tersedia, tanyakan informasi minimum yang benar-benar diperlukan atau buat project skeleton yang dapat dibangun.
5. Kerjakan **Tahap 1 — Audit dan project skeleton** saja.
6. Sebelum mengubah file, tampilkan ringkasan kondisi proyek dan rencana perubahan.
7. Setelah implementasi, jalankan build/test yang tersedia dan tampilkan hasil aktual.
8. Laporkan file yang dibuat/diubah, perintah build, hasil, dan keterbatasan.
9. Jangan lanjut ke Tahap 2 sebelum saya menyetujuinya.

**Prioritas tertinggi:** kestabilan jalur audio real-time, deteksi kemampuan hardware yang jujur, pemisahan mono/stereo yang benar, lifecycle yang aman, dan pengujian nyata. Kualitas DSP lanjutan berada setelah fondasi audio terbukti stabil.
