package com.exdemix.backend.servlet;

import com.exdemix.backend.entity.dto.LogoutRequestDTO;
import com.exdemix.backend.entity.vo.LogoutResponseVO;
import com.exdemix.backend.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
@WebServlet("/api/auth/logout")
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            LogoutRequestDTO logoutRequestDTO = JsonUtil.readJson(req, LogoutRequestDTO.class);

            log.info("Logout request received for user: {}", logoutRequestDTO.getUsername());

            LogoutResponseVO logoutResponseVO = LogoutResponseVO.builder()
                    .message("Logout successful")
                    .build();

            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            JsonUtil.writeSuccess(resp, logoutResponseVO, "Logout successful");
        } catch (IOException e) {
            log.error("Error logging out: {}", e.getMessage());
            JsonUtil.writeError(resp, 500, "Internal Server Error");
        }
    }
}
