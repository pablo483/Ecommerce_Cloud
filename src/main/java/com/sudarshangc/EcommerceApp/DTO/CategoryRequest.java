package com.sudarshangc.EcommerceApp.DTO;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;

@Data
public class CategoryRequest {

    @Indexed(unique = true)
    private  String name;

    private String description;

}
