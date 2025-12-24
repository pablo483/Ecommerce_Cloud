package com.sudarshangc.EcommerceApp.DTO;

import lombok.Data;

@Data
public class SignUpRequest {

    private String userName;
    private String email;
    private String password;
}
