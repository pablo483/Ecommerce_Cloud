package com.sudarshangc.EcommerceApp.Controller;

import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/redis")
public class RedisController {

@Autowired
private RedisService redisService;

    //popular products
    @GetMapping("/popular")
    public ResponseEntity<List<Product>> getPopularProduct(){
        List<Product> popularProducts = redisService.getPopularProducts();
        return ResponseEntity.ok(popularProducts);
    }
}
