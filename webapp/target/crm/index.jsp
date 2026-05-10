<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CRM Sales Data Warehouse</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <style>
        :root {
            --primary: #4F46E5;
            --primary-hover: #4338CA;
            --bg: #F9FAFB;
            --card-bg: #FFFFFF;
            --text: #111827;
            --text-secondary: #4B5563;
        }
        body {
            font-family: 'Inter', sans-serif;
            background-color: var(--bg);
            color: var(--text);
            margin: 0;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }
        .container {
            max-width: 800px;
            width: 90%;
            text-align: center;
        }
        h1 {
            font-size: 2.5rem;
            font-weight: 700;
            margin-bottom: 0.5rem;
            background: linear-gradient(to right, #4F46E5, #9333EA);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
        }
        p {
            color: var(--text-secondary);
            margin-bottom: 2rem;
        }
        .grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 1.5rem;
        }
        .btn {
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            padding: 1.5rem;
            background: var(--card-bg);
            border: 1px solid #E5E7EB;
            border-radius: 1rem;
            text-decoration: none;
            color: var(--text);
            transition: all 0.3s ease;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
        }
        .btn:hover {
            transform: translateY(-5px);
            box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
            border-color: var(--primary);
        }
        .btn-icon {
            font-size: 2rem;
            margin-bottom: 1rem;
        }
        .btn-text {
            font-weight: 600;
            font-size: 0.9rem;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>CRM Analytics Dashboard</h1>
        <p>Enterprise Data Warehouse & Business Intelligence</p>
        
        <div class="grid">
            <a href="query?q=q1" class="btn">
                <span class="btn-icon">🏆</span>
                <span class="btn-text">Win Rate per Agent</span>
            </a>
            <a href="query?q=q2" class="btn">
                <span class="btn-icon">💰</span>
                <span class="btn-text">Revenue per Product</span>
            </a>
            <a href="query?q=q3" class="btn">
                <span class="btn-icon">🏢</span>
                <span class="btn-text">Top 10 Accounts</span>
            </a>
            <a href="query?q=q4" class="btn">
                <span class="btn-icon">📊</span>
                <span class="btn-text">Pipeline Distribution</span>
            </a>
            <a href="query?q=q5" class="btn">
                <span class="btn-icon">🌐</span>
                <span class="btn-text">Revenue by Sector</span>
            </a>
        </div>
    </div>
</body>
</html>
