package com.sudarshangc.EcommerceApp.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "JWT authentication response")
public class AuthResponse {
    @Schema(description = "Signed JWT Bearer access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6Imp3dCJ9...")
    private String token;
}
