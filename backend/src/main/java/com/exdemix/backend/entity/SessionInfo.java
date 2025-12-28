package com.exdemix.backend.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.swing.*;

/**
 * session  信息实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionInfo {
    private boolean loggedIn;
    private String username;
    private Long userId;
    private long createdTime;
    private long lastAccessTime;

    public SessionInfo(boolean loggedIn, String username, Long userId) {
        this.loggedIn = loggedIn;
        this.username = username;
        this.userId = userId;
        this.createdTime = System.currentTimeMillis();
        this.lastAccessTime = this.createdTime;
    }

    public void updateLastAccessTime() {
        this.lastAccessTime = System.currentTimeMillis();
    }
}
