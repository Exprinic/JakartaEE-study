// src/main/java/com/exdemix/backend/servlet/SessionCleanupServlet.java
package com.exdemix.backend.servlet.session;

import com.exdemix.backend.listener.OnlineUserListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

public class SessionCleanupServlet extends HttpServlet {
    
    private Timer cleanupTimer;
    
    @Override
    public void init() throws ServletException {
        super.init();
        System.out.println("SessionCleanupServlet initialized");
        
        // 每5分钟清理一次过期的Guest Session（30分钟未活动）
        cleanupTimer = new Timer("SessionCleanupTimer", true);
        cleanupTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    int removed = OnlineUserListener.cleanupExpiredGuestSessions(30 * 60 * 1000); // 30分钟
                    if (removed > 0) {
                        System.out.println("Session cleanup: removed " + removed + " expired guest sessions");
                    }
                } catch (Exception e) {
                    System.err.println("Session cleanup error: " + e.getMessage());
                }
            }
        }, 5 * 60 * 1000, 5 * 60 * 1000); // 延迟5分钟启动，每5分钟执行一次
    }
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 手动触发清理
        int removed = OnlineUserListener.cleanupExpiredGuestSessions(30 * 60 * 1000);
        resp.setContentType("application/json");
        resp.getWriter().write("{\"removedSessions\": " + removed + "}");
    }
    
    @Override
    public void destroy() {
        if (cleanupTimer != null) {
            cleanupTimer.cancel();
            cleanupTimer = null;
        }
        super.destroy();
    }
}