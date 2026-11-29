package com.sudarshangc.EcommerceApp.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "Request payload for creating a new product (sent as the 'data' multipart JSON part)")
public class ProductRequest {

    @Schema(description = "Product display name", example = "Wireless Ergonomic Mouse")
    private String name;

    @Schema(description = "Detailed product description", example = "2.4GHz wireless mouse with silent clicks")
    private String description;

    @Schema(description = "Unit price", example = "29.99")
    private Double price;

    @Schema(description = "Available inventory count", example = "50")
    private Integer stock;

    @Schema(description = "Associated category ID", example = "6749a1f2e4b0c91234567890")
    private String categoryId;

    //images will come separately
}
