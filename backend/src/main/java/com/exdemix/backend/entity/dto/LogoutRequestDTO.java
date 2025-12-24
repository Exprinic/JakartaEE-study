package com.exdemix.backend.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.extern.jackson.Jacksonized;


@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
//@Value
//@Jacksonized
public class LogoutRequestDTO {
    @NotBlank
    String username;
    @NotBlank
    String browserInfo;
}
