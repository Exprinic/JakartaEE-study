package com.exdemix.backend.entity.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 登出响应
 */
@Builder
@Data
public class LogoutResponseVO {
    private String message;
}
