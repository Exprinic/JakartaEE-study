package com.exdemix.backend.dao;

import com.exdemix.backend.entity.User;

public interface UserDAO {
    User findByUsername(String username);
    User save(User user);
}
