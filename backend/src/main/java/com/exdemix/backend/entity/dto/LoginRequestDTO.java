package com.exdemix.backend.entity.dto;

import lombok.Data;

/**
 * 登录请求数据传输对象
 */
@Data
public class LoginRequestDTO {
    private String username;
    private String password;
}
