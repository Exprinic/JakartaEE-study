package com.exdemix.backend.converter;

import com.exdemix.backend.entity.User;
import com.exdemix.backend.entity.dto.LoginRequestDTO;
import com.exdemix.backend.entity.dto.LogoutRequestDTO;
import com.exdemix.backend.entity.vo.LoginResponseVO;
import com.exdemix.backend.entity.vo.LogoutResponseVO;

import java.time.LocalDateTime;

public class AuthConverter {
    public static LogoutResponseVO toLogoutVO(User user, String message){
        if(user!=null){
            return LogoutResponseVO.builder()
                    .message(message)
                    .build();
        }
        return null;
    }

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
