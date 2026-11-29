package com.sudarshangc.EcommerceApp.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Login credentials payload")
public class AuthRequest {
    @Schema(description = "Registered username", example = "john_doe")
    private String userName;

    @Schema(description = "Account password", example = "StrongPass123!")
    private String password;
}
