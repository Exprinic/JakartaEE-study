package com.exdemix.backend.service;

import com.exdemix.backend.entity.dto.LoginRequestDTO;
import com.exdemix.backend.entity.dto.LogoutRequestDTO;
import com.exdemix.backend.entity.vo.LoginResponseVO;
import com.exdemix.backend.entity.vo.LogoutResponseVO;

/**
 * 认证服务接口
 */
public interface AuthService {
    LoginResponseVO login(LoginRequestDTO loginRequestDTO);
    LogoutResponseVO  logout(LogoutRequestDTO logoutRequestDTO);
}
