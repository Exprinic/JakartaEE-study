// src/main/java/com/exdemix/backend/servlet/OnlineUserServlet.java
package com.exdemix.backend.servlet.auth;

import com.exdemix.backend.listener.OnlineUserListener;
import com.exdemix.backend.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 在线用户控制器
 */
@WebServlet("/api/online-users")
public class OnlineUserServlet extends HttpServlet {

    /**
     * 获取在线用户数据
     * @param req 请求
     * @param resp 响应
     * @throws IOException I/O异常
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Map<String, Object> data = OnlineUserListener.getSessionStats();
            
            JsonUtil.writeSuccess(resp, data, "在线用户数据获取成功");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, "获取在线用户数据失败");
        }
    }
}