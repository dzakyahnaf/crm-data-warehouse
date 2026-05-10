# PLAN.MD — CRM Data Warehouse Project
> B2B Sales Opportunities · MySQL + Java ETL + Web Interface

---

## 📁 Project Structure (Target)

```
crm-data-warehouse/
├── db/
│   └── schema.sql                  # DDL: CREATE TABLE statements
├── etl/
│   ├── pom.xml                     # Maven dependencies
│   └── src/main/java/etl/
│       ├── Main.java               # Entry point ETL
│       ├── extract/
│       │   ├── CsvExtractor.java
│       │   └── XmlExtractor.java
│       ├── transform/
│       │   └── DataTransformer.java
│       └── load/
│           └── DataLoader.java
├── webapp/
│   ├── pom.xml                     # Maven dependencies (Servlet, JSTL)
│   └── src/
│       ├── main/java/web/
│       │   ├── QueryServlet.java
│       │   └── ReportServlet.java
│       └── main/webapp/
│           ├── WEB-INF/web.xml
│           ├── index.jsp
│           └── report.jsp
└── dataset/                        # Letakkan file dataset disini
    ├── accounts.xml
    ├── sales_teams.xml
    ├── products.csv
    ├── sales_pipeline.csv
    └── data_dictionary.csv         # Referensi saja, tidak di-load
```

---

## ⚙️ Prerequisites & Setup

### 1. Software yang perlu diinstall

| Software | Versi | Link |
|---|---|---|
| JDK | 11 atau 17 | https://adoptium.net |
| Maven | 3.8+ | https://maven.apache.org |
| MySQL Server | 8.0+ | https://dev.mysql.com/downloads |
| MySQL Workbench | terbaru | (opsional, untuk GUI) |
| Apache Tomcat | 10.x | https://tomcat.apache.org |
| IDE | IntelliJ IDEA / Eclipse | sesuai preferensi |

### 2. Setup MySQL Database

```sql
-- Jalankan di MySQL CLI atau Workbench
CREATE DATABASE crm_warehouse;
CREATE USER 'crm_user'@'localhost' IDENTIFIED BY 'crm_pass123';
GRANT ALL PRIVILEGES ON crm_warehouse.* TO 'crm_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Konfigurasi Koneksi (simpan di `config.properties`)

```properties
db.url=jdbc:mysql://localhost:3306/crm_warehouse
db.user=crm_user
db.password=crm_pass123
db.driver=com.mysql.cj.jdbc.Driver
```

---

## 🗄️ FASE 1 — Data Warehouse Design (MySQL)

**Tujuan:** Buat schema database yang mencerminkan data dictionary.

### Tabel yang dibuat:

```sql
-- ============================================================
-- FILE: db/schema.sql
-- ============================================================

USE crm_warehouse;

-- 1. ACCOUNTS
CREATE TABLE accounts (
    account_id    VARCHAR(50)  PRIMARY KEY,
    account       VARCHAR(100) NOT NULL,
    sector        VARCHAR(50),
    year_established INT,
    revenue       DECIMAL(15,2),
    employees     INT,
    office_location VARCHAR(100),
    subsidiary_of VARCHAR(100)
);

-- 2. PRODUCTS
CREATE TABLE products (
    product_id    VARCHAR(50)  PRIMARY KEY,
    product       VARCHAR(100) NOT NULL,
    series        VARCHAR(50),
    sales_price   DECIMAL(10,2)
);

-- 3. SALES TEAMS
CREATE TABLE sales_teams (
    sales_agent_id VARCHAR(50) PRIMARY KEY,
    sales_agent    VARCHAR(100) NOT NULL,
    manager        VARCHAR(100),
    regional_office VARCHAR(50)
);

-- 4. SALES PIPELINE (OPPORTUNITIES)
CREATE TABLE sales_pipeline (
    opportunity_id  VARCHAR(50)  PRIMARY KEY,
    sales_agent     VARCHAR(100),
    product_id      VARCHAR(50),
    account_id      VARCHAR(50),
    deal_stage      VARCHAR(50),  -- prospecting, engaging, won, lost
    engage_date     DATE,
    close_date      DATE,
    close_value     DECIMAL(12,2),
    FOREIGN KEY (product_id)  REFERENCES products(product_id),
    FOREIGN KEY (account_id)  REFERENCES accounts(account_id)
);
```

> **Catatan:** Jalankan `schema.sql` terlebih dahulu sebelum ETL.

---

## ☕ FASE 2 — ETL Process (Java + Maven)

### pom.xml Dependencies

```xml
<dependencies>
  <!-- MySQL JDBC -->
  <dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
  </dependency>
  <!-- XML Parsing -->
  <dependency>
    <groupId>org.jdom</groupId>
    <artifactId>jdom2</artifactId>
    <version>2.0.6.1</version>
  </dependency>
  <!-- CSV Parsing -->
  <dependency>
    <groupId>com.opencsv</groupId>
    <artifactId>opencsv</artifactId>
    <version>5.7.1</version>
  </dependency>
</dependencies>
```

---

### EXTRACT

#### `CsvExtractor.java` — membaca products.csv & sales_pipeline.csv

```java
package etl.extract;

import com.opencsv.CSVReader;
import java.io.FileReader;
import java.util.*;

public class CsvExtractor {
    public List<String[]> extract(String filePath) throws Exception {
        List<String[]> records = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] line;
            reader.readNext(); // skip header
            while ((line = reader.readNext()) != null) {
                records.add(line);
            }
        }
        return records;
    }
}
```

#### `XmlExtractor.java` — membaca accounts.xml & sales_teams.xml

```java
package etl.extract;

import org.jdom2.*;
import org.jdom2.input.SAXBuilder;
import java.io.File;
import java.util.*;

public class XmlExtractor {
    public List<Element> extract(String filePath, String childTag) throws Exception {
        SAXBuilder builder = new SAXBuilder();
        Document doc = builder.build(new File(filePath));
        return doc.getRootElement().getChildren(childTag);
    }
}
```

---

### TRANSFORM

#### `DataTransformer.java` — cleaning & standardisasi

```java
package etl.transform;

import java.util.*;

public class DataTransformer {

    // Handle missing / null values
    public String cleanString(String value) {
        if (value == null || value.trim().isEmpty() || value.equalsIgnoreCase("null")) {
            return null;
        }
        return value.trim();
    }

    public Double cleanDouble(String value) {
        try {
            return (value == null || value.trim().isEmpty()) ? null : Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Integer cleanInt(String value) {
        try {
            return (value == null || value.trim().isEmpty()) ? null : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Standardisasi kolom SECTOR (inconsistent format)
    // contoh: "Tech", "technology", "TECHNOLOGY" → "Technology"
    private static final Map<String, String> SECTOR_MAP = new HashMap<>() {{
        put("tech", "Technology");
        put("technology", "Technology");
        put("fin", "Finance");
        put("finance", "Finance");
        put("financial services", "Finance");
        put("med", "Medical");
        put("medical", "Medical");
        put("healthcare", "Medical");
        put("retail", "Retail");
        put("entertainment", "Entertainment");
        put("marketing", "Marketing");
        put("software", "Software");
    }};

    public String standardizeSector(String raw) {
        if (raw == null) return "Unknown";
        String key = raw.trim().toLowerCase();
        return SECTOR_MAP.getOrDefault(key,
               capitalizeFirst(raw.trim())); // fallback: capitalize first letter
    }

    private String capitalizeFirst(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
```

---

### LOAD

#### `DataLoader.java` — insert ke MySQL

```java
package etl.load;

import java.sql.*;

public class DataLoader {

    private final Connection conn;

    public DataLoader(Connection conn) {
        this.conn = conn;
    }

    public void loadAccount(String id, String account, String sector,
                            Integer yearEst, Double revenue,
                            Integer employees, String location, String subsidiaryOf)
            throws SQLException {
        String sql = "INSERT IGNORE INTO accounts VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, account);
            ps.setString(3, sector);
            ps.setObject(4, yearEst);
            ps.setObject(5, revenue);
            ps.setObject(6, employees);
            ps.setString(7, location);
            ps.setString(8, subsidiaryOf);
            ps.executeUpdate();
        }
    }

    public void loadProduct(String id, String product, String series, Double price)
            throws SQLException {
        String sql = "INSERT IGNORE INTO products VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, product);
            ps.setString(3, series); ps.setObject(4, price);
            ps.executeUpdate();
        }
    }

    public void loadSalesTeam(String id, String agent, String manager, String office)
            throws SQLException {
        String sql = "INSERT IGNORE INTO sales_teams VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, agent);
            ps.setString(3, manager); ps.setString(4, office);
            ps.executeUpdate();
        }
    }

    public void loadPipeline(String oppId, String agent, String productId,
                              String accountId, String stage,
                              String engageDate, String closeDate, Double closeValue)
            throws SQLException {
        String sql = "INSERT IGNORE INTO sales_pipeline VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, oppId); ps.setString(2, agent);
            ps.setString(3, productId); ps.setString(4, accountId);
            ps.setString(5, stage);
            ps.setDate(6, engageDate != null ? Date.valueOf(engageDate) : null);
            ps.setDate(7, closeDate != null ? Date.valueOf(closeDate) : null);
            ps.setObject(8, closeValue);
            ps.executeUpdate();
        }
    }
}
```

---

### Main ETL Runner

#### `Main.java`

```java
package etl;

import etl.extract.*;
import etl.transform.DataTransformer;
import etl.load.DataLoader;
import org.jdom2.Element;
import java.sql.*;
import java.util.*;

public class Main {

    static final String DB_URL  = "jdbc:mysql://localhost:3306/crm_warehouse";
    static final String DB_USER = "crm_user";
    static final String DB_PASS = "crm_pass123";

    public static void main(String[] args) throws Exception {
        DataTransformer tf = new DataTransformer();
        CsvExtractor  csv  = new CsvExtractor();
        XmlExtractor  xml  = new XmlExtractor();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            DataLoader loader = new DataLoader(conn);

            // --- ACCOUNTS (XML) ---
            System.out.println("Loading accounts...");
            List<Element> accounts = xml.extract("dataset/accounts.xml", "account");
            for (Element e : accounts) {
                loader.loadAccount(
                    tf.cleanString(e.getChildText("account_id")),
                    tf.cleanString(e.getChildText("account")),
                    tf.standardizeSector(e.getChildText("sector")),
                    tf.cleanInt(e.getChildText("year_established")),
                    tf.cleanDouble(e.getChildText("revenue")),
                    tf.cleanInt(e.getChildText("employees")),
                    tf.cleanString(e.getChildText("office_location")),
                    tf.cleanString(e.getChildText("subsidiary_of"))
                );
            }

            // --- PRODUCTS (CSV) ---
            System.out.println("Loading products...");
            for (String[] row : csv.extract("dataset/products.csv")) {
                loader.loadProduct(
                    tf.cleanString(row[0]), tf.cleanString(row[1]),
                    tf.cleanString(row[2]), tf.cleanDouble(row[3])
                );
            }

            // --- SALES TEAMS (XML) ---
            System.out.println("Loading sales teams...");
            List<Element> teams = xml.extract("dataset/sales_teams.xml", "sales_team");
            for (Element e : teams) {
                loader.loadSalesTeam(
                    tf.cleanString(e.getChildText("sales_agent_id")),
                    tf.cleanString(e.getChildText("sales_agent")),
                    tf.cleanString(e.getChildText("manager")),
                    tf.cleanString(e.getChildText("regional_office"))
                );
            }

            // --- SALES PIPELINE (CSV) ---
            System.out.println("Loading sales pipeline...");
            for (String[] row : csv.extract("dataset/sales_pipeline.csv")) {
                loader.loadPipeline(
                    tf.cleanString(row[0]), tf.cleanString(row[1]),
                    tf.cleanString(row[2]), tf.cleanString(row[3]),
                    tf.cleanString(row[4]), tf.cleanString(row[5]),
                    tf.cleanString(row[6]), tf.cleanDouble(row[7])
                );
            }

            System.out.println("✅ ETL complete!");
        }
    }
}
```

> **Jalankan ETL:**
> ```bash
> cd etl/
> mvn compile
> mvn exec:java -Dexec.mainClass="etl.Main"
> ```

---

## 🌐 FASE 3 — Web Interface (Java Servlet + JSP)

### pom.xml (webapp)

```xml
<dependencies>
  <dependency>
    <groupId>jakarta.servlet</groupId>
    <artifactId>jakarta.servlet-api</artifactId>
    <version>5.0.0</version>
    <scope>provided</scope>
  </dependency>
  <dependency>
    <groupId>jakarta.servlet.jsp.jstl</groupId>
    <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
    <version>2.0.0</version>
  </dependency>
  <dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
  </dependency>
</dependencies>
```

---

### Query Laporan CRM (minimal 5 query)

```sql
-- Q1: Win rate per sales agent
SELECT sales_agent,
       COUNT(*) AS total_opportunities,
       SUM(CASE WHEN deal_stage = 'Won' THEN 1 ELSE 0 END) AS won,
       ROUND(SUM(CASE WHEN deal_stage = 'Won' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS win_rate_pct
FROM sales_pipeline
GROUP BY sales_agent
ORDER BY win_rate_pct DESC;

-- Q2: Revenue per produk
SELECT p.product, p.series,
       SUM(sp.close_value) AS total_revenue,
       COUNT(sp.opportunity_id) AS total_deals
FROM sales_pipeline sp
JOIN products p ON sp.product_id = p.product_id
WHERE sp.deal_stage = 'Won'
GROUP BY p.product, p.series
ORDER BY total_revenue DESC;

-- Q3: Top 10 accounts berdasarkan nilai opportunity
SELECT a.account, a.sector,
       COUNT(sp.opportunity_id) AS total_opportunities,
       SUM(sp.close_value) AS total_value
FROM sales_pipeline sp
JOIN accounts a ON sp.account_id = a.account_id
GROUP BY a.account, a.sector
ORDER BY total_value DESC
LIMIT 10;

-- Q4: Distribusi opportunity per deal stage
SELECT deal_stage,
       COUNT(*) AS total,
       ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM sales_pipeline), 2) AS pct
FROM sales_pipeline
GROUP BY deal_stage;

-- Q5: Revenue per sektor industri
SELECT a.sector,
       COUNT(sp.opportunity_id) AS deals_won,
       SUM(sp.close_value) AS total_revenue
FROM sales_pipeline sp
JOIN accounts a ON sp.account_id = a.account_id
WHERE sp.deal_stage = 'Won'
GROUP BY a.sector
ORDER BY total_revenue DESC;
```

---

### `QueryServlet.java`

```java
package web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import java.util.*;

@WebServlet("/query")
public class QueryServlet extends HttpServlet {

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/crm_warehouse";
    private static final String DB_USER = "crm_user";
    private static final String DB_PASS = "crm_pass123";

    private static final Map<String, String> QUERIES = new LinkedHashMap<>() {{
        put("q1", "SELECT sales_agent, COUNT(*) AS total, " +
                  "SUM(CASE WHEN deal_stage='Won' THEN 1 ELSE 0 END) AS won, " +
                  "ROUND(SUM(CASE WHEN deal_stage='Won' THEN 1 ELSE 0 END)*100.0/COUNT(*),2) AS win_rate " +
                  "FROM sales_pipeline GROUP BY sales_agent ORDER BY win_rate DESC");
        put("q2", "SELECT p.product, p.series, SUM(sp.close_value) AS revenue " +
                  "FROM sales_pipeline sp JOIN products p ON sp.product_id=p.product_id " +
                  "WHERE sp.deal_stage='Won' GROUP BY p.product, p.series ORDER BY revenue DESC");
        put("q3", "SELECT a.account, a.sector, COUNT(sp.opportunity_id) AS opportunities, " +
                  "SUM(sp.close_value) AS total_value FROM sales_pipeline sp " +
                  "JOIN accounts a ON sp.account_id=a.account_id " +
                  "GROUP BY a.account, a.sector ORDER BY total_value DESC LIMIT 10");
        put("q4", "SELECT deal_stage, COUNT(*) AS total FROM sales_pipeline GROUP BY deal_stage");
        put("q5", "SELECT a.sector, COUNT(sp.opportunity_id) AS deals_won, " +
                  "SUM(sp.close_value) AS revenue FROM sales_pipeline sp " +
                  "JOIN accounts a ON sp.account_id=a.account_id " +
                  "WHERE sp.deal_stage='Won' GROUP BY a.sector ORDER BY revenue DESC");
    }};

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String queryId = req.getParameter("q");
        String sql = QUERIES.getOrDefault(queryId, QUERIES.get("q1"));

        List<String> columns = new ArrayList<>();
        List<List<String>> rows = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            for (int i = 1; i <= colCount; i++) columns.add(meta.getColumnLabel(i));

            while (rs.next()) {
                List<String> row = new ArrayList<>();
                for (int i = 1; i <= colCount; i++) row.add(rs.getString(i));
                rows.add(row);
            }
        } catch (SQLException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("columns", columns);
        req.setAttribute("rows", rows);
        req.setAttribute("selectedQuery", queryId);
        req.setAttribute("queryMap", QUERIES.keySet());
        req.getRequestDispatcher("/report.jsp").forward(req, resp);
    }
}
```

---

### `index.jsp` (Halaman Utama)

```jsp
<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
  <title>CRM Data Warehouse</title>
  <style>
    body { font-family: Arial, sans-serif; max-width: 900px; margin: 40px auto; }
    h1 { color: #2c3e50; }
    .card { border: 1px solid #ddd; border-radius: 8px; padding: 20px; margin: 12px 0; }
    a.btn { display: inline-block; padding: 10px 20px; background: #3498db;
            color: white; border-radius: 6px; text-decoration: none; margin: 6px; }
  </style>
</head>
<body>
  <h1>📊 CRM Sales Data Warehouse</h1>
  <p>Select a report to view:</p>
  <div class="card">
    <a class="btn" href="query?q=q1">Win Rate per Sales Agent</a>
    <a class="btn" href="query?q=q2">Revenue per Product</a>
    <a class="btn" href="query?q=q3">Top 10 Accounts</a>
    <a class="btn" href="query?q=q4">Opportunity Pipeline Distribution</a>
    <a class="btn" href="query?q=q5">Revenue by Industry Sector</a>
  </div>
</body>
</html>
```

---

### `report.jsp` (Halaman Laporan)

```jsp
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html>
<head>
  <title>CRM Report</title>
  <style>
    body { font-family: Arial, sans-serif; max-width: 1000px; margin: 40px auto; }
    table { width: 100%; border-collapse: collapse; margin-top: 20px; }
    th { background: #2c3e50; color: white; padding: 10px; text-align: left; }
    td { padding: 8px 10px; border-bottom: 1px solid #eee; }
    tr:hover { background: #f5f5f5; }
    a { color: #3498db; }
    .error { color: red; }
  </style>
</head>
<body>
  <h2>📋 Query Report</h2>
  <a href="index.jsp">← Back to Dashboard</a>

  <% String error = (String) request.getAttribute("error");
     if (error != null) { %>
    <p class="error">Error: <%= error %></p>
  <% } else {
       List<String> columns = (List<String>) request.getAttribute("columns");
       List<List<String>> rows = (List<List<String>>) request.getAttribute("rows"); %>
    <table>
      <tr>
        <% for (String col : columns) { %><th><%= col %></th><% } %>
      </tr>
      <% for (List<String> row : rows) { %>
        <tr>
          <% for (String cell : row) { %><td><%= cell != null ? cell : "-" %></td><% } %>
        </tr>
      <% } %>
    </table>
    <p><small><%= rows.size() %> row(s) returned.</small></p>
  <% } %>
</body>
</html>
```

> **Deploy ke Tomcat:**
> ```bash
> cd webapp/
> mvn package
> cp target/webapp.war $TOMCAT_HOME/webapps/crm.war
> # Akses: http://localhost:8080/crm/
> ```

---

## ✅ FASE 4 — Verifikasi Output / Deliverables

### Checklist sebelum submit

- [ ] `schema.sql` berjalan tanpa error, semua 4 tabel terbuat
- [ ] ETL `Main.java` berjalan, semua record ter-insert ke MySQL
- [ ] Verifikasi jumlah record via query:
  ```sql
  SELECT 'accounts'       AS tbl, COUNT(*) FROM accounts
  UNION ALL SELECT 'products',      COUNT(*) FROM products
  UNION ALL SELECT 'sales_teams',   COUNT(*) FROM sales_teams
  UNION ALL SELECT 'sales_pipeline',COUNT(*) FROM sales_pipeline;
  ```
- [ ] Web app dapat diakses di `http://localhost:8080/crm/`
- [ ] Semua 5 query laporan menampilkan data yang benar
- [ ] Tidak ada NullPointerException atau SQL error di log

---

## 🗓️ Timeline Pengerjaan (Estimasi)

| Hari | Fase | Target |
|------|------|--------|
| Hari 1 | Setup + DB Schema | MySQL running, schema.sql done |
| Hari 2 | ETL Extract + Transform | Semua data bisa dibaca & dibersihkan |
| Hari 3 | ETL Load + Verifikasi | Data masuk ke MySQL, row count valid |
| Hari 4 | Web App + Queries | Servlet + JSP running di Tomcat |
| Hari 5 | Testing + Polish | Bug fix, cleanup, dokumentasi |

---

## 🔧 Tips & Troubleshooting

| Masalah | Solusi |
|---|---|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | Pastikan dependency JDBC ada di pom.xml |
| XML tidak bisa di-parse | Cek root element name di file XML asli, sesuaikan di XmlExtractor |
| CSV kolom tidak match | Print `row.length` dan bandingkan dengan jumlah kolom data_dictionary |
| Sector masih tidak konsisten | Tambahkan mapping di `SECTOR_MAP` sesuai nilai unik yang ada |
| Tomcat 404 | Pastikan `web.xml` benar dan WAR ter-deploy |
| Foreign key constraint fail | Load tabel parent (accounts, products) SEBELUM sales_pipeline |

---

*Generated for: CRM Data Warehouse Assessment · Maven Analytics Dataset*