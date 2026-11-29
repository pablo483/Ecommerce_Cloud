package com.sudarshangc.EcommerceApp.Controller;

import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Service.RedisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/redis")
@Tag(name = "5. Customer Storefront & Discovery")
public class RedisController {

@Autowired
private RedisService redisService;

    @Operation(summary = "Get top 100 popular products", description = "Returns the top 100 APPROVED products ordered by viewCount descending. Served from Redis cache (1-hour TTL) with MongoDB fallback.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Popular products retrieved"),
            @ApiResponse(responseCode = "403", description = "Forbidden — Authentication required")
    })
    @GetMapping("/popular")
    public ResponseEntity<List<Product>> getPopularProduct(){
        List<Product> popularProducts = redisService.getPopularProducts();
        return ResponseEntity.ok(popularProducts);
    }
}
