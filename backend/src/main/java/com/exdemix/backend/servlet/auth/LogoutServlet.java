package com.exdemix.backend.servlet.auth;

import com.exdemix.backend.entity.dto.LogoutRequestDTO;
import com.exdemix.backend.entity.vo.LogoutResponseVO;
import com.exdemix.backend.listener.OnlineUserListener;
import com.exdemix.backend.service.AuthService;
import com.exdemix.backend.service.impl.AuthServiceImpl;
import com.exdemix.backend.util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * 登出控制器
 */
@Slf4j
@WebServlet("/api/auth/logout")
public class LogoutServlet extends HttpServlet {
    /**
     * 认证服务
     */
    private AuthService authService;

    /**
     * 登出控制器初始化
     */
    @Override
    public void init() {
        authService = new AuthServiceImpl();
    }

    /**
     * 登出Post
     * @param req 请求
     * @param resp 响应
     * @throws ServletException Servlet异常
     * @throws IOException IO异常
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            LogoutRequestDTO logoutRequestDTO = JsonUtil.readJson(req, LogoutRequestDTO.class);

            log.info("Logout request received for user: {}", logoutRequestDTO.getUsername());

            //TODO: service
            LogoutResponseVO logoutResponseVO = authService.logout(logoutRequestDTO);

            HttpSession session = req.getSession(false);
            if (session != null) {
                OnlineUserListener.userLoggedOut(session.getId());
                session.invalidate();
            }
            JsonUtil.writeSuccess(resp, logoutResponseVO, "Logout successful");
        } catch (IOException e) {
            log.error("Error logging out: {}", e.getMessage());
            JsonUtil.writeError(resp, 500, "Internal Server Error");
        }
    }
}
