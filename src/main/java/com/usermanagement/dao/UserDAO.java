package com.usermanagement.dao;

import com.usermanagement.model.User;
import com.usermanagement.util.DatabaseConnection;

import java.sql.*;

public class UserDAO {

    /**
     * Register a new user
     * @param user User object containing registration details
     * @return true if registration successful, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean registerUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password, name, first_time_login) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getName());
            stmt.setBoolean(4, true);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            // Check for duplicate username (PostgreSQL error code)
            if (e.getSQLState().equals("23505")) {
                throw new SQLException("Username already exists", e);
            }
            throw e;
        }
    }

    /**
     * Validate user credentials and retrieve user data
     * @param username Username
     * @param password Password
     * @return User object if valid, null otherwise
     * @throws SQLException if database error occurs
     */
    public User validateUser(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setName(rs.getString("name"));
                    user.setLastLogin(rs.getTimestamp("last_login"));
                    user.setFirstTimeLogin(rs.getBoolean("first_time_login"));
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Update user's last login time and first time login status
     * @param userId User ID
     * @throws SQLException if database error occurs
     */
    public void updateLoginInfo(int userId) throws SQLException {
        String sql = "UPDATE users SET last_login = ?, first_time_login = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            stmt.setBoolean(2, false);
            stmt.setInt(3, userId);

            stmt.executeUpdate();
        }
    }

    /**
     * Check if username already exists
     * @param username Username to check
     * @return true if exists, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}