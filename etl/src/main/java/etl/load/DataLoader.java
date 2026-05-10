package etl.load;

import java.sql.*;

public class DataLoader {

    private final Connection conn;

    public DataLoader(Connection conn) {
        this.conn = conn;
    }

    public void loadAccount(String account, String sector,
                            Integer yearEst, Double revenue,
                            Integer employees, String location, String subsidiaryOf)
            throws SQLException {
        String sql = "INSERT IGNORE INTO accounts (account, sector, year_established, revenue, employees, office_location, subsidiary_of) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account);
            ps.setString(2, sector);
            ps.setObject(3, yearEst);
            ps.setObject(4, revenue);
            ps.setObject(5, employees);
            ps.setString(6, location);
            ps.setString(7, subsidiaryOf);
            ps.executeUpdate();
        }
    }

    public void loadProduct(String product, String series, Double price)
            throws SQLException {
        String sql = "INSERT IGNORE INTO products (product, series, sales_price) VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product);
            ps.setString(2, series);
            ps.setObject(3, price);
            ps.executeUpdate();
        }
    }

    public void loadSalesTeam(String agent, String manager, String office)
            throws SQLException {
        String sql = "INSERT IGNORE INTO sales_teams (sales_agent, manager, regional_office) VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, agent);
            ps.setString(2, manager);
            ps.setString(3, office);
            ps.executeUpdate();
        }
    }

    public void loadPipeline(String oppId, String agent, String product,
                              String account, String stage,
                              String engageDate, String closeDate, Double closeValue)
            throws SQLException {
        String sql = "INSERT IGNORE INTO sales_pipeline (opportunity_id, sales_agent, product, account, deal_stage, engage_date, close_date, close_value) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, oppId);
            ps.setString(2, agent);
            ps.setString(3, product);
            ps.setString(4, account);
            ps.setString(5, stage);
            ps.setDate(6, engageDate != null ? Date.valueOf(engageDate) : null);
            ps.setDate(7, closeDate != null ? Date.valueOf(closeDate) : null);
            ps.setObject(8, closeValue);
            ps.executeUpdate();
        }
    }
}
