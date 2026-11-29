package com.sudarshangc.EcommerceApp.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;

@Data
@Schema(description = "Request payload for creating a product category")
public class CategoryRequest {

    @Indexed(unique = true)
    @Schema(description = "Unique category name", example = "Electronics")
    private String name;

    @Schema(description = "Short description of the category", example = "Consumer electronics and accessories")
    private String description;

}
