// src/main/java/com/exdemix/backend/dao/impl/UserDAOImpl.java
package com.exdemix.backend.dao.impl;

import com.exdemix.backend.dao.UserDAO;
import com.exdemix.backend.entity.User;
import com.exdemix.backend.util.ConnectionPool;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;

/**
 * 用户数据访问对象实现类
 */
@Slf4j
public class UserDAOImpl implements UserDAO {
    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户
     */
    @Override
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return User.builder()
                    .userId(rs.getLong("id"))
                    .username(rs.getString("username"))
                    .password(rs.getString("password"))
                    .email(rs.getString("email"))
                    .build();
            }
        } catch (SQLException e) {
            log.error("Error finding user by username: {}", username, e);
        }
        return null;
    }

    /**
     * 保存用户
     * @param user 用户
     * @return 用户
     */
    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getEmail());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    user.setUserId(generatedKeys.getLong(1));
                }
            }
            return user;
        } catch (SQLException e) {
            log.error("Error saving user: {}", user, e);
        }
        return null;
    }
}
