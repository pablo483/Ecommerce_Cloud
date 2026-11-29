package com.sudarshangc.EcommerceApp.Service;

import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Enum.ProductStatus;
import com.sudarshangc.EcommerceApp.Exception.ResourceNotFoundException;
import com.sudarshangc.EcommerceApp.Repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {//all testing passed

    @Autowired
    private ProductRepository productRepository;

    //approve a product
    public Product approveRequest(String productId){
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        product.setStatus(ProductStatus.APPROVED);
        product.setUpdatedAt(LocalDateTime.now());
        return productRepository.save(product);
    }

    //reject a product
   public Product rejectProduct(String productId){
       Product product = productRepository.findById(productId)
               .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
       product.setStatus(ProductStatus.REJECTED);
       product.setUpdatedAt(LocalDateTime.now());
       return productRepository.save(product);

   }

   //get all pending product
    public List<Product> getAllPendingProduct(){
        return productRepository.findByStatus(ProductStatus.PENDING);
    }
}
