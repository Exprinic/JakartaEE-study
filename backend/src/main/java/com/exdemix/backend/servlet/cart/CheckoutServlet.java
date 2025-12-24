// src/main/java/com/exdemix/backend/servlet/checkout/CheckoutServlet.java
package com.exdemix.backend.servlet.cart;

import com.exdemix.backend.entity.Cart;
import com.exdemix.backend.service.CartService;
import com.exdemix.backend.service.impl.CartServiceImpl;
import com.exdemix.backend.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/api/checkout")
public class CheckoutServlet extends HttpServlet {
    private CartService cartService;

    @Override
    public void init() {
        cartService = new CartServiceImpl();
    }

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
                userId = 1L; // 临时处理
            }

            // 获取用户购物车
            Cart cart = cartService.getCart(userId);
            
            if (cart.getCartItemList().isEmpty()) {
                JsonUtil.writeError(resp, 400, "Cart is empty, cannot checkout");
                return;
            }

            // 这里可以实现实际的结算逻辑
            // 例如：创建订单、清空购物车等
            
            // 清空购物车（结算后）
            cartService.clearCart(userId);

            JsonUtil.writeSuccess(resp, cart, "Checkout successful");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(resp, 500, "Internal Server Error");
        }
    }
}
