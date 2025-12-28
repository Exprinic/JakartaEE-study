// src/main/java/com/exdemix/backend/listener/OnlineUserListener.java
package com.exdemix.backend.listener;

import com.exdemix.backend.entity.SessionInfo;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 在线用户监听器
 */
@WebListener
public class OnlineUserListener implements HttpSessionListener {
    /**
     * 在线用户计数器
     */
    private static final AtomicInteger onlineUserCount = new AtomicInteger(0);
    /**
     * 激活的会话
     */
    private static final Map<String, SessionInfo> activeSessions = new ConcurrentHashMap<>();

    /**
     * 会话创建时调用
     */
    @Override
    public void sessionCreated(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        String sessionId = session.getId();
        session.setAttribute("sessionCreatedTime", System.currentTimeMillis());
        activeSessions.put(sessionId, new SessionInfo(false, null, null));
        System.out.println("Session created. Session ID: " + sessionId + "," +
                " Total sessions: " + activeSessions.size());
    }

    /**
     * 会话销毁时调用
     * @param se 会话事件
     */
    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        String sessionId = session.getId();
        Long createdTime = (Long) session.getAttribute("sessionCreatedTime");
        SessionInfo info = activeSessions.get(sessionId);
        if (info != null) {
            long lifeTime = System.currentTimeMillis() - info.getCreatedTime();
            if (info.isLoggedIn()) {
                onlineUserCount.decrementAndGet();
                System.out.println("Logged-in session destroyed. Username: " + info.getUsername() +
                        ", Session ID: " + sessionId +
                        ", Lifetime: " + (lifeTime / 1000) + "s" +
                        ", Online users: " + onlineUserCount.get() +
                        ", Total sessions: " + (activeSessions.size() - 1));
            } else {
                System.out.println("Guest session destroyed. Session ID: " + sessionId +
                        ", Lifetime: " + (lifeTime / 1000) + "s" +
                        ", Total sessions: " + (activeSessions.size() - 1));
            }
        }
        activeSessions.remove(sessionId);
    }

    /**
     * 用户登录时调用
     * @param sessionId sessionId
     * @param username 用户名
     * @param userId 用户ID
     */
    public static void userLoggedIn(String sessionId, String username, Long userId) {
        SessionInfo info = activeSessions.get(sessionId);
        if (info != null) {
            if (!info.isLoggedIn()) {
                info.setLoggedIn(true);
                info.setUsername(username);
                info.setUserId(userId);
                info.updateLastAccessTime();
                onlineUserCount.incrementAndGet();
                System.out.println("User logged in. Username: " + username +
                        ", Session ID: " + sessionId +
                        ", Online users: " + onlineUserCount.get() +
                        ", Total sessions: " + activeSessions.size());
            } else {
                // 已经登录，更新访问时间
                info.updateLastAccessTime();
                System.out.println("User already logged in: " + username +
                        ", Session ID: " + sessionId);
            }

        } else {
            // 如果会话不存在，创建并标记为已登录
            activeSessions.put(sessionId, new SessionInfo(true, username, userId));
            onlineUserCount.incrementAndGet();
            System.out.println("New session with login. Username: " + username +
                    ", Session ID: " + sessionId +
                    ", Online users: " + onlineUserCount.get() +
                    ", Total sessions: " + activeSessions.size());
        }
    }

    /**
     * 用户登出时调用
     * @param sessionId sessionId
     */
    public static void userLoggedOut(String sessionId) {
        SessionInfo info = activeSessions.get(sessionId);
        if(info!=null && info.isLoggedIn()){
            String username = info.getUsername();
            info.setLoggedIn(false);
            info.setUsername(null);
            info.setUserId(null);
            onlineUserCount.decrementAndGet();
            System.out.println("User logged out. Username: " + username +
                    ", Session ID: " + sessionId +
                    ", Online users: " + onlineUserCount.get() +
                    ", Total sessions: " + activeSessions.size());
        }
    }

    /**
     * 更新访问时间
     * @param sessionId sessionId
     */
    public static void updateAccessTime(String sessionId) {
        SessionInfo info = activeSessions.get(sessionId);
        if (info != null) {
            info.updateLastAccessTime();
        }
    }

    /**
     * 获取当前在线用户数
     * @return 在线用户数
     */
    public static int getOnlineUserCount() {
        return onlineUserCount.get();
    }

    /**
     * 获取当前激活的会话数
     * @return 激活的会话数
     */
    public static int getActiveSessionCount() {
        return activeSessions.size();
    }

    /**
     * 获取会话统计信息
     * @return 会话统计信息
     */
    public static Map<String,Object> getSessionStats(){
        Map<String,Object> stats = new HashMap<>();
        stats.put("onlineUserCount",onlineUserCount.get());
        stats.put("activeSessionCount",activeSessions.size());

        int loggedInCount = 0;
        int guestCount = 0;
        for (SessionInfo info :activeSessions.values()){
            if(info.isLoggedIn()){
                loggedInCount++;
            }else{
                guestCount++;
            }
        }
        stats.put("loggedInSessionCount", loggedInCount);
        stats.put("guestSessionCount", guestCount);
        stats.put("totalSessionsCreated", activeSessions.size());
        return stats;
    }

    /**
     * 清理过期的访客会话
     * @param maxIdleTime 最大空闲时间
     * @return 删除的会话数
     */
    public static int cleanupExpiredGuestSessions(long maxIdleTime){
        int removedCount = 0;
        long currentTime = System.currentTimeMillis();
        for(Map.Entry<String,SessionInfo> entry:activeSessions.entrySet()){
            SessionInfo info = entry.getValue();
            if(!info.isLoggedIn() && currentTime - info.getLastAccessTime() > maxIdleTime){
                activeSessions.remove(entry.getKey());
                removedCount++;
                System.out.println("Cleaned up expired guest session: " + entry.getKey() +
                        ", Username: " + info.getUsername() +
                        ", Lifetime: " + ((currentTime - info.getCreatedTime()) / 1000) + "s");
            }
        }
        return removedCount;
    }
}
