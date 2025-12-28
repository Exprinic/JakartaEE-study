// LoginServlet.java
package com.exdemix.backend.servlet.auth;

import com.exdemix.backend.entity.dto.LoginRequestDTO;
import com.exdemix.backend.entity.vo.LoginResponseVO;
import com.exdemix.backend.listener.OnlineUserListener;
import com.exdemix.backend.service.AuthService;
import com.exdemix.backend.service.impl.AuthServiceImpl;
import com.exdemix.backend.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * 登录控制器
 */
@Slf4j
@WebServlet("/api/auth/login")
public class LoginServlet extends HttpServlet {
    /**
     * 认证服务
     */
    private AuthService authService;

    /**
     * 登录控制器初始化
     */
    @Override
    public void init() {
        authService = new AuthServiceImpl();
    }

    /**
     * Post登录
     * @param req 请求
     * @param resp 响应
     * @throws IOException 响应写入异常
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            LoginRequestDTO  loginRequestDTO = JsonUtil.readJson(req, LoginRequestDTO.class);

            log.info("Login request received: {}", loginRequestDTO.getUsername());


            LoginResponseVO loginResponseVO =authService.login(loginRequestDTO);
            if (loginResponseVO == null) {
                throw new RuntimeException("登录失败");
            }

            HttpSession  session = req.getSession(true);

            // 设置会话属性
            session.setAttribute("username", loginRequestDTO.getUsername());
            session.setAttribute("userId", loginResponseVO.getUserId());
            session.setAttribute("loginTime", loginResponseVO.getLoginTime());
            session.setMaxInactiveInterval(30 * 60); // 30分钟超时

            OnlineUserListener.userLoggedIn(session.getId(),
                    loginRequestDTO.getUsername(),
                    loginResponseVO.getUserId());

            String sessionCookie = "JSESSIONID=" + session.getId() +
                    "; Path=/; HttpOnly; SameSite=Lax";
            resp.setHeader("Set-Cookie", sessionCookie);

            log.info("用户登录成功 - Username: {}, UserId: {}, SessionId: {}",
                    loginRequestDTO.getUsername(),
                    loginResponseVO.getUserId(),
                    session.getId());

            JsonUtil.writeSuccess(resp, loginResponseVO, "Login successful");
        } catch (Exception e) {
            log.error("Error logging in: {}", e.getMessage());
            JsonUtil.writeError(resp, 500, "Internal Server Error");
        }
    }
}
