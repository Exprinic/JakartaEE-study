package com.exdemix.backend.servlet.cart;

import com.exdemix.backend.entity.Cart;
import com.exdemix.backend.entity.dto.AddToCartDTO;
import com.exdemix.backend.service.CartService;
import com.exdemix.backend.service.UserService;
import com.exdemix.backend.service.impl.CartServiceImpl;
import com.exdemix.backend.service.impl.UserServiceImpl;
import com.exdemix.backend.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Map;

/**
 * 购物车控制器
 */
@Slf4j
@WebServlet("/api/cart/*")
public class CartServlet extends HttpServlet {
    /**
     * 购物车服务
     */
    private CartService cartService;
    /**
     * 用户服务
     */
    private UserService userService;

    /**
     * 购物车控制器初始化
     */
    @Override
    public void init() {
        cartService = new CartServiceImpl();
        userService = new UserServiceImpl();
    }

    /**
     * 添加商品到购物车
     * @param req 请求
     * @param resp 响应
     * @throws IOException 抛出IO异常
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            HttpSession session = req.getSession(false);
            logRequestInfo(req, session, "POST /api/cart");
            if (session == null || session.getAttribute("username") == null) {
                log.warn("No valid session found for cart operation");
                JsonUtil.writeError(resp, 401, "请先登录");
                return;
            }

            AddToCartDTO dto = JsonUtil.readJson(req, AddToCartDTO.class);
            if (dto == null) {
                JsonUtil.writeError(resp, 400, "请求数据无效");
                return;
            }
            // 从会话中获取用户ID
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                // 尝试从用户名获取用户ID
                String username = (String) session.getAttribute("username");
                userId = userService.findByUsername(username).getUserId();
                session.setAttribute("userId", userId);
            }
            log.info("Adding to cart - UserId: {}, ProductId: {}", userId, dto.getProductId());

            cartService.addToCart(dto, userId);
            Cart cart = cartService.getCart(userId);
            JsonUtil.writeSuccess(resp, cart, "Product added to cart successfully");
        } catch (IOException e) {
            log.error("Error adding to cart: {}", e.getMessage());
            JsonUtil.writeError(resp, 500, "Internal Server Error");
        }
    }

    /**
     * 获取购物车
     * @param req 请求
     * @param resp 响应
     * @throws IOException 抛出IO异常
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            HttpSession session = req.getSession(false);
            logRequestInfo(req, session, "GET /api/cart");

            if (session == null || session.getAttribute("username") == null) {
                log.warn("No valid session found for cart retrieval");
                JsonUtil.writeError(resp, 401, "请先登录");
                return;
            }

            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                // 尝试从用户名获取用户ID
                String username = (String) session.getAttribute("username");
                userId = userService.findByUsername(username).getUserId();
                session.setAttribute("userId", userId);
            }

            log.info("Getting cart for UserId: {}", userId);
            Cart cart = cartService.getCart(userId);

            JsonUtil.writeSuccess(resp, cart, "购物车数据获取成功");
        } catch (Exception e) {
            log.error("获取购物车失败: {}", e.getMessage(), e);
            JsonUtil.writeError(resp, 500, "获取购物车失败: " + e.getMessage());
        }
    }

    /**
     * 更新购物车商品数量
     * @param req 请求
     * @param resp 响应
     * @throws IOException 抛出IO
     */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            HttpSession session = req.getSession(false);
            logRequestInfo(req, session, "PUT /api/cart");

            if (session == null || session.getAttribute("username") == null) {
                JsonUtil.writeError(resp, 401, "请先登录");
                return;
            }

            String pathInfo = req.getPathInfo();
            if (pathInfo == null || !pathInfo.startsWith("/")) {
                JsonUtil.writeError(resp, 400, "无效的商品ID");
                return;
            }

            Long productId = Long.valueOf(pathInfo.substring(1));
            @SuppressWarnings("unchecked")
            Map<String, Object> requestBody = JsonUtil.readJson(req, Map.class);
            if (requestBody == null) {
                JsonUtil.writeError(resp, 400, "请求数据无效");
                return;
            }
            Integer quantity = (Integer) requestBody.get("quantity");

            if (quantity == null || quantity < 1) {
                JsonUtil.writeError(resp, 400, "数量必须大于0");
                return;
            }

            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                userId = 1L;
                session.setAttribute("userId", userId);
            }

            log.info("更新购物车商品数量 - UserId: {}, ProductId: {}, Quantity: {}",
                    userId, productId, quantity);

            Cart cart = cartService.updateItemQuantity(userId, productId, quantity);
            JsonUtil.writeSuccess(resp, cart, "商品数量更新成功");
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "无效的商品ID格式");
        } catch (Exception e) {
            log.error("更新购物车失败: {}", e.getMessage(), e);
            JsonUtil.writeError(resp, 500, "更新购物车失败");
        }
    }

    /**
     * 删除购物车商品
     * @param req 请求
     * @param resp 响应
     * @throws IOException 抛出IO异常
     */
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            HttpSession session = req.getSession(false);
            logRequestInfo(req, session, "DELETE /api/cart");

            if (session == null || session.getAttribute("username") == null) {
                JsonUtil.writeError(resp, 401, "请先登录");
                return;
            }

            String pathInfo = req.getPathInfo();
            if (pathInfo == null) {
                JsonUtil.writeError(resp, 400, "无效的请求");
                return;
            }

            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                userId = 1L;
                session.setAttribute("userId", userId);
            }

            if ("/clear".equals(pathInfo)) {
                // 清空购物车
                log.info("清空购物车 - UserId: {}", userId);
                cartService.clearCart(userId);
                JsonUtil.writeSuccess(resp, null, "购物车已清空");
            } else if (pathInfo.startsWith("/")) {
                // 删除特定商品
                Long productId = Long.valueOf(pathInfo.substring(1));
                log.info("从购物车删除商品 - UserId: {}, ProductId: {}", userId, productId);
                Cart cart = cartService.removeItem(userId, productId);
                JsonUtil.writeSuccess(resp, cart, "商品已从购物车删除");
            } else {
                JsonUtil.writeError(resp, 400, "无效的请求路径");
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "无效的商品ID格式");
        } catch (Exception e) {
            log.error("删除购物车商品失败: {}", e.getMessage(), e);
            JsonUtil.writeError(resp, 500, "删除商品失败");
        }
    }

    /**
     * 记录请求信息
     * @param req 请求
     * @param session 会话
     * @param method 方法
     */
    private void logRequestInfo(HttpServletRequest req, HttpSession session, String method) {
        StringBuilder logMsg = new StringBuilder();
        logMsg.append(method).append(" - ");

        if (session != null) {
            logMsg.append("SessionId: ").append(session.getId()).append(", ");
            logMsg.append("Username: ").append(session.getAttribute("username")).append(", ");
            logMsg.append("UserId: ").append(session.getAttribute("userId"));
        } else {
            logMsg.append("No Session");
        }

        // 记录 Cookie 信息
        String cookieHeader = req.getHeader("Cookie");
        if (cookieHeader != null) {
            logMsg.append(", Cookies: ").append(cookieHeader);
        }

        log.info(logMsg.toString());
    }
}


