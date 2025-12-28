package com.exdemix.backend.dao;

import com.exdemix.backend.entity.User;

/**
 * 用户数据访问接口
 */
public interface UserDAO {
    User findByUsername(String username);
    User save(User user);
}
