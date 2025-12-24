package com.sudarshangc.EcommerceApp.DTO;

import lombok.Data;


@Data
public class ProductRequest {

    private String name;

    private  String description;

    private Double price;

    private Integer stock;

    private String categoryId;

    //images will come separately
}
