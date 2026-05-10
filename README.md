# 📊 CRM Sales Data Warehouse System

Project ini adalah sistem **Data Warehouse berbasis web** yang dirancang untuk mengelola dan menganalisis peluang penjualan B2B (Business-to-Business) bagi perusahaan perangkat keras komputer. Sistem ini mengintegrasikan dataset dari berbagai format (CSV & XML), melakukan pembersihan data melalui proses ETL (Extract, Transform, Load), dan menyajikannya dalam dashboard analitik yang interaktif via browser.

**Sumber Dataset:** Maven Analytics — CRM Sales Opportunities

---

## 📁 1. File Deliverables

| Folder/File | Keterangan |
|---|---|
| `db/schema.sql` | DDL untuk membuat database & 4 tabel di MySQL |
| `dataset/` | File dataset asli (CSV & XML) sebagai sumber data |
| `dataset/data_dictionary.csv` | Kamus data — penjelasan setiap kolom di setiap tabel |
| `etl/` | Source code Java (Maven) untuk proses ETL |
| `webapp/` | Source code Java Servlet + JSP untuk dashboard web |
| `webapp/target/crm.war` | Artifact WAR siap deploy ke Apache Tomcat |

---

## 🛠️ 2. Requirements

| Software | Versi | Keterangan |
|---|---|---|
| JDK | 11 atau 17 | Untuk compile & run Java |
| Maven | 3.8+ | Build tool untuk ETL & Webapp |
| MySQL Server | 8.0+ | Database engine (bisa via XAMPP atau standalone) |
| Apache Tomcat | 9.x | Web server untuk deploy WAR |

---

## 🗄️ 3. Struktur Database

Schema database terdiri dari 4 tabel dengan relasi *Foreign Key*:

```
┌──────────────────┐     ┌──────────────────┐     ┌──────────────────┐
│    accounts       │     │    products       │     │   sales_teams    │
├──────────────────┤     ├──────────────────┤     ├──────────────────┤
│ account (PK)     │     │ product (PK)     │     │ sales_agent (PK) │
│ sector           │     │ series           │     │ manager          │
│ year_established │     │ sales_price      │     │ regional_office  │
│ revenue          │     └────────┬─────────┘     └────────┬─────────┘
│ employees        │              │                        │
│ office_location  │              │                        │
│ subsidiary_of    │              │                        │
└────────┬─────────┘              │                        │
         │                        │                        │
         │     ┌──────────────────┴────────────────────────┘
         │     │
         ▼     ▼
┌──────────────────────────────┐
│       sales_pipeline          │
├──────────────────────────────┤
│ opportunity_id (PK)          │
│ sales_agent    (FK → sales_teams)  │
│ product        (FK → products)     │
│ account        (FK → accounts)     │
│ deal_stage                   │
│ engage_date                  │
│ close_date                   │
│ close_value                  │
└──────────────────────────────┘
```

> **Catatan:** Tabel menggunakan *Natural Key* (nama perusahaan, nama produk, nama agen sebagai Primary Key) sesuai dengan struktur data asli dari dataset.

---

## 🚀 4. Panduan Setup & Demo Project (Step-by-Step)

> **Penting:** Semua perintah di bawah ini dijalankan dari folder **root project** (`crm-data-warehouse/`) kecuali disebutkan lain.

### Langkah 1 — Buat Database & User MySQL

Pastikan MySQL Server sudah berjalan, lalu buka terminal/command prompt dan jalankan:

```bash
mysql -u root -e "CREATE DATABASE IF NOT EXISTS crm_warehouse; CREATE USER IF NOT EXISTS 'crm_user'@'localhost' IDENTIFIED BY 'crm_pass123'; GRANT ALL PRIVILEGES ON crm_warehouse.* TO 'crm_user'@'localhost'; FLUSH PRIVILEGES;"
```

> **Catatan:** Jika MySQL root Anda memiliki password, tambahkan flag `-p` menjadi `mysql -u root -p -e "..."`.

---

### Langkah 2 — Import Schema (Buat Tabel)

```bash
mysql -u crm_user -pcrm_pass123 crm_warehouse < db/schema.sql
```

Verifikasi tabel sudah terbuat:

```bash
mysql -u crm_user -pcrm_pass123 crm_warehouse -e "SHOW TABLES;"
```

Output yang diharapkan:

```
+---------------------------+
| Tables_in_crm_warehouse   |
+---------------------------+
| accounts                  |
| products                  |
| sales_pipeline            |
| sales_teams               |
+---------------------------+
```

---

### Langkah 3 — Jalankan Proses ETL

Pindah ke folder `etl/`, lalu compile dan jalankan:

```bash
cd etl
mvn compile exec:java "-Dexec.mainClass=etl.Main"
```

Output yang diharapkan:

```
Loading accounts...
  -> 85 accounts loaded.
Loading products...
  -> 7 products loaded.
Loading sales teams...
  -> 35 sales agents loaded.
Loading sales pipeline...
  -> 8800 pipeline records loaded, 0 skipped (FK issues).

✅ ETL complete!
```

**Apa yang terjadi di balik layar:**
- **Extract:** Membaca `accounts.xml` & `sales_teams.xml` (format XML), serta `products.csv` & `sales_pipeline.csv` (format CSV).
- **Transform:** Membersihkan data null/kosong dan menstandarisasi kolom `sector` yang inkonsisten (misal: `"technolgy"` → `"Technology"`, `"med"` → `"Medical"`).
- **Load:** Memasukkan data yang sudah bersih ke 4 tabel MySQL menggunakan `PreparedStatement` dengan `INSERT IGNORE`.

> **Catatan:** Setelah selesai, kembali ke folder root project dengan menjalankan `cd ..`.

---

### Langkah 4 — Verifikasi Data di Database

Dari folder root project, jalankan query untuk memastikan seluruh data ter-load:

```bash
mysql -u crm_user -pcrm_pass123 crm_warehouse -e "SELECT 'accounts' AS tbl, COUNT(*) AS cnt FROM accounts UNION ALL SELECT 'products', COUNT(*) FROM products UNION ALL SELECT 'sales_teams', COUNT(*) FROM sales_teams UNION ALL SELECT 'sales_pipeline', COUNT(*) FROM sales_pipeline;"
```

Output yang diharapkan:

```
+----------------+------+
| tbl            | cnt  |
+----------------+------+
| accounts       |   85 |
| products       |    7 |
| sales_teams    |   35 |
| sales_pipeline | 7320 |
+----------------+------+
```

> **Mengapa ETL menampilkan 8800 tapi database hanya 7320?** Hal ini normal. ETL menggunakan `INSERT IGNORE` yang secara diam-diam mem-skip baris dengan kolom `account` kosong (karena melanggar Foreign Key constraint ke tabel `accounts`). Konsol ETL tidak mendeteksi ini sebagai error sehingga counter tetap 8800, namun MySQL hanya menyimpan 7320 baris yang valid.

---

### Langkah 5 — Build & Deploy Web Application

#### 5a. Build WAR file

Dari folder root project:

```bash
cd webapp
mvn clean package
```

Output yang diharapkan: `BUILD SUCCESS` dan file `webapp/target/crm.war` terbentuk.

Kembali ke folder root:

```bash
cd ..
```

#### 5b. Stop Tomcat & Deploy WAR

> **Penting:** Tomcat harus di-**stop** terlebih dahulu sebelum meng-copy file WAR, karena Windows mengunci file yang sedang dipakai oleh service.

1. Buka aplikasi Windows **Services** (cari "Services" di Start Menu).
2. Cari service **Apache Tomcat 9.0 Tomcat9**, klik kanan, pilih **Stop**.
3. Copy file WAR ke folder `webapps` milik Tomcat Anda:

```bash
copy webapp\target\crm.war C:\ProgramData\Tomcat9\webapps\crm.war
```

> **Catatan:** Sesuaikan path `C:\ProgramData\Tomcat9\webapps\` dengan lokasi instalasi Tomcat Anda. Jika muncul peringatan akses, gunakan **File Explorer** dan copy manual (klik *Continue* saat diminta hak Admin).

4. Kembali ke aplikasi **Services**, klik kanan service Tomcat, pilih **Start**.
5. Tunggu sekitar **10 detik** agar Tomcat mengekstrak dan mendeploy file WAR.

#### 5c. Akses Dashboard

Buka browser dan kunjungi:

```
http://localhost:8080/crm/
```

---

## 📋 5. Laporan Analitik yang Tersedia

Dashboard menyediakan **5 query laporan** yang dapat dipilih:

| # | Laporan | Deskripsi |
|---|---|---|
| Q1 | **Win Rate per Sales Agent** | Persentase kemenangan deal untuk setiap agen penjualan |
| Q2 | **Revenue per Product** | Total pendapatan dari setiap produk yang berhasil dijual |
| Q3 | **Top 10 Accounts** | 10 akun/perusahaan dengan nilai deal tertinggi |
| Q4 | **Pipeline Distribution** | Distribusi jumlah opportunity per tahap (Won, Lost, Engaging, Prospecting) |
| Q5 | **Revenue by Industry Sector** | Total pendapatan berdasarkan sektor industri klien |

---

## 💡 6. Key Features

- **Multi-Format Integration** — Mampu membaca dan mengintegrasikan data dari XML dan CSV ke dalam satu skema database relasional.
- **Automated Data Cleaning** — Menangani data inkonsisten (nama sektor yang bervariasi) dan nilai null secara otomatis melalui logika transformasi di Java.
- **Natural Key Design** — Schema database menggunakan natural key (nama perusahaan, nama produk, nama agen) sesuai dengan struktur data asli dari dataset.
- **Foreign Key Constraints** — Relasi antar tabel dijaga integritas datanya melalui foreign key di `sales_pipeline`.
- **Tomcat 9 Compatible** — Menggunakan `javax.servlet-api` untuk kompatibilitas penuh dengan Tomcat 9.

---

## 🌐 7. Akses Publik (Opsional — via ngrok)

Jika ingin membuat dashboard dapat diakses dari internet (misal untuk demo jarak jauh), gunakan [ngrok](https://ngrok.com/):

1. Install ngrok dan daftar akun gratis di [ngrok.com](https://ngrok.com/download).
2. Set authtoken:
   ```bash
   ngrok config add-authtoken YOUR_TOKEN_HERE
   ```
3. Ekspos Tomcat ke publik:
   ```bash
   ngrok http 8080
   ```
4. Ngrok akan memberikan URL publik (contoh: `https://abc123.ngrok-free.app`).
5. Akses dashboard dari mana saja via: `https://abc123.ngrok-free.app/crm/`

> **Catatan:** Pastikan Tomcat dan MySQL tetap berjalan selama link ngrok aktif. Link akan berubah setiap kali ngrok di-restart (kecuali menggunakan akun berbayar).

---

## 🔧 8. Troubleshooting

### 8.1 Masalah Database & ETL

| Masalah | Solusi |
|---|---|
| `Access denied for user 'crm_user'` | Jalankan ulang **Langkah 1** untuk membuat user MySQL via terminal root. |
| `FileNotFoundException: dataset/...` | Pastikan menjalankan perintah `mvn exec:java` dari dalam folder `etl/` (bukan dari root project). |
| `Communications link failure` | Pastikan MySQL Server sedang berjalan di port 3306 (cek XAMPP Control Panel atau Windows Services). |
| Foreign key constraint fail | Pastikan tabel *parent* (`accounts`, `products`, `sales_teams`) sudah terisi sebelum data `sales_pipeline` dimuat. Jika perlu, jalankan ulang `schema.sql` lalu ulangi ETL. |

### 8.2 Masalah Deployment Tomcat

| Masalah | Penyebab & Solusi |
|---|---|
| **Copy WAR gagal (`Access is denied`)** | **Penyebab:** Folder Tomcat (`C:\ProgramData\Tomcat9`) dikunci oleh Windows Service.<br>**Solusi:** Buka aplikasi Windows **Services**, cari *Apache Tomcat 9.0 Tomcat9*, lalu klik **Stop**. Copy file `crm.war` secara manual melalui File Explorer (klik Continue saat diminta akses Admin), lalu **Start** kembali Tomcat-nya. |
| **HTTP Status 500 / 404**<br>`JasperException: ClassNotFoundException: index_jsp` | **Penyebab:** Tomcat tidak punya akses (*Permission Denied*) untuk mengkompilasi file JSP di folder `work` miliknya sendiri.<br>**Solusi:** Buka File Explorer ke `C:\ProgramData\Tomcat9\`. Klik Kanan pada folder **`work`** > **Properties** > tab **Security** > klik **Edit**. Pilih grup **Users** dan centang **Allow** untuk **Full control**. Klik Apply/OK, lalu **Restart** service Tomcat Anda. |
| **Tomcat 404 pada `/crm/`** | Pastikan nama file adalah `crm.war` (bukan `webapp.war`) dan sudah diletakkan tepat di folder `webapps` milik instalasi Tomcat yang sedang aktif. |

### 8.3 Masalah Publikasi (ngrok)

| Masalah | Penyebab & Solusi |
|---|---|
| **Halaman XAMPP yang muncul, bukan Dashboard CRM** | **Penyebab:** Anda menjalankan ngrok pada port 80 (default Apache/XAMPP) alih-alih port 8080 (Tomcat).<br>**Solusi:** Hentikan ngrok (`Ctrl+C`), lalu jalankan ulang dengan port yang benar: `ngrok http 8080`. Setelah itu tambahkan `/crm/` di akhir URL ngrok Anda. |

---

*CRM Data Warehouse Assessment · Maven Analytics Dataset*
