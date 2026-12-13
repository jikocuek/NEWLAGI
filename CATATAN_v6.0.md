# GitPush v6.0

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
