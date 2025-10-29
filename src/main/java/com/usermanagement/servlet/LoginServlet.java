package com.usermanagement.servlet;

import com.usermanagement.dao.UserDAO;
import com.usermanagement.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check if user is already logged in
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // Forward to login page
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get form parameters
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Validation
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {

            request.setAttribute("errorMessage", "Username and password are required");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        try {
            // Validate user credentials
            User user = userDAO.validateUser(username, password);

            if (user != null) {
                // Store last login info before updating
                Timestamp previousLogin = user.getLastLogin();
                boolean isFirstTime = user.isFirstTimeLogin();

                // Create session
                HttpSession session = request.getSession(true);
                session.setAttribute("user", user);
                session.setAttribute("username", user.getUsername());
                session.setAttribute("name", user.getName());
                session.setAttribute("userId", user.getId());
                session.setAttribute("isFirstTimeLogin", isFirstTime);

                // Format last login date if it exists
                if (previousLogin != null && !isFirstTime) {
                    SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy 'at' hh:mm a");
                    String formattedDate = sdf.format(previousLogin);
                    session.setAttribute("lastLoginDate", formattedDate);
                } else {
                    session.setAttribute("lastLoginDate", null);
                }

                // Set session timeout (30 minutes)
                session.setMaxInactiveInterval(30 * 60);

                // Update login information in database
                userDAO.updateLoginInfo(user.getId());

                // Redirect to dashboard
                response.sendRedirect(request.getContextPath() + "/dashboard");

            } else {
                // Invalid credentials
                request.setAttribute("errorMessage", "Invalid username or password");
                request.setAttribute("username", username);
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage",
                    "Database error: Unable to process login. Please try again later.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage",
                    "An unexpected error occurred: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        }
    }
}