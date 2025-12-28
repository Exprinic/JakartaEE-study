package com.exdemix.backend.servlet.product;

import com.exdemix.backend.entity.vo.ProductListResponseVO;
import com.exdemix.backend.listener.OnlineUserListener;
import com.exdemix.backend.service.ProductService;
import com.exdemix.backend.service.impl.ProductServiceImpl;
import com.exdemix.backend.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * 商品控制器
 */
@Slf4j
@WebServlet("/api/products")
public class AllProductsServlet extends HttpServlet {
    /**
     * 商品服务
     */
    private ProductService productService;

    /**
     * 初始化
     */
    @Override
    public void init() {
        productService = new ProductServiceImpl();
    }

    /**
     * 获取所有商品
     * @param req 请求
     * @param res 响应
     * @throws IOException I/O错误
     */
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {

            HttpSession session = req.getSession(false);
            if (session != null) {
                String sessionId = session.getId();
                OnlineUserListener.updateAccessTime(sessionId);
                log.debug("当前会话 - ID: {}, Username: {}, UserId: {}",
                        sessionId,
                        session.getAttribute("username"),
                        session.getAttribute("userId"));
            }

            ProductListResponseVO productListResponseVO = productService.getAllProducts();


            JsonUtil.writeSuccess(res, productListResponseVO, "Products retrieved successfully");
            log.info("Session status: {}", session != null ? "Active" : "None");
        } catch (Exception e) {
            log.error("Error getting products: {}", e.getMessage(), e);
            JsonUtil.writeError(res, 500, "Internal Server Error");
        }
    }

}
