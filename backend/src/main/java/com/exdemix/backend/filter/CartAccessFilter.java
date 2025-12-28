// src/main/java/com/exdemix/backend/filter/CartAccessFilter.java
package com.exdemix.backend.filter;

import com.exdemix.backend.util.JsonUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalTime;

/**
 * 购物车访问过滤器
 */
@WebFilter("/api/checkout/*")
public class CartAccessFilter implements Filter {
    /**
     * 初始化过滤器
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    /**
     * 过滤请求
     */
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
            JsonUtil.writeError(httpResponse, HttpServletResponse.SC_UNAUTHORIZED, "用户未登录");
            return;
        }
        
        // 用户已登录，继续请求
        chain.doFilter(request, response);
    }

    /**
     * 销毁过滤器
     */
    @Override
    public void destroy() {
    }
}
