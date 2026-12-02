# Akademik — UAS Praktikum Client-Server (Kelas Karyawan)

Aplikasi Android **Akademik** (Kotlin) untuk mengelola data mahasiswa lewat REST API `mahasiswa.php`
(GET list, search, detail, POST, PUT, DELETE).

## Identitas

| | |
|---|---|
| Nama | Hadiansyah |
| NIM | 2511520015 |
| Kelas | Karyawan |
| Package | `com.hdi2511520015.akademik` |

## Link Repo

- Repo 1 — REST API: https://github.com/hadiansyah66122-rgb/repo1-be-uas
  (letakkan hasil clone di `htdocs/be`: `git clone https://github.com/hadiansyah66122-rgb/repo1-be-uas.git be`)
- Repo 2 — Aplikasi Android (repo ini): https://github.com/hadiansyah66122-rgb/repo2-fe-uas

## Stack

Android Studio, ViewBinding, Retrofit + Gson, Kotlin Coroutines + Lifecycle KTX,
OkHttp Logging-Interceptor, RecyclerView, Material.

## BASE_URL

Diatur di `app/src/main/java/com/hdi2511520015/akademik/api/ApiConfig.kt`:

```
http://10.0.2.2/be/api/
```

- Perangkat yang dipakai: **Android Emulator** (`10.0.2.2` = localhost laptop).
- Jika server memakai port selain 80, tulis portnya, contoh `http://10.0.2.2:8080/be/api/`.
- Jika memakai HP fisik: ganti dengan `http://[IP_LAN_Laptop]/be/api/`
  (HP dan laptop satu WiFi, port 80/8080 dibuka di firewall).

## Cara Menjalankan

1. **Server:** jalankan Apache + MySQL (XAMPP/Laragon/MAMP), letakkan repo REST API di folder web server
   (`htdocs/be`), lalu import `database/pdcs.sql`.
   Pastikan `http://localhost/be/api/mahasiswa.php` menampilkan JSON di browser/Postman.
2. **Aplikasi:** buka folder project ini di Android Studio, tunggu Gradle Sync selesai, pilih emulator, klik **Run**.
3. Tekan **Uji Koneksi API** — status harus berubah hijau "Terhubung (HTTP 200)".

## Fitur

| Fitur | Endpoint |
|---|---|
| Uji koneksi + jumlah data | `GET mahasiswa.php` |
| List mahasiswa (RecyclerView) | `GET mahasiswa.php` |
| Cari nama / NIM | `GET mahasiswa.php?search=` |
| Detail (dialog) | `GET mahasiswa.php?id=` |
| Tambah | `POST mahasiswa.php` → 201 |
| Edit | `PUT mahasiswa.php?id=` → 200 |
| Hapus (dengan konfirmasi) | `DELETE mahasiswa.php?id=` → 200 |

Data uji memakai NIM sendiri: **Hadiansyah — 2511520015** (jurusan_id 1).

## Daftar Screenshot (`screenshots/`)

| # | File | Keterangan |
|---|---|---|
| 1 | `01-setup-koneksi.png` | Uji Koneksi API: status hijau "Terhubung (HTTP 200)"; Logcat `GET .../be/api/mahasiswa.php` → `200 OK` |
| 2 | `02-get-list.png` | Daftar mahasiswa tampil di RecyclerView; Logcat `GET .../be/api/mahasiswa.php` → `200 OK` |
| 3 | `03-get-search.png` | Pencarian NIM sendiri (`GET ?search=2511520015`), hasil 1 data |
| 4 | `04-post-form.png` | Form Tambah terisi data sendiri (Hadiansyah, 2511520015, Informatika) sebelum SIMPAN |
| 5 | `05-post-201.png` | Setelah `POST` berhasil (201), list ter-refresh dan data Hadiansyah muncul |
| 6a | `06a-put-form.png` | Form Edit terisi otomatis (ID 10), nama diubah menjadi "Hadiansyah Update" |
| 6 | `06-put-200.png` | Setelah `PUT ?id=` berhasil (200), list menampilkan nama yang sudah diubah |
| 7a | `07a-delete-konfirmasi.png` | Dialog konfirmasi Hapus sebelum `DELETE` dijalankan |
| 7 | `07-delete-200.png` | Setelah `DELETE ?id=` berhasil (200), pencarian NIM tidak menemukan data lagi |
| 8 | `08-gagal.png` | Kasus gagal: `POST` dengan NIM yang sudah terdaftar, Logcat `409 Conflict` |

### Setup koneksi
![Setup koneksi](screenshots/01-setup-koneksi.png)

### Daftar (GET)
![Daftar mahasiswa](screenshots/02-get-list.png)

### Cari (GET ?search=)
![Cari NIM](screenshots/03-get-search.png)

### Tambah (POST)
![Form tambah](screenshots/04-post-form.png)
![Hasil tambah](screenshots/05-post-201.png)

### Ubah (PUT)
![Form edit](screenshots/06a-put-form.png)
![Hasil ubah](screenshots/06-put-200.png)

### Hapus (DELETE)
![Konfirmasi hapus](screenshots/07a-delete-konfirmasi.png)
![Hasil hapus](screenshots/07-delete-200.png)

### Kasus gagal (409)
![Kasus gagal 409](screenshots/08-gagal.png)

**Penjelasan kasus gagal (08):** `POST` ditolak server dengan kode 409 Conflict karena NIM 2511520015 sudah
terdaftar di database (kolom `nim` bersifat unik), sehingga respons `{"status":false,"message":"nim sudah terdaftar"}`
dibaca dari `errorBody` dan ditampilkan sebagai Toast `Gagal (409): nim sudah terdaftar`.
