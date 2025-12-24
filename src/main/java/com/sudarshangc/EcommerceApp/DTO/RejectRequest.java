package com.sudarshangc.EcommerceApp.DTO;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;

@Data
public class RejectRequest {
    @Indexed(unique = true)
    private String reason;
}
