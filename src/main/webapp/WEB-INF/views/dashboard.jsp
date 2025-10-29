<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Date" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 20px;
        }

        .container {
            max-width: 800px;
            margin: 0 auto;
        }

        .header {
            background: white;
            padding: 20px 30px;
            border-radius: 10px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
            margin-bottom: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .header h1 {
            color: #333;
            font-size: 24px;
        }

        .logout-btn {
            padding: 10px 20px;
            background: #dc3545;
            color: white;
            text-decoration: none;
            border-radius: 5px;
            font-weight: 600;
            transition: background 0.3s;
        }

        .logout-btn:hover {
            background: #c82333;
        }

        .welcome-card {
            background: white;
            padding: 40px;
            border-radius: 10px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
            margin-bottom: 20px;
        }

        .welcome-message {
            font-size: 32px;
            color: #333;
            margin-bottom: 20px;
            font-weight: 600;
        }

        .welcome-name {
            color: #667eea;
        }

        .login-info {
            background: #f8f9fa;
            padding: 20px;
            border-radius: 8px;
            border-left: 4px solid #667eea;
        }

        .info-item {
            margin-bottom: 15px;
            font-size: 16px;
            color: #555;
        }

        .info-item:last-child {
            margin-bottom: 0;
        }

        .info-label {
            font-weight: 600;
            color: #333;
        }

        .first-time-badge {
            display: inline-block;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 8px 16px;
            border-radius: 20px;
            font-size: 14px;
            font-weight: 600;
            margin-top: 10px;
        }

        .session-info {
            background: white;
            padding: 30px;
            border-radius: 10px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
        }

        .session-info h2 {
            color: #333;
            margin-bottom: 20px;
            font-size: 22px;
        }

        .session-details {
            background: #f8f9fa;
            padding: 20px;
            border-radius: 8px;
        }

        .session-item {
            margin-bottom: 12px;
            color: #555;
        }

        .session-item:last-child {
            margin-bottom: 0;
        }

        .session-value {
            color: #667eea;
            font-weight: 600;
        }
    </style>
</head>
<body>
    <%
        // Check if user is logged in
        String username = (String) session.getAttribute("username");
        String name = (String) session.getAttribute("name");
        Boolean isFirstTime = (Boolean) session.getAttribute("isFirstTimeLogin");
        String lastLoginDate = (String) session.getAttribute("lastLoginDate");
        Integer userId = (Integer) session.getAttribute("userId");

        if (username == null) {
            response.sendRedirect("login");
            return;
        }

        // Get current date and time
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM dd, yyyy 'at' hh:mm a");
        String currentDateTime = sdf.format(new Date());
    %>

    <div class="container">
        <div class="header">
            <h1>User Dashboard</h1>
            <a href="logout" class="logout-btn">Logout</a>
        </div>

        <div class="welcome-card">
            <div class="welcome-message">
                Welcome back, <span class="welcome-name"><%= name %></span>! 👋
            </div>

            <div class="login-info">
                <% if (isFirstTime != null && isFirstTime) { %>
                    <div class="info-item">
                        <span class="info-label">Status:</span> This is your first time logging in!
                    </div>
                    <span class="first-time-badge">🎉 First Login</span>
                <% } else { %>
                    <div class="info-item">
                        <span class="info-label">Last Login:</span>
                        <%= lastLoginDate != null ? lastLoginDate : "Unknown" %>
                    </div>
                    <div class="info-item">
                        <span class="info-label">Welcome back!</span>
                        We're glad to see you again.
                    </div>
                <% } %>
            </div>
        </div>

        <div class="session-info">
            <h2>Session Information</h2>
            <div class="session-details">
                <div class="session-item">
                    <strong>User ID:</strong>
                    <span class="session-value"><%= userId %></span>
                </div>
                <div class="session-item">
                    <strong>Username:</strong>
                    <span class="session-value"><%= username %></span>
                </div>
                <div class="session-item">
                    <strong>Session ID:</strong>
                    <span class="session-value"><%= session.getId() %></span>
                </div>
                <div class="session-item">
                    <strong>Session Created:</strong>
                    <span class="session-value">
                        <%= new SimpleDateFormat("hh:mm:ss a").format(new Date(session.getCreationTime())) %>
                    </span>
                </div>
                <div class="session-item">
                    <strong>Current Time:</strong>
                    <span class="session-value"><%= currentDateTime %></span>
                </div>
                <div class="session-item">
                    <strong>Session Timeout:</strong>
                    <span class="session-value"><%= session.getMaxInactiveInterval() / 60 %> minutes</span>
                </div>
            </div>
        </div>
    </div>
</body>
</html>