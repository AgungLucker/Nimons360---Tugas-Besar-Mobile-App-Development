# Nimons360 - Family Tracking App

## Deskripsi Aplikasi
Nimons360 adalah aplikasi android untuk pelacakan lokasi via map secara real-time berbasis  
yang dirancang untuk menjaga konektivitas antar anggota keluarga atau kelompok.
Aplikasi ini memungkinkan pengguna untuk bergabung pada "family", yaitu group pengguna pada aplikasi, atau membuat nya
kemudian pengguna dapat memantau posisi satu sama lain melalui fitur maps pada aplikasi, serta juga dapat
melihat informasi status baterai, kondisi pengisian daya,
serta status koneksi internet dari pengguna lain dari "family" terkait.

## Requirements dan Library yang Digunakan
### Requirements
- Android Device / Emulator dengan minimal **Android 11 (API Level 30)**.
- Izin akses lokasi untuk fitur maps
- Koneksi internet aktif.

### Library yang Digunakan
- **Jetpack Compose**: Untuk pembuatan UI modern dan reaktif (Hybrid dengan XML).
- **OSMDroid (6.1.20)**: Untuk menampilkan peta interaktif dan marker lokasi.
- **Retrofit & Gson**: Untuk menangani komunikasi REST API dan parsing data JSON.
- **Room Persistence (2.8.4)**: Untuk penyimpanan data lokal (cache data keluarga).
- **OkHttp WebSockets**: Untuk komunikasi dua arah secara real-time.
- **Glide (4.16.0)**: Untuk pengolahan dan pemuatan gambar.
- **Security-Crypto**: Untuk enkripsi penyimpanan token akses.

## Cara Instalasi
1. Clone repositori ini dan cd ke direktori proyek:
   ```bash
   git clone https://github.com/Labpro-22/ms1-k01-jmo.git
   ```
2. Buka proyek menggunakan **Android Studio**
3. Pastikan koneksi internet tersedia untuk mengunduh dependensi Gradle.
4. Lakukan **Sync Project with Gradle Files**.
5. Jalankan aplikasi pada remote device atau emulator dengan menekan tombol **Run**.

## Screenshot Aplikasi

| Halaman Login | Network Disconnected                                        |             Halaman Home              |         Halaman Map         |
| :---: |-------------------------------------------------------------|:-------------------------------------:|:---------------------------:|
| ![Login](screenshots/login.png) | ![NetworkDisconnected](screenshots/networkdisconnected.png) | ![Home](screenshots/home.png)) | ![Map](screenshots/map.png) |

|            Halaman Family             |           Halaman Profil            |                 Edit Profil                 |
|:-------------------------------------:|:-----------------------------------:|:-------------------------------------------:|
| ![Families](screenshots/families.png) | ![Profile](screenshots/profile.png) | ![EditProfile](screenshots/editprofile.png) |

|                 Create Family                 |                Join Family                |                 Family Detail                 |
|:---------------------------------------------:|:-----------------------------------------:|:---------------------------------------------:|
| ![CreateFamily](screenshots/createfamily.png) | ![JoinFamily](screenshots/joinfamily.png) | ![FamilyDetail](screenshots/familydetail.png) |

## Anggota dan Pembagian Tugas

| Nama                      | NIM      | Pembagian Tugas                                    | Persiapan & Pengerjaan |
|:--------------------------|:---------|:---------------------------------------------------|:-----------------------|
| Muhammad Aufa Farabi      | 13523023 | Profile, Network Sensing, OpenAPI, Internet Status | X Jam                  |
| Julius Arthur             | 13523030 | Families, Map, Mark Favourite Location             | X Jam                  |
| Ferdinand Gabe Tua Sinaga | 13523051 | Auth, Header & Navbar, Home, Livestream            | X Jam                  |


