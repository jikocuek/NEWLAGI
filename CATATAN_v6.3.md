# GitPush v6.3

## Baru di v6.3: gaya tampilan (Pengaturan > Gaya tampilan)
- **iOS** (bawaan, seperti sebelumnya), **Editorial** (kertas krem, huruf serif, garis tipis, judul berkepala garis ganda ala koran), dan **Neo Brutalism** (warna tegas, garis hitam tebal, bayangan keras, judul kapital tebal).
- Bisa dikombinasikan dengan mode Terang/Gelap/AMOLED dan warna aksen; pilihan tersimpan.

## Dihapus di v6.3: pencarian GitHub dan lihat profil
- Fitur "Lihat profil & project saya" dan layar profil pengguna dihapus.
- Tab Jelajah (cari repository dan pengguna di seluruh GitHub) dihapus total. Tab bar kini: Repositori, Push, Profil. Catatan v6.1 tentang Jelajah di bawah sudah tidak berlaku.

## Baru di v6.3: README bergambar, release, dan edit file
- **Halaman project** (dibuka dari tab Repositori) punya 3 tab: README, Berkas, Release.
- **README bergambar**: gambar Markdown dan tag <img>, gambar relatif, badge (SVG), GIF dan WebP animasi ikut tampil. Repo privat juga bisa karena memakai tokenmu.
- **Release**: nama, tag, tanggal, penulis, catatan rilis (Markdown + gambar), daftar aset dengan ukuran dan jumlah unduhan; ketuk aset untuk mengunduh.
- **Real-time**: profil, daftar project, README, berkas, dan release menyegarkan diri tiap 20 detik tanpa berkedip; indikator "Live" menunjukkan waktu sinkron terakhir.
- **Edit file** di repo milikmu (atau yang kamu punya izin push): buka file > Edit, ubah, Simpan jadi commit. Tersedia juga "+ File baru" dan "Hapus" di tab Berkas. Bila file sudah diubah orang lain, GitHub menolak sehingga tidak menimpa diam-diam. Batas edit 300 KB per file.
- Penampil file kini menampilkan GIF/WebP animasi dan SVG (bisa pindah ke tampilan kode).
- Dependensi baru: Coil (coil-compose, coil-gif, coil-svg) untuk gambar.

## Baru di v6.2: penampil file dalam aplikasi
- Ketuk file mana pun (Jelajah maupun Repositori) untuk membukanya layar penuh di dalam aplikasi, tanpa ke web.
- Kode berwarna + nomor baris, cari di dalam file (↑↓), bungkus baris on/off, ukuran huruf A−/A+, salin isi.
- README/.md bisa dilihat ter-render atau sebagai kode. Gambar (png/jpg/gif/webp) bisa dicubit untuk zoom.
- Batas pratinjau 2 MB; file biner atau terlalu besar menampilkan pesan.


## Baru di v6.1: tab Jelajah (terpisah dari Push)
- Cari repository di seluruh GitHub (bisa pakai kualifier GitHub seperti user:nama atau topic:android), filter bahasa, urutan, dan muat lebih banyak.
- Detail project: bintang, fork, lisensi, topik, pilih branch, jelajah file dan baca isinya, README.
- Unduh project sebagai ZIP ke Download/GitPush; tetap jalan walau aplikasi ditutup, dengan notifikasi progres.
- Catatan: pencarian GitHub dibatasi 30 permintaan per menit dan 1.000 hasil teratas per pencarian.


## Disarankan (tidak lagi wajib): amankan password keystore
Bila secret KS_PASS belum diset, build memakai password cadangan di app/build.gradle.kts agar tetap berhasil.
Password keystore tidak lagi ada di kode. Di GitHub repo kamu:
Settings > Secrets and variables > Actions > New repository secret
- Nama: KS_PASS
- Isi : password keystore yang sama dengan yang dulu ada di app/build.gradle.kts
  (harus sama persis, supaya APK baru tetap bisa menimpa yang lama)

Opsional: secret KS_B64 (isi keystore di-base64). Bila ada, workflow memakainya, dan file
app/gitpush.keystore boleh dihapus dari repo.

## Baru di v6.0
- Push tetap jalan walau aplikasi ditutup dari recent apps (foreground service + notifikasi progres dan hasil, termasuk hasil build Actions). Buka aplikasi lagi: laporan langsung menyambung.
- Izinkan notifikasi untuk GitPush agar progresnya terlihat; tanpa izin push tetap jalan, hanya notifikasinya tersembunyi.
- Bila proses dihentikan paksa (Force stop) push berhenti; file yang sudah terunggah tidak membuat commit setengah jadi.

## Dari v5.9
- Token GitHub disimpan terenkripsi (Android Keystore); token lama dimigrasikan otomatis. allowBackup dimatikan.
- Menu Bagikan: kirim file/ZIP dari aplikasi lain langsung ke tab Push.
- Push: file yang sama dengan isi repo dilewati, unggah paralel, retry otomatis saat rate limit / gangguan jaringan.
- Folder .git dan file sampah (.DS_Store, Thumbs.db) diabaikan; file > 40 MB dilewati dengan laporan.
- Status GitHub Actions ditampilkan setelah push (berjalan / berhasil / gagal + tautan).

## Perbaikan build (v6.3.3)
- Build gagal: `Profile.kt:112 Unresolved reference: user / userRepos / readmeAuto`. Penyebabnya berkas lama `Profile.kt` (fitur profil pengguna, sudah dihapus di v6.3) masih ada di repo, karena upload ZIP tidak menghapus berkas.
- Workflow kini menghapus `Profile.kt` otomatis sebelum build. Kamu juga boleh menghapusnya manual dari repo: app/src/main/java/com/gitpush/app/Profile.kt.
