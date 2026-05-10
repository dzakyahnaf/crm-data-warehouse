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
