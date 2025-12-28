// src/main/java/com/exdemix/backend/servlet/checkout/CheckoutServlet.java
package com.exdemix.backend.servlet.cart;

import com.exdemix.backend.entity.Cart;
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

/**
 * 结算控制器
 */
@Slf4j
@WebServlet("/api/checkout")
public class CheckoutServlet extends HttpServlet {
    /**
     * 购物车服务
     */
    private CartService cartService;
    /**
     * 用户服务
     */
    private UserService userService;

    /**
     * 结算控制器初始化
     */
    @Override
    public void init() {
        cartService = new CartServiceImpl();
        userService = new UserServiceImpl();
    }

    /**
     * 结算
     * @param req 请求
     * @param resp 响应
     * @throws IOException 响应写入异常
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            HttpSession session = req.getSession(false);
            if (session == null || session.getAttribute("username") == null) {
                JsonUtil.writeError(resp, 401, "Unauthorized - Please login first");
                return;
            }

            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                userId  = userService.findByUsername((String) session.getAttribute("username")).getUserId();
                session.setAttribute("userId", userId);
            }

            // 获取用户购物车
            Cart cart = cartService.getCart(userId);
            
            if (cart.getCartItemList().isEmpty()) {
                JsonUtil.writeError(resp, 400, "Cart is empty, cannot checkout");
                return;
            }

            cartService.clearCart(userId);

            JsonUtil.writeSuccess(resp, cart, "Checkout successful");
        } catch (Exception e) {
            log.error("Checkout failed: {}", e.getMessage(), e);
            JsonUtil.writeError(resp, 500, "Internal Server Error");
        }
    }
}
