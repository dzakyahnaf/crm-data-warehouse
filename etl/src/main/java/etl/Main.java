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
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
