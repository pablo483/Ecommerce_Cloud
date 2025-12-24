package com.sudarshangc.EcommerceApp.DTO;

import lombok.Data;

@Data
public class ProductUpdateRequest {

    private String name;
    private String description;
    private Double price;
    private Integer stock;

}
