package com.exdemix.backend.service;

import com.exdemix.backend.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {
    User findByUsername(String username);
}
