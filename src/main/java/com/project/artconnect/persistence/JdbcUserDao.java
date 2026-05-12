package com.project.artconnect.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

import com.project.artconnect.dao.UserDao;
import com.project.artconnect.model.Role;
import com.project.artconnect.model.User;
import com.project.artconnect.util.ConnectionManager;

public class JdbcUserDao implements UserDao {

    private static final String SELECT_BY_EMAIL = "SELECT id_user, username, email, password_hash, role, is_active FROM User WHERE email = ?";

    @Override
    public Optional<User> findByEmail(String email) {
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_EMAIL)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id_user"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setPasswordHash(rs.getString("password_hash"));
                    String roleString = rs.getString("role");
                    try {
                        user.setRole(Role.valueOf(roleString));
                    } catch (IllegalArgumentException | NullPointerException e) {
                        user.setRole(Role.MEMBER);
                    }
                    user.setActive(rs.getBoolean("is_active"));
                    return Optional.of(user);
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching user by email: " + e.getMessage());
        }
        return Optional.empty();
    }
}
