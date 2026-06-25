# Event Ticketing API - Tugas 2 PBO
Hai! Selamat datang di program sederhana kami.

---

## Pembuatan API Pemesanan Tiket Event Sederhana Berbasis Java
<div align="justify">Proyek ini merupakan API Pemesanan Tiket Event (Concert, Seminar, dan Sport Match) Sederhana Berbasis Java yang kami buat dengan tujuan untuk menguasai dasar-dasar pemrograman berorientasi objek, meningkatkan keterampilan pemrograman dengan Java, melatih kerja sama tim, serta memenuhi syarat Tugas 2 pada Mata Kuliah Pemrograman Berorientasi Objek. API digunakan untuk melakukan manipulasi data pada tiap entitas dari database dan mengatur GET, POST, PUT. Response yang diberikan oleh server API menggunakan format JSON serta data disimpan pada Database SQLite. Untuk pengujian aplikasi dilakukan pada aplikasi Postman atau curl.</div>

---

## Identitas Kontributor
**Mata Kuliah** : Pemrograman Berbasis Obyek E
- Ngakan Ketut Kutha Giri Prasetia      ( 2505551088 )
- I Putu Wikanandha Raissa Prayoga      ( 2505551151 )
- Made Prananda Angga Yoga              ( 2505551153 )
- Kafka Wirayudha Buana Parluxtond      ( 2505551155 )
- I Gusti Nyoman Gede Putra Pengumpian  ( 2505551156 )

---

## Struktur Program
Program ini memiliki beberapa package yang digunakan untuk memisahkan class, diantaranya
- **model**      : Berisi class entitas utama, seperti `User`, `Venue`, `Event` (abstract, dengan subclass `Concert`, `Seminar`, `SportMatch`), `Ticket`, dan interface `Refundable`.
- **server**     : Berisi konfigurasi HTTP server (`Server`, `Request`, `Response`, `RouteHandler`) beserta routing sederhana dengan path parameter.
- **database**   : Mengelola koneksi dan inisialisasi tabel database SQLite (`DatabaseManager`).
- **repository** : Menjalankan query database seperti SELECT, INSERT, dan UPDATE untuk setiap entitas.
- **handler**    : Menangani request dari client, memanggil service, dan mengirim response ke client.
- **service**    : Berisi logika bisnis utama dan validasi data, seperti perhitungan harga tiket, kapasitas, dan refund.
- **exception**  : Menyimpan custom exception untuk penanganan error (`ResourceNotFoundException`, `EventNotFoundException`, `TicketSoldOutException`, `RefundNotAllowedException`).

---

## Panduan Program
### 1. Persiapan
Sebelum menjalankan program, pastikan komputer telah menginstal:
- Java JDK versi 11 atau lebih tinggi
- SQLite (database dibuat otomatis saat program pertama kali dijalankan)
- IDE seperti IntelliJ IDEA atau VS Code, atau dapat juga di-run pada terminal
- Postman atau curl (untuk pengujian API)

### 2. Cara Menjalankan Program
#### 2.1 Inisialisasi Database
- Database **tidak perlu disiapkan secara manual**. Saat program dijalankan, `DatabaseManager.initialize()` akan otomatis membuat file `database.db` di root project beserta seluruh tabel yang dibutuhkan (`users`, `venues`, `events`, `capacities`, `tickets`) jika belum ada.

#### 2.2 Menjalankan Program

  - Menggunakan VS Code
    - Buka folder project melalui menu File → Open Folder
    - Buka Terminal bawaan VS Code (Terminal → New Terminal)
    - Lanjutkan dengan langkah "Menggunakan terminal" di bawah ini

  - Menggunakan terminal
    - Arahkan terminal pada folder `src/` di dalam project, lalu jalankan program dengan menggunakan perintah berikut:
    - Perintah kompilasi program (Linux/Mac) \
    ```javac -cp ".:../lib/*" App.java server/*.java database/*.java handler/*.java service/*.java repository/*.java model/*.java exception/*.java```

    - Perintah kompilasi program (Windows) \
    ```javac -cp ".;../lib/*" App.java server/*.java database/*.java handler/*.java service/*.java repository/*.java model/*.java exception/*.java```

    - Perintah menjalankan program (Linux/Mac) \
    ```java -cp ".:../lib/*" App```

    - Perintah menjalankan program (Windows) \
    ```java -cp ".;../lib/*" App```

    ![Screenshot run di terminal](https://github.com/user-attachments/assets/bf0c0b5b-eb4a-4bdf-a8b0-65e1c15f8e66) 

  - Port juga dapat diubah melalui argument, contoh: `java -cp ".;../lib/*" App 3000`

- Jika berhasil, server akan berjalan di http://localhost:8080

### 3. Pengujian API
- Postman atau curl digunakan untuk mengakses dan menguji endpoint API
- Seluruh endpoint pada API ini **tidak memerlukan autentikasi API Key** — bisa langsung diakses tanpa header tambahan
- Semua endpoint diawali dengan prefix `/api`
- Untuk request `POST`/`PUT` yang mengirim body, gunakan header `Content-Type: application/json`

  ![Contoh request di Postman](https://github.com/user-attachments/assets/6d6f9870-04fd-4e88-bd2d-2aa15ee5bd56)

---

## Dokumentasi Endpoint

### GET

Mendapatkan record seluruh User
- Method : `GET`
- Endpoint : `/api/users`
- Query param opsional : `role` (`buyer` / `organizer`)

![user - get all users](https://github.com/user-attachments/assets/6810f766-d20f-413f-8afe-e93daed23b7d)

Mendapatkan record User berdasarkan ID
- Method : `GET`
- Endpoint : `/api/users/{id}`

![user - get user by id](https://github.com/user-attachments/assets/2ca12dfe-f454-46d9-b689-601fb26f28bd)

Mendapatkan record seluruh Venue
- Method : `GET`
- Endpoint : `/api/venues`

![venue - get all venues](https://github.com/user-attachments/assets/5bd215b4-3a7a-415d-bda4-e2069794e4d4)

Mendapatkan record Venue berdasarkan ID (beserta daftar event yang terjadwal di venue tersebut)
- Method : `GET`
- Endpoint : `/api/venues/{id}`

![venue - get venue by id](https://github.com/user-attachments/assets/9237e3c1-46af-4f15-b275-c9b37abd26c7)

Mendapatkan record seluruh Event
- Method : `GET`
- Endpoint : `/api/events`
- Query param opsional : `type` (`concert` / `seminar` / `sport_match`), `dateFrom`

![event - get all events](https://github.com/user-attachments/assets/c630a10f-5e1a-4d6e-9f0e-0040ed836df1)

Mendapatkan record Event berdasarkan ID (beserta detail venue, organizer, daftar harga tiket per kategori, dan sisa kapasitas)
- Method : `GET`
- Endpoint : `/api/events/{id}`

![event - get event by id](https://github.com/user-attachments/assets/bbd7835f-7789-46d1-8522-3529b8b1bceb)

Mendapatkan ringkasan harga tiket seluruh Event
- Method : `GET`
- Endpoint : `/api/events/price-summary`
- ⚠️ **Catatan hasil validasi**: endpoint ini saat ini mengembalikan error *"Event dengan id 'price-summary' tidak ditemukan"* karena route `/api/events/{id}` didaftarkan lebih dulu daripada `/api/events/price-summary` di `App.java`, sehingga `price-summary` tertangkap sebagai path parameter `{id}`. Perlu dibalik urutan pendaftaran route-nya agar endpoint ini bisa diakses.

Mendapatkan record seluruh Ticket
- Method : `GET`
- Endpoint : `/api/tickets`
- Query param opsional : `eventId`, `userId`, `status`

![ticket - get all tickets](https://github.com/user-attachments/assets/54017493-d5c8-4c40-a421-8bafbee061b0)

Mendapatkan record Ticket berdasarkan ID
- Method : `GET`
- Endpoint : `/api/tickets/{id}`

![ticket - get ticket by id](https://github.com/user-attachments/assets/f8500d9d-1a07-4200-a8f3-c2b7ea03fbe5)

### POST

Menambahkan data baru pada User
- Method : `POST`
- Endpoint : `/api/users`
- Body (JSON) :
  ```json
  {
  "name": "Budi Santoso",
  "email": "budi.santoso2026@email.com",
  "phone": "081234567890",
  "role": "organizer"
  }
  ```
  *Field `role` opsional, default `"buyer"` jika tidak diisi. Nilai yang diizinkan hanya `"buyer"` atau `"organizer"`.*

![user - add user](https://github.com/user-attachments/assets/d55e86f3-fea8-4432-8e1b-430c97ab37d5)

Menambahkan data baru pada Venue
- Method : `POST`
- Endpoint : `/api/venues`
- Body (JSON) :
  ```json
  {
    "name": "GWK Cultural Park",
    "address": "Jl. Raya Uluwatu, Bali",
    "maxCapacity": 1000
  }
  ```

![venue - add venue](https://github.com/user-attachments/assets/70bbc7d8-b129-42fb-a1b2-9ef22f2bf621)

Menambahkan data baru pada Event
- Method : `POST`
- Endpoint : `/api/events`
- Body (JSON) :
  ```json
  {
    "type": "concert",
    "name": "Konser Akbar 2026",
    "venueId": "{{venueId}}",
    "organizerId": "{{userOrgId}}",
    "date": "2026-12-31",
    "basePrice": 100000,
    "capacity": {
      "regular": 500,
      "vip": 100
    }
  }
  ```
  *Field `type` harus `"concert"`, `"seminar"`, atau `"sport_match"`. `organizerId` harus mengarah ke User dengan role `"organizer"`. Total `capacity` tidak boleh melebihi `maxCapacity` venue, dan tidak boleh ada event lain di venue yang sama pada tanggal yang sama.*

![event - add event](https://github.com/user-attachments/assets/391b1dbb-a176-4b30-9a06-2052a149817d)

Membeli (menambahkan) Ticket baru
- Method : `POST`
- Endpoint : `/api/tickets`
- Body (JSON) :
  ```json
  {
    "eventId": "{{eventId}}",
    "userId": "{{userBuyerId}}",
    "category": "regular",
    "quantity": 2
  }
  ```
  *Harga tiket dihitung otomatis berdasarkan `basePrice` event dan kategori yang dipilih. Permintaan akan ditolak apabila kapasitas kategori tersebut sudah habis.*

![ticket - buy ticket](https://github.com/user-attachments/assets/80e759f9-ac71-40e9-80c1-e8da63d192ce)

### PUT

Mengubah data User yang sudah ada berdasarkan ID
- Method : `PUT`
- Endpoint : `/api/users/{id}`
- Body (JSON) : salah satu atau lebih dari `name`, `email`, `phone`, `role`

![user - update user](https://github.com/user-attachments/assets/e16e6fb5-875c-4852-bb14-28ba17dd4f3d)

Mengubah data Venue yang sudah ada berdasarkan ID
- Method : `PUT`
- Endpoint : `/api/venues/{id}`

![venue - update venue](https://github.com/user-attachments/assets/c5676abc-cd9e-4c21-8805-343c4cdf3fdf)

Mengubah data Event yang sudah ada berdasarkan ID
- Method : `PUT`
- Endpoint : `/api/events/{id}`
- Body (JSON) : salah satu atau lebih dari `name`, `date`, `basePrice`
- *Jika `date` diubah, sistem akan memvalidasi ulang agar tidak terjadi bentrok jadwal pada venue yang sama.*

![event - update event](https://github.com/user-attachments/assets/8233cec3-0d87-4c32-8466-5060a3f837f3)

Melakukan refund pada Ticket berdasarkan ID
- Method : `PUT`
- Endpoint : `/api/tickets/{id}/refund`
- *Persentase refund ditentukan oleh tipe event dan jumlah hari sebelum tanggal event:*
  - **Concert** : 100% jika > 14 hari, 50% jika 7–14 hari, 0% jika < 7 hari
  - **Seminar** : 100% jika > 1 hari, 0% jika ≤ 1 hari
  - **Sport Match** : tidak mendukung refund (`RefundNotAllowedException`)

![ticket - refund ticket](https://github.com/user-attachments/assets/10c9097d-119e-47c9-aa5f-76329778bfd0)

---

### ERROR TESTING

Route Tidak Ditemukan
- Method : `GET`
- Endpoint : `/api/eventss`
- Response : `404 Not Found` — *"Route tidak ditemukan: /api/eventss"*

![error - route not found](https://github.com/user-attachments/assets/b85f7ae9-b36b-4271-bc9d-94c8418fd235)

Method Tidak Diizinkan
- Method : `DELETE`
- Endpoint : `/api/events`
- Response : `405 Method Not Allowed` — *"Method DELETE tidak diizinkan untuk /api/events"*

![error - method not allowed](https://github.com/user-attachments/assets/7bcd8822-eca2-43ce-9a11-6180c4c976ae)

Resource Tidak Ditemukan
- Method : `GET`
- Endpoint : `/api/events/EVT-999`
- Response : `404 Not Found` — *"Event dengan id 'EVT-999' tidak ditemukan."*

![error - resource not found](https://github.com/user-attachments/assets/5e5384bb-4e9a-410a-9d11-a81cdd4b5eb9)

Request Body Tidak Valid
- Method : `POST`
- Endpoint : `/api/tickets`
- Body : `{}`
- Response : `400 Bad Request` — *"Request body harus berformat JSON dan tidak boleh kosong."*

![error - invalid body](https://github.com/user-attachments/assets/177bcdbe-c3c5-4c70-9d52-8c6ceb2e8d4b)

Tiket Sudah Habis (Sold Out)
- Method : `POST`
- Endpoint : `/api/tickets`
- Body : `quantity` melebihi sisa kapasitas kategori tiket
- Response : `400 Bad Request` — *"Kapasitas untuk kategori ini sudah habis."*

![error - sold out](https://github.com/user-attachments/assets/9834e787-988d-4cc1-91c7-37c1780cff14)