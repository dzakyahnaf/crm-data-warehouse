# 📊 CRM Sales Data Warehouse System

Project ini adalah sistem Data Warehouse berbasis web yang dirancang untuk mengelola dan menganalisis peluang penjualan B2B (Business-to-Business) bagi perusahaan perangkat keras komputer. Sistem ini mengintegrasikan dataset dari berbagai format (CSV & XML), melakukan pembersihan data (ETL), dan menyajikannya dalam dashboard analitik yang interaktif.

---

## 📁 1. File Deliverables

Project ini dikemas dengan struktur folder berikut untuk memudahkan deployment dan review:

*   **`db/`**: Berisi file `schema.sql` (DDL untuk setup database MySQL).
*   **`etl/`**: Source code Java untuk proses migrasi data (Extract, Transform, Load).
*   **`webapp/`**: Source code dashboard web berbasis Java Servlet & JSP.
*   **`dataset/`**: File dataset asli (CSV & XML) yang digunakan sebagai sumber data.
*   **`webapp/target/crm.war`**: Artifact aplikasi web siap deploy ke Apache Tomcat.

---

## 🚀 2. Panduan Demo Project (Step-by-Step)

Ikuti langkah-langkah berikut untuk menunjukkan alur pengerjaan dan hasil akhir sistem:

### **Langkah 1: Inisialisasi Database**
1.  Buka MySQL (via XAMPP atau MySQL Installer).
2.  Impor file `db/schema.sql` untuk membuat database `crm_warehouse` dan struktur tabelnya.
3.  *Output:* Database siap namun tabel masih kosong, menunjukkan sistem siap menerima data.

### **Langkah 2: Eksekusi Proses ETL (The "Magic" Part)**
1.  Buka terminal/command prompt di folder `etl/`.
2.  Jalankan perintah:
    ```bash
    mvn compile exec:java "-Dexec.mainClass=etl.Main"
    ```
3.  *Output:* Terminal akan menampilkan log proses ekstraksi dari XML/CSV, pembersihan data (Transformasi), dan loading ke MySQL.

### **Langkah 3: Verifikasi Data Terintegrasi**
1.  Cek database MySQL Anda.
2.  Jalankan query `SELECT COUNT(*) FROM sales_pipeline;` untuk memastikan ribuan data telah masuk.
3.  *Output:* Data mentah yang tadinya terpisah-pisah sekarang sudah terpusat dalam satu gudang data (Data Warehouse).

### **Langkah 4: Eksplorasi Dashboard Analitik (Final Result)**
1.  Pastikan Apache Tomcat berjalan dan file `crm.war` sudah ada di folder `webapps`.
2.  Akses di browser: `http://localhost:8080/crm/`.
3.  *Output:* Dashboard premium dengan laporan real-time:
    *   **Win Rate per Agent**: Analisis performa sales.
    *   **Revenue per Product**: Identifikasi produk paling menguntungkan.
    *   **Revenue by Sector**: Distribusi pendapatan berdasarkan industri klien.

---

## 💡 3. Key Features (Nilai Jual Project)

*   **Multi-Format Integration**: Kemampuan membaca data dari XML dan CSV secara bersamaan dan menggabungkannya ke dalam satu skema database relasional.
*   **Automated Data Cleaning**: Mengatasi data yang tidak konsisten (contoh: format nama sektor industri yang berbeda-beda) melalui logika transformasi di Java.
*   **Premium Analytics UI**: Dashboard web yang responsif dengan desain modern (Inter Font, Clean Layout) yang memudahkan pengambilan keputusan bisnis.
*   **Tomcat 9 Compatible**: Menggunakan `javax.servlet` API untuk memastikan kompatibilitas penuh dengan lingkungan server Tomcat 9.

---

## 🛠️ Requirements
*   **Java**: JDK 11 atau 17
*   **Maven**: 3.8+
*   **Database**: MySQL 8.0+
*   **Web Server**: Apache Tomcat 9.0

---
*Created for: CRM Data Warehouse Assessment · Maven Analytics Dataset*
