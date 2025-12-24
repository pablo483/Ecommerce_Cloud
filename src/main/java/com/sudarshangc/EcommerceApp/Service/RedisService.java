package com.sudarshangc.EcommerceApp.Service;

import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Enum.ProductStatus;
import com.sudarshangc.EcommerceApp.Repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;


@Service
public class RedisService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ProductRepository productRepository;

    private final String POPULAR_PRODUCT_KEY="popular_products";

    //get popular products from redis or db
    public List<Product> getPopularProducts(){
        // Try to fetch from Redis
      Object cachedData =   redisTemplate.opsForValue().get(POPULAR_PRODUCT_KEY);
        if (cachedData!=null){
            return (List<Product>) cachedData;
    }
        //Fetch from db
        List<Product> popular = productRepository.findTop100ByStatusOrderByViewCountDesc(ProductStatus.APPROVED);

        //set in redis and ttl 1 hour
        redisTemplate.opsForValue().set(POPULAR_PRODUCT_KEY,popular, Duration.ofHours(1));
        return popular;

    }


    // Call this after a product view to update popular products cache
    @Scheduled(fixedRate = 900000)
    public void updatePopularProductCache(){
        List<Product> popular = productRepository.findTop100ByStatusOrderByViewCountDesc(ProductStatus.APPROVED);
        redisTemplate.opsForValue().set(POPULAR_PRODUCT_KEY,popular,Duration.ofHours(1));
    }
}
