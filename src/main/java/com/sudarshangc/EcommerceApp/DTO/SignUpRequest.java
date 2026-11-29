package com.sudarshangc.EcommerceApp.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Request payload for user registration or profile update")
public class SignUpRequest {

    @Schema(description = "Unique username", example = "john_doe")
    private String userName;

    @Schema(description = "Unique email address", example = "john@example.com")
    private String email;

    @Schema(description = "Account password", example = "StrongPass123!")
    private String password;
}
