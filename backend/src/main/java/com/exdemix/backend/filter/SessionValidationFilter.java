// src/main/java/com/exdemix/backend/filter/SessionValidationFilter.java
package com.exdemix.backend.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/*")
public class SessionValidationFilter implements Filter {
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 只对API请求进行Session验证，避免静态资源创建Session
        String requestURI = httpRequest.getRequestURI();
        
        if (requestURI.startsWith("/backend/api/") || 
            requestURI.equals("/backend/") || 
            requestURI.startsWith("/api/")) {
            
            // 获取现有Session，不创建新的
            HttpSession existingSession = httpRequest.getSession(false);
            String sessionIdFromCookie = getSessionIdFromCookie(httpRequest);
            
            if (existingSession == null && sessionIdFromCookie != null) {
                // 有Session Cookie但没有找到Session，可能是Session过期了
                // 此时不要创建新Session，让客户端重新登录
                System.out.println("Session expired for cookie: " + sessionIdFromCookie);
                // 清理过期的Cookie
                if (requiresSession(requestURI)) {
                    httpResponse.setHeader("Set-Cookie", 
                        "JSESSIONID=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax");
                }
            }
        }
        
        chain.doFilter(request, response);
    }
    
    private String getSessionIdFromCookie(HttpServletRequest request) {
        String cookieHeader = request.getHeader("Cookie");
        if (cookieHeader != null) {
            String[] cookies = cookieHeader.split(";");
            for (String cookie : cookies) {
                cookie = cookie.trim();
                if (cookie.startsWith("JSESSIONID=")) {
                    return cookie.substring(11);
                }
            }
        }
        return null;
    }
    
    private boolean requiresSession(String uri) {
        // 需要Session的API路径
        return uri.contains("/cart") || 
               uri.contains("/checkout") || 
               uri.contains("/auth/logout");
    }
    
    @Override
    public void destroy() {
    }
}