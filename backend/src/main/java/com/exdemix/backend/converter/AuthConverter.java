package com.exdemix.backend.converter;

import com.exdemix.backend.entity.User;
import com.exdemix.backend.entity.vo.LoginResponseVO;
import com.exdemix.backend.entity.vo.LogoutResponseVO;

import java.time.LocalDateTime;

/**
 * 认证相关类转换器
 */
public class AuthConverter {
    /**
     * 将用户实体转换为注销响应视图对象
     * @param user 用户实体
     * @param message 注销消息
     * @return 注销响应视图对象
     */
    public static LogoutResponseVO toLogoutVO(User user, String message){
        if(user!=null){
            return LogoutResponseVO.builder()
                    .message(message)
                    .build();
        }
        return null;
    }

    /**
     * 将用户实体转换为登录响应视图对象
     * @param user 用户实体
     * @return 登录响应视图对象
     */
    public static LoginResponseVO toLoginVO(User user){
        if(user !=null){
            return LoginResponseVO.builder()
                    .userId(user.getUserId())
                    .username(user.getUsername())
                    .loginTime(LocalDateTime.now())
                    .build();
        }
        return null;
    }
}
