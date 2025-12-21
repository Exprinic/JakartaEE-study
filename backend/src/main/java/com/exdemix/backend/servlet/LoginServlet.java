// LoginServlet.java
package com.exdemix.backend.servlet;

import com.exdemix.backend.entity.dto.LoginRequestDTO;
import com.exdemix.backend.entity.vo.LoginResponseVO;
import com.exdemix.backend.util.JsonUtil;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDateTime;

@Slf4j
@WebServlet("/api/auth/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            LoginRequestDTO  loginRequestDTO = JsonUtil.readJson(req, LoginRequestDTO.class);

            LoginResponseVO loginResponseVO = LoginResponseVO.builder()
                    .username(loginRequestDTO.getUsername())
                    .loginTime(LocalDateTime.now())
                    .build();


            HttpSession  session = req.getSession();
            session.setAttribute("username", loginRequestDTO.getUsername());

            JsonUtil.writeSuccess(resp, loginResponseVO, "Login successful");
        } catch (Exception e) {
            log.error("Error logging in: {}", e.getMessage());
            JsonUtil.writeError(resp, 500, "Internal Server Error");
        }
    }
}
