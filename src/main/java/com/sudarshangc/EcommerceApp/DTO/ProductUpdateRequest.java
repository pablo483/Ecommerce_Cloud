package com.sudarshangc.EcommerceApp.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Partial update payload for an existing vendor product (null fields are ignored)")
public class ProductUpdateRequest {

    @Schema(description = "Updated product name", example = "Wireless Ergonomic Mouse Pro")
    private String name;

    @Schema(description = "Updated description", example = "Updated description with USB-C charging")
    private String description;

    @Schema(description = "Updated unit price", example = "34.99")
    private Double price;

    @Schema(description = "Updated stock quantity", example = "40")
    private Integer stock;

}
