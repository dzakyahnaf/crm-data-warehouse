package web;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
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

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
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
            }
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("columns", columns);
        req.setAttribute("rows", rows);
        req.setAttribute("selectedQuery", queryId);
        req.setAttribute("queryMap", QUERIES.keySet());
        req.getRequestDispatcher("/report.jsp").forward(req, resp);
    }
}
