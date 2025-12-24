// src/main/java/com/exdemix/backend/filter/SessionKeepAliveFilter.java
package com.exdemix.backend.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/api/*")
public class SessionKeepAliveFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 对于已登录用户的请求，延长会话时间
        if (!httpRequest.getRequestURI().contains("/auth/login") && 
            !httpRequest.getRequestURI().contains("/auth/register")) {
            
            HttpSession session = httpRequest.getSession(false);
            if (session != null && session.getAttribute("username") != null) {
                // 更新最后访问时间，保持会话活跃
                session.setAttribute("lastAccessTime", System.currentTimeMillis());
            }
        }
        
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}