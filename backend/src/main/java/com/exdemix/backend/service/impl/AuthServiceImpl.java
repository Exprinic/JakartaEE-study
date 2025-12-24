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

public class AuthServiceImpl implements AuthService {
    private final UserDAO userDAO;
    public AuthServiceImpl() {
        this.userDAO = new UserDAOImpl();
    }

    @Override
    public LoginResponseVO login(LoginRequestDTO loginRequestDTO) {
        // 从数据库验证用户
        User user = userDAO.findByUsername(loginRequestDTO.getUsername());

        if (user != null && user.getPassword().equals(loginRequestDTO.getPassword())) {
            return AuthConverter.toLoginVO(user);
        } else {
            throw new RuntimeException("Invalid username or password");
        }
    }
    @Override
    public LogoutResponseVO logout(LogoutRequestDTO logoutRequestDTO) {
        User user = userDAO.findByUsername(logoutRequestDTO.getUsername());
        return AuthConverter.toLogoutVO(user, "Logout successful");
    }
}
