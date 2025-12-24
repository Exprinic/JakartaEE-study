// src/main/java/com/exdemix/backend/filter/CartAccessFilter.java
package com.exdemix.backend.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/api/checkout/*")
public class CartAccessFilter implements Filter {
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        HttpSession session = httpRequest.getSession(false);
        
        // 检查用户是否已登录
        if (session == null || session.getAttribute("username") == null) {
            // 用户未登录，重定向到登录页面
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"code\":401,\"message\":\"Unauthorized - Please login first\",\"data\":null,\"timestamp\":" + System.currentTimeMillis() + "}");
            return;
        }
        
        // 用户已登录，继续请求
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
