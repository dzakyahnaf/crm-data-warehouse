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
            // Root: <accounts>, Child: <account>
            System.out.println("Loading accounts...");
            List<Element> accounts = xml.extract("../dataset/accounts.xml", "account");
            for (Element e : accounts) {
                loader.loadAccount(
                    tf.cleanString(e.getChildText("account")),
                    tf.standardizeSector(e.getChildText("sector")),
                    tf.cleanInt(e.getChildText("year_established")),
                    tf.cleanDouble(e.getChildText("revenue")),
                    tf.cleanInt(e.getChildText("employees")),
                    tf.cleanString(e.getChildText("office_location")),
                    tf.cleanString(e.getChildText("subsidiary_of"))
                );
            }
            System.out.println("  -> " + accounts.size() + " accounts loaded.");

            // --- PRODUCTS (CSV) ---
            // Columns: product, series, sales_price (3 columns, no ID)
            System.out.println("Loading products...");
            List<String[]> productRows = csv.extract("../dataset/products.csv");
            for (String[] row : productRows) {
                loader.loadProduct(
                    tf.cleanString(row[0]),  // product name
                    tf.cleanString(row[1]),  // series
                    tf.cleanDouble(row[2])   // sales_price
                );
            }
            System.out.println("  -> " + productRows.size() + " products loaded.");

            // --- SALES TEAMS (XML) ---
            // Root: <root>, Child: <row>
            System.out.println("Loading sales teams...");
            List<Element> teams = xml.extract("../dataset/sales_teams.xml", "row");
            for (Element e : teams) {
                loader.loadSalesTeam(
                    tf.cleanString(e.getChildText("sales_agent")),
                    tf.cleanString(e.getChildText("manager")),
                    tf.cleanString(e.getChildText("regional_office"))
                );
            }
            System.out.println("  -> " + teams.size() + " sales agents loaded.");

            // --- SALES PIPELINE (CSV) ---
            // Columns: opportunity_id, sales_agent, product, account, deal_stage, engage_date, close_date, close_value
            System.out.println("Loading sales pipeline...");
            List<String[]> pipelineRows = csv.extract("../dataset/sales_pipeline.csv");
            int loaded = 0, skipped = 0;
            for (String[] row : pipelineRows) {
                try {
                    loader.loadPipeline(
                        tf.cleanString(row[0]),  // opportunity_id
                        tf.cleanString(row[1]),  // sales_agent
                        tf.cleanString(row[2]),  // product (name)
                        tf.cleanString(row[3]),  // account (name, can be null)
                        tf.cleanString(row[4]),  // deal_stage
                        tf.cleanString(row[5]),  // engage_date
                        tf.cleanString(row[6]),  // close_date
                        tf.cleanDouble(row[7])   // close_value
                    );
                    loaded++;
                } catch (SQLException e) {
                    // Skip rows with FK constraint issues (e.g. null/unknown account)
                    skipped++;
                }
            }
            System.out.println("  -> " + loaded + " pipeline records loaded, " + skipped + " skipped (FK issues).");

            System.out.println("\n✅ ETL complete!");
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
