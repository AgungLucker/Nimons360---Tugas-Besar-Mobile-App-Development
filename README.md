# Nimons360 - Family Tracking App

## Deskripsi Aplikasi
Nimons360 adalah aplikasi android untuk pelacakan lokasi via map secara real-time berbasis  
yang dirancang untuk menjaga konektivitas antar anggota keluarga atau kelompok.
Aplikasi ini memungkinkan pengguna untuk bergabung pada "family", yaitu group pengguna pada aplikasi, atau membuat nya
kemudian pengguna dapat memantau posisi satu sama lain melalui fitur maps pada aplikasi, serta juga dapat
melihat informasi status baterai, kondisi pengisian daya,
serta status koneksi internet dari pengguna lain dari "family" terkait. Selain itu, pengguna dapat melakukan 
livestream yang dapat dilihat oleh pengguna dalam family sama melalui maps.

## Requirements dan Library yang Digunakan
### Requirements
- Android Device / Emulator dengan minimal **Android 11 (API Level 30)**.
- Izin akses lokasi untuk fitur maps
- Koneksi internet aktif.

### Library yang Digunakan
- **Jetpack Compose (BOM 2024.10.00)**: Untuk pembuatan UI modern dan reaktif selain dari XML
- **OSMDroid (6.1.20)**: Untuk menampilkan map interaktif dan location mark.
- **Retrofit & Gson**: Untuk menangani komunikasi REST API dan parsing data JSON.
- **Room Persistence (2.8.4)**: Untuk penyimpanan data lokal (cache data family).
- **OkHttp WebSockets**: Untuk komunikasi dua arah secara real-time.
- **VideoSDK (0.1.34)**: Untuk fitur live streaming video antar anggota family.
- **Media3 ExoPlayer (1.3.1)**: Untuk pemutaran konten multimedia dan streaming HLS.
- **Socket.io Client (2.1.0)**: Untuk komunikasi real-time tambahan berbasis event.
- **Glide (4.16.0)**: Untuk pengolahan dan pemuatan gambar.
- **Security-Crypto (1.1.0-alpha06)**: Untuk enkripsi penyimpanan token akses.
- **Android Networking (1.0.2)**: Untuk manajemen HTTP request tambahan.

Backend dari livestream berada pada repo ini: https://github.com/Ferdinand18780/Simple_Server_WS_With_VideoSDK.git
## Cara Instalasi
1. Clone repositori ini dan cd ke direktori proyek:
   ```bash
   git clone https://github.com/Labpro-22/ms1-k01-jmo.git
   ```
2. Buka proyek menggunakan **Android Studio**
3. Pastikan koneksi internet tersedia untuk mendownload dependensi Gradle.
4. Lakukan **Sync Project with Gradle Files**.
5. Jalankan aplikasi pada remote device atau emulator dengan menekan tombol **Run**.

## Screenshot Aplikasi

| Halaman Login | Halaman Home | Halaman Map |
| :---: | :---: | :---: |
| ![Login](screenshots/login.png) | ![Home](screenshots/home.png) | ![Map](screenshots/map.png) |

| Network Disconnected | Halaman Family | Halaman Profil |
| :---: | :---: | :---: |
| ![NetworkDisconnected](screenshots/networkdisconnected.png) | ![Families](screenshots/families.png) | ![Profile](screenshots/profile.png) |

| Edit Profil | Create Family | Join Family |
| :---: | :---: | :---: |
| ![EditProfile](screenshots/editprofile.png) | ![CreateFamily](screenshots/createfamily.png) | ![JoinFamily](screenshots/joinfamily.png) |

| Family Detail | Livestream                                |
| :---: |-------------------------------------------|
| ![FamilyDetail](screenshots/familydetail.png) | ![Livestream](screenshots/livestream.png) |

## Anggota dan Pembagian Tugas

| Nama                      | NIM      | Pembagian Tugas                                            | Persiapan & Pengerjaan |
|:--------------------------|:---------|:-----------------------------------------------------------|:-----------------------|
| Muhammad Aufa Farabi      | 13523023 | Profile, Network Sensing, OpenAPI, Internet Status, Readme | 6 Jam                  |
| Julius Arthur             | 13523030 | Families, Map, Mark Favourite Location                     | 10 Jam                 |
| Ferdinand Gabe Tua Sinaga | 13523051 | Setup, Auth, Header & Navbar, Home, Livestream             | 12 Jam                 |
