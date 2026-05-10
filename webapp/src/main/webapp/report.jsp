<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CRM Report</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <style>
        :root {
            --primary: #4F46E5;
            --bg: #F9FAFB;
            --text: #111827;
            --border: #E5E7EB;
        }
        body {
            font-family: 'Inter', sans-serif;
            background-color: var(--bg);
            color: var(--text);
            margin: 0;
            padding: 2rem;
        }
        .header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 2rem;
        }
        .back-link {
            text-decoration: none;
            color: var(--primary);
            font-weight: 600;
            display: flex;
            align-items: center;
            gap: 0.5rem;
        }
        .back-link:hover {
            text-decoration: underline;
        }
        .card {
            background: white;
            border-radius: 1rem;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
            overflow: hidden;
            border: 1px solid var(--border);
        }
        table {
            width: 100%;
            border-collapse: collapse;
            text-align: left;
        }
        th {
            background: #F3F4F6;
            padding: 1rem;
            font-weight: 600;
            color: #374151;
            border-bottom: 1px solid var(--border);
        }
        td {
            padding: 1rem;
            border-bottom: 1px solid var(--border);
            color: #4B5563;
        }
        tr:last-child td {
            border-bottom: none;
        }
        tr:hover {
            background: #F9FAFB;
        }
        .error {
            background: #FEE2E2;
            color: #B91C1C;
            padding: 1rem;
            border-radius: 0.5rem;
            margin-bottom: 1rem;
        }
        .footer {
            margin-top: 1rem;
            font-size: 0.875rem;
            color: #6B7280;
        }
    </style>
</head>
<body>
    <div class="header">
        <h2>Analytics Report</h2>
        <a href="index.jsp" class="back-link">← Back to Dashboard</a>
    </div>

    <% String error = (String) request.getAttribute("error");
       if (error != null) { %>
        <div class="error">
            <strong>Error:</strong> <%= error %>
        </div>
    <% } else {
           List<String> columns = (List<String>) request.getAttribute("columns");
           List<List<String>> rows = (List<List<String>>) request.getAttribute("rows"); %>
        
        <div class="card">
            <table>
                <thead>
                    <tr>
                        <% for (String col : columns) { %>
                            <th><%= col.replace("_", " ").toUpperCase() %></th>
                        <% } %>
                    </tr>
                </thead>
                <tbody>
                    <% if (rows == null || rows.isEmpty()) { %>
                        <tr>
                            <td colspan="<%= columns != null ? columns.size() : 1 %>" style="text-align: center;">No data found. Ensure ETL has been run.</td>
                        </tr>
                    <% } else {
                           for (List<String> row : rows) { %>
                            <tr>
                                <% for (String cell : row) { %>
                                    <td><%= cell != null ? cell : "-" %></td>
                                <% } %>
                            </tr>
                        <% } 
                       } %>
                </tbody>
            </table>
        </div>
        <div class="footer">
            <%= (rows != null) ? rows.size() : 0 %> records returned.
        </div>
    <% } %>
</body>
</html>
