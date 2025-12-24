package com.sudarshangc.EcommerceApp.Entity;

import com.sudarshangc.EcommerceApp.Enum.ProductStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "products")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    private String id;

    @TextIndexed
    private String name ;

    @TextIndexed//to text search
    private String description;

    @Indexed//to filter
    private Double price;

    @Indexed
    private String categoryId;//to find

    @Indexed
    private String vendorId;//to find

    private ProductStatus status;//for permission

    @Indexed
    private Integer viewCount;//for redis caching

    private List<String> imageUrls;//for images

    private Integer stock;//for scheduler

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


}
