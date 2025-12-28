package com.exdemix.backend.service.impl;

import com.exdemix.backend.dao.UserDAO;
import com.exdemix.backend.dao.impl.UserDAOImpl;
import com.exdemix.backend.entity.User;
import com.exdemix.backend.service.UserService;

/**
 * 用户服务实现类
 */
public class UserServiceImpl implements UserService {
    /**
     * 用户数据访问对象
     */
    private final UserDAO userDAO;

    /**
     * 用户服务实现类构造函数
     */
    public UserServiceImpl(){
        userDAO = new UserDAOImpl();
    }

    /**
     * 查询用户
     * @param username 用户名
     * @return 用户
     */
    @Override
    public User findByUsername(String username) {
        return userDAO.findByUsername(username);
    }
}
