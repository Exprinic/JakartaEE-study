package com.exdemix.backend.entity.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class LoginResponseVO {
    private String username;
    private LocalDateTime loginTime;
}
