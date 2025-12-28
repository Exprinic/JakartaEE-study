package com.exdemix.backend.service.impl;

import com.exdemix.backend.converter.AuthConverter;
import com.exdemix.backend.dao.UserDAO;
import com.exdemix.backend.dao.impl.UserDAOImpl;
import com.exdemix.backend.entity.User;
import com.exdemix.backend.entity.dto.LoginRequestDTO;
import com.exdemix.backend.entity.dto.LogoutRequestDTO;
import com.exdemix.backend.entity.vo.LoginResponseVO;
import com.exdemix.backend.entity.vo.LogoutResponseVO;
import com.exdemix.backend.service.AuthService;

/**
 * 认证服务实现类
 */
public class AuthServiceImpl implements AuthService {
    /**
     * 用户数据访问对象
     */
    private final UserDAO userDAO;
    /**
     * 构造函数
     */
    public AuthServiceImpl() {
        this.userDAO = new UserDAOImpl();
    }

    /**
     * 登录
     * @param loginRequestDTO 登录请求
     * @return 登录响应
     */
    @Override
    public LoginResponseVO login(LoginRequestDTO loginRequestDTO) {
        User user = userDAO.findByUsername(loginRequestDTO.getUsername());

        if (user != null && user.getPassword().equals(loginRequestDTO.getPassword())) {
            return AuthConverter.toLoginVO(user);
        } else {
            throw new RuntimeException("Invalid username or password");
        }
    }

    /**
     * 登出
     * @param logoutRequestDTO 登出请求
     * @return 登出响应
     */
    @Override
    public LogoutResponseVO logout(LogoutRequestDTO logoutRequestDTO) {
        User user = userDAO.findByUsername(logoutRequestDTO.getUsername());
        return AuthConverter.toLogoutVO(user, "Logout successful");
    }
}
